# Run 1 Activity Log

## Execution Timeline & Actions Taken

### 1. Environment & Device Verification
- **Command**: `/usr/libexec/java_home -V`, `adb devices -l`
- **Result**:
  - Found JDK 17 installed at `/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home`.
  - Detected active Android emulator: `emulator-5554` (`Pixel_9_Pro_XL(AVD) - 16`, product: `sdk_gphone16k_arm64`, Android 16 / API 36 Baklava preview).
  - Confirmed Gradle wrapper `gradle-9.6.0-bin.zip` operational.

### 2. Initial Unit Test Suite Execution
- **Command**: `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:testDebugUnitTest`
- **Result**: `BUILD SUCCESSFUL in 14s` (17 tests executed, 0 failures, 0 skipped).
  - `AuthRepositoryImplTest`: 2 passed (`login posts credentials and maps user response`, `login reports invalid credentials response`)
  - `OfflineSimulationInterceptorTest`: 2 passed (`toggling offline simulation changes state correctly`, `offline simulation is disabled by default`)
  - `ProductModelTest`: 3 passed
  - `AuthValidationTest`: 4 passed
  - `CartCalculationTest`: 5 passed
  - `ExampleUnitTest`: 1 passed

### 3. Application Build Verification
- **Command**: `JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:assembleDebug`
- **Result**: `BUILD SUCCESSFUL in 10s`. Generated debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

### 4. Direct DummyJSON Live API Testing
- **Valid Login Verification**:
  - **Command**: `curl -s -w "\nHTTP_STATUS: %{http_code}\n" -X POST https://dummyjson.com/auth/login -H "Content-Type: application/json" -d '{"username":"emilys","password":"emilyspass","expiresInMins":60}'`
  - **Result**: `HTTP_STATUS: 200`. Returned valid JSON containing `accessToken`, `refreshToken`, `id: 1`, `email: "emily.johnson@x.dummyjson.com"`, `firstName: "Emily"`, `lastName: "Johnson"`.
- **Invalid Login Verification**:
  - **Command**: `curl -s -w "\nHTTP_STATUS: %{http_code}\n" -X POST https://dummyjson.com/auth/login -H "Content-Type: application/json" -d '{"username":"wronguser","password":"wrongpassword","expiresInMins":60}'`
  - **Result**: `HTTP_STATUS: 400`. Body: `{"message":"Invalid credentials"}`. Matches repository expectation.
- **Product Retrieval Verification**:
  - **Command**: `curl -s -w "\nHTTP_STATUS: %{http_code}\n" "https://dummyjson.com/products/category/smartphones?limit=5"`
  - **Result**: `HTTP_STATUS: 200`. Returned `DummyProductsResponseDto` with 5 items (`total: 16`), matching domain model mapping requirements.

### 5. Application Deployment on Android Emulator
- **Command**: `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- **Command**: `adb shell am start -n com.rgi.shopsmart/.MainActivity`
- **Result**: Successfully installed and launched on `Pixel_9_Pro_XL(AVD) - 16`. Captured initial screen state (`screen_launch.png`).
- Advanced through onboarding via UI actions to reach the Login destination (`login_screen_initial.png`).

### 6. Interactive UI Runtime Testing on Emulator
- **Login Screen Rendering**:
  - Verified title: "Welcome to ShopSmart"
  - Verified subtitle: "DummyJSON demo account sign in. Try emilys / emilyspass."
  - Verified presence of Username field, Password field, Visibility toggle, "Sign In" button, "Continue as Guest" button, and "Sign Up" navigation link.
- **Empty Field Validation**:
  - Tapped "Sign In" with empty input.
  - Verified error messages rendered:
    - `"Enter a DummyJSON username"`
    - `"Password must be at least 6 characters"`
  - Captured screenshot (`login_empty_validation.png`).
- **Invalid Credentials Handling**:
  - Entered `invaliduser` / `wrongpassword` and tapped "Sign In".
  - Verified error text rendered:
    - `"Username or password is incorrect. Use a DummyJSON demo account."`
  - Captured screenshot (`login_invalid_credentials.png`).
- **Valid Login & Navigation**:
  - Entered `emilys` / `emilyspass` and tapped "Sign In".
  - Network call succeeded; immediate navigation to Home screen occurred.
- **Product Catalogue Rendering**:
  - Verified promo banner ("SPRING TECH DROP", "Up to 25% Off Premium Devices").
  - Verified horizontal categories scroller ("Laptops", "Smartphones", "Watches", "Fashion", "Furniture").
  - Verified featured products list and product cards ("iPhone 15 Pro Max", "Samsung Galaxy S24 Ultra", ratings, discounts, prices).
  - Verified top bar "Synced" status.
  - Captured screenshot (`home_screen_after_login.png`).
- **User Session Persistence (Profile)**:
  - Navigated to Profile tab.
  - Verified user profile rendered: "Emily Johnson", "emily.johnson@x.dummyjson.com", "Silver Member".
  - Captured screenshot (`profile_screen.png`).

### 7. Connected Instrumentation Testing & Analysis
- **Command**: `JAVA_HOME=... ./gradlew :app:connectedDebugAndroidTest`
- **Result**: `BUILD SUCCESSFUL in 32s`. Executed `ExampleInstrumentedTest.useAppContext` successfully on `Pixel_9_Pro_XL(AVD) - 16`.
- **Platform Incompatibility Analysis**:
  - Evaluated adding instrumented Compose UI tests on the Android 16 (API 36 Baklava) emulator.
  - Discovered that AndroidX Espresso (`InputManagerEventInjectionStrategy`) throws `NoSuchMethodException: android.hardware.input.InputManager.getInstance` when invoked via Compose's `createComposeRule` due to framework changes in API 36/Baklava. Documented this limitation in the test report.

### 8. Defect Identification & Targeted Improvement
- **Defect Identified**:
  - In `ProductRepositoryImpl.refreshProducts`, network exceptions for individual categories were caught inside the category loop (`catch (catError: Exception)`).
  - When all network calls fail (e.g. offline device or server outage), `remoteEntities` remains empty.
  - The method previously returned `Resource.Success(Unit)` unconditionally, causing `HomeViewModel` to report `isSynced = true` and `errorMessage = null`, masking the total sync failure from the user.
- **Fix Implemented**:
  - Modified `ProductRepositoryImpl.kt` lines 113-118:
    ```kotlin
    if (remoteEntities.isNotEmpty()) {
        productDao.upsertAll(remoteEntities)
        Resource.Success(Unit)
    } else {
        Resource.Error("Failed to refresh products from network")
    }
    ```
- **New Automated Test Suite Added**:
  - Created `app/src/test/java/com/rgi/shopsmart/core/network/api/ProductApiTest.kt` using `MockWebServer` to test:
    - Category product retrieval and query parameter formatting (`/products/category/smartphones?limit=5`).
    - Search endpoint query parameter formatting (`/products/search?q=iPhone&limit=10`).
    - Single product retrieval (`/products/10`).
    - HTTP 404 error response handling (`HttpException`).

### 9. Verification & Final Regression
- **Command**: `./gradlew :app:testDebugUnitTest`
  - **Result**: `BUILD SUCCESSFUL in 11s`. Total 21 tests passed (0 failures).
- **Command**: `./gradlew :app:connectedDebugAndroidTest`
  - **Result**: `BUILD SUCCESSFUL in 12s` on `Pixel_9_Pro_XL(AVD) - 16`.
