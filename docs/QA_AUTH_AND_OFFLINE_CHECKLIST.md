# ShopSmart: Beginner QA Checklist for Authentication and Offline Use

## What the two account flows mean

- **Sign in** contacts DummyJSON `POST https://dummyjson.com/auth/login`. Use the published demo username `emilys` and password `emilyspass`. DummyJSON authenticates its sample users; it does not create a real ShopSmart account.
- **Demo registration** validates the form and starts a local demo session on this device. DummyJSON has no registration endpoint, so this does not create an account on DummyJSON and its new credentials cannot be used to sign in later. The app does not save the password.
- **Continue as Guest** creates a guest session without calling the auth API.
- A successful DummyJSON login returns access and refresh tokens. ShopSmart encrypts the access token with an app-scoped Android Keystore key before storing it in DataStore. The password and refresh token are not persisted.

## 1. Inspect the implementation

In Android Studio, open the `ShopSmart` project and use the Project pane to inspect:

1. `app/src/main/java/com/rgi/shopsmart/core/network/api/DummyJsonApiService.kt` for the `POST auth/login` Retrofit declaration.
2. `app/src/main/java/com/rgi/shopsmart/core/network/model/AuthDtos.kt` for request and response shapes.
3. `app/src/main/java/com/rgi/shopsmart/core/data/repository/AuthRepositoryImpl.kt` for HTTP result handling.
4. `app/src/main/java/com/rgi/shopsmart/domain/usecase/LoginWithDummyJson.kt` and `feature/auth/AuthViewModel.kt` for the UI-to-network-to-session path.
5. `core/datastore/UserPreferencesRepository.kt` for persisted session fields. Confirm that no password or token fields are added there.
6. `core/datastore/SessionTokenCipher.kt` and `UserPreferencesRepository.kt` for Android Keystore encryption of the access token and the identity-only session model.
7. `feature/auth/LoginScreen.kt` and `RegistrationScreen.kt` for the visible distinction between online sign-in and local demo registration.
8. `app/src/test/java/com/rgi/shopsmart/core/data/repository/AuthRepositoryImplTest.kt` for mocked successful and failed API responses.

## 2. Build and run

1. Open the project folder `/Users/mayurrokade/AndroidStudioProjects/ShopSmart` in Android Studio.
2. Allow Gradle sync to finish. If asked, install the Android SDK platform/build tools required by the project configuration.
3. Select an emulator or connected Android device, then click **Run** (green triangle).
4. Complete onboarding if it appears. The login screen should show the DummyJSON demo credentials and a separate guest option.

## 3. Check successful API login

1. On the login screen, enter username `emilys` and password `emilyspass`.
2. Tap **Sign In**. The button should show its loading state while the request runs.
3. On success, the app should open Home. Open Profile and confirm the account shows Emily Johnson and the returned DummyJSON email.
4. Optional code-level check: run the unit tests in section 8. The MockWebServer test checks the HTTP method, `/auth/login` path, JSON username/password keys, and response mapping without calling the live service.

## 4. Check invalid credentials and validation

1. Enter `wronguser` and `wrongpass`, then tap **Sign In**. The app should remain on the login screen and show a readable invalid-credentials message.
2. Clear the username or password and submit again. Required-field messages should appear without navigating away.
3. Turn on airplane mode and submit valid-looking login data. The app should show a connection/request error and remain on login; it must not silently sign in locally.

## 5. Check demo registration

1. Tap **Sign Up**. Read the note that registration is local demo behavior and does not create a DummyJSON account.
2. Submit an empty form, then try an invalid email, a short password, and mismatched confirmation. Each should show the relevant validation message and stay on the form.
3. Enter valid form values and submit. The app should open Home with the name and email entered in the form.
4. Sign out and try those newly registered credentials on the DummyJSON login screen. They should not authenticate unless they independently happen to be a DummyJSON demo account. This confirms the app does not pretend to have server registration.

## 6. Check guest mode

1. Sign out and choose **Continue as Guest**.
2. Confirm Home opens and Profile identifies the session as a guest.
3. Guest mode should work without a network request. You can verify this by trying it in airplane mode.

## 7. Check session persistence and offline catalogue

1. Sign in successfully or create a local demo registration, then force-stop and reopen the app. Confirm whether the app resumes the saved session according to the existing start-destination behavior.
2. In Profile, sign out and confirm the app returns to login.
3. With internet available, open Home and let products load. Turn on airplane mode and revisit the catalogue or restart the app. The product screens should use locally cached Room/seed data and show their offline messaging where implemented.
4. While still offline, test DummyJSON login: it should fail with a visible network message. Guest mode and locally available catalogue browsing should remain usable.
5. Turn connectivity back on and refresh/reopen the catalogue to confirm normal network-backed synchronization can resume.

## 8. Run the mocked auth tests

From Android Studio, open the Gradle tool window and run `app > Tasks > verification > testDebugUnitTest`, or use the project terminal:

```bash
./gradlew :app:testDebugUnitTest
```

The auth repository tests use MockWebServer to simulate a valid user response and an invalid-credentials response. They do not depend on a live DummyJSON server. The full Android build can be checked with:

```bash
./gradlew :app:assembleDebug
```

## Expected limitations

DummyJSON is a sample-data API, not a production identity provider. Registration is deliberately local-only, and an app restart restores the saved profile without automatically revalidating the token with DummyJSON. Do not use real passwords or personal account credentials in this demo app.
