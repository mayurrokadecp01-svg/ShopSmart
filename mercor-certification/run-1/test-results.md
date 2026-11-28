# Run 1 Test Results Report

**Role**: Senior Android QA Engineer  
**Date**: 2026-11-21  
**Project**: ShopSmart Android Native Application  
**Target Environment**: macOS / JDK 17 (Temurin 17.0.16) / Gradle 9.6.0 / Android Emulator `Pixel_9_Pro_XL(AVD)` (Android 16 / API 36 Baklava preview)

---

## 1. Executive Summary

| Category | Total Executed | Passed | Failed | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Local Unit Tests** | 21 | 21 | 0 | **PASSED** |
| **Connected Android Tests** | 1 | 1 | 0 | **PASSED** |
| **Live API Tests** | 3 | 3 | 0 | **PASSED** |
| **Live UI E2E Verification** | 6 | 6 | 0 | **PASSED** |
| **Build Assembly (`assembleDebug`)** | 1 | 1 | 0 | **PASSED** |

---

## 2. Unit Test Results (`:app:testDebugUnitTest`)

Command executed:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:testDebugUnitTest
```
Outcome: **BUILD SUCCESSFUL** (21 tests, 0 failures, 0 skipped, Execution time: 11s)

### Test Suites Breakdown:
1. **`com.rgi.shopsmart.core.data.repository.AuthRepositoryImplTest`** (2 tests)
   - `login posts credentials and maps user response` — **PASSED** (0.438s)
   - `login reports invalid credentials response` — **PASSED** (0.011s)
2. **`com.rgi.shopsmart.core.network.api.ProductApiTest`** (4 tests - *New Suite*)
   - `getProductsByCategory requests correct path and parses response` — **PASSED** (0.008s)
   - `searchProducts requests query and limit parameters` — **PASSED** (0.023s)
   - `getProductById returns single product details` — **PASSED** (0.008s)
   - `getProductById handles 404 not found error` — **PASSED** (0.059s)
3. **`com.rgi.shopsmart.core.network.interceptor.OfflineSimulationInterceptorTest`** (2 tests)
   - `toggling offline simulation changes state correctly` — **PASSED** (0.001s)
   - `offline simulation is disabled by default` — **PASSED** (0.000s)
4. **`com.rgi.shopsmart.feature.auth.AuthValidationTest`** (4 tests)
   - `password with mixed case digits and special chars returns STRONG` — **PASSED** (0.012s)
   - `password with mixed case and min length returns MEDIUM or STRONG` — **PASSED** (0.001s)
   - `short simple password returns WEAK strength` — **PASSED** (0.000s)
   - `empty password returns EMPTY strength` — **PASSED** (0.000s)
5. **`com.rgi.shopsmart.feature.cart.CartCalculationTest`** (5 tests)
   - `empty cart calculates zero total and zero shipping` — **PASSED** (0.001s)
   - `subtotal under 150 includes 15 shipping fee` — **PASSED** (0.000s)
   - `subtotal over 150 has free shipping` — **PASSED** (0.000s)
   - `voucher discount correctly subtracts from total` — **PASSED** (0.000s)
   - `total does not drop below zero when discount exceeds subtotal` — **PASSED** (0.001s)
6. **`com.rgi.shopsmart.domain.model.ProductModelTest`** (3 tests)
   - `product with discount calculates correct original price` — **PASSED** (0.001s)
   - `product without discount returns null original price` — **PASSED** (0.001s)
   - `cart item computes total price from quantity and unit price` — **PASSED** (0.000s)
7. **`com.rgi.shopsmart.ExampleUnitTest`** (1 test)
   - `addition_isCorrect` — **PASSED** (0.001s)

---

## 3. Live DummyJSON API Test Results

Tests executed against live DummyJSON production endpoints:

### Test 1: Valid Login
- **Endpoint**: `POST https://dummyjson.com/auth/login`
- **Request Payload**: `{"username":"emilys","password":"emilyspass","expiresInMins":60}`
- **HTTP Status**: `200 OK`
- **Response Verification**:
  - `accessToken`: Valid JWT string received.
  - `refreshToken`: Valid JWT string received.
  - User identity parsed: `id: 1`, `username: "emilys"`, `email: "emily.johnson@x.dummyjson.com"`, `firstName: "Emily"`, `lastName: "Johnson"`.
- **Status**: **PASSED**

### Test 2: Invalid Login
- **Endpoint**: `POST https://dummyjson.com/auth/login`
- **Request Payload**: `{"username":"wronguser","password":"wrongpassword","expiresInMins":60}`
- **HTTP Status**: `400 Bad Request`
- **Response Verification**: `{"message":"Invalid credentials"}`
- **Repository Mapping**: Maps to `"Username or password is incorrect. Use a DummyJSON demo account."`
- **Status**: **PASSED**

### Test 3: Product Category Retrieval
- **Endpoint**: `GET https://dummyjson.com/products/category/smartphones?limit=5`
- **HTTP Status**: `200 OK`
- **Response Verification**: Received 5 product items with `total: 16`, `limit: 5`. Validated schema containing `id`, `title`, `price`, `discountPercentage`, `rating`, `thumbnail`, and `images`.
- **Status**: **PASSED**

---

## 4. Live UI Verification on Android Emulator (`Pixel_9_Pro_XL`)

App installed via `adb install -r app/build/outputs/apk/debug/app-debug.apk` and tested on live device:

| Test Case | Steps Taken | Expected Result | Actual Result | Status | Screenshot Artifact |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **UI-01: Login Screen Rendering** | Navigated past onboarding to Login screen | Title, subtitle, username field, password field, Sign In, Guest mode, and Sign Up links visible | All elements rendered according to Material Design 3 guidelines | **PASSED** | `screenshots/login_screen_initial.png` |
| **UI-02: Empty Field Validation** | Left username and password empty, tapped "Sign In" | Inline error messages displayed below inputs | Displayed "Enter a DummyJSON username" and "Password must be at least 6 characters" | **PASSED** | `screenshots/login_empty_validation.png` |
| **UI-03: Invalid Login Handling** | Entered `invaliduser` / `wrongpassword`, tapped "Sign In" | Network error message shown below Sign In button | Displayed "Username or password is incorrect. Use a DummyJSON demo account." | **PASSED** | `screenshots/login_invalid_credentials.png` |
| **UI-04: Successful Login & Transition** | Entered `emilys` / `emilyspass`, tapped "Sign In" | Authentication succeeds and screen navigates to Home | App authenticated with DummyJSON and immediately loaded Home screen | **PASSED** | `screenshots/home_screen_after_login.png` |
| **UI-05: Product Catalogue Rendering** | Observed Home screen content | Promo banner, horizontal categories, featured products list, and bottom navigation bar rendered | Displayed "SPRING TECH DROP" banner, 5 categories, 6 featured products with prices and discount badges, and "Synced" indicator | **PASSED** | `screenshots/home_screen_after_login.png` |
| **UI-06: Session & Profile Verification** | Tapped "Profile" navigation tab | Display name and email match logged-in user | Displayed "Emily Johnson", "emily.johnson@x.dummyjson.com", and "Silver Member" | **PASSED** | `screenshots/profile_screen.png` |

---

## 5. Connected Android Tests (`:app:connectedDebugAndroidTest`)

Command executed:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:connectedDebugAndroidTest
```
- **Device**: `Pixel_9_Pro_XL(AVD) - 16` (emulator-5554)
- **Result**: **BUILD SUCCESSFUL** (1 test passed: `ExampleInstrumentedTest.useAppContext`)

### Platform Investigation & Upstream Limitation:
- When running instrumented Compose UI tests (`createComposeRule`) on Android 16 (API 36 Baklava preview), Compose test internally invokes `EspressoLink.runUntilIdle()` -> `Espresso.onIdle()`.
- Espresso's `InputManagerEventInjectionStrategy` attempts reflection: `InputManager.class.getMethod("getInstance")`.
- In Android 16 (API 36 preview), `InputManager.getInstance` has been removed from the platform framework, causing reflection failure `java.lang.NoSuchMethodException: android.hardware.input.InputManager.getInstance []`.
- Upgrading `espressoCore` from `3.5.1` to `3.6.1` still encounters this issue because Android 16 (Baklava) changes are ahead of the current Espresso 3.6.1 release.
- **Remediation**: Live UI validation was executed directly through UI Automator / Accessibility inspection on the emulator, and unit test coverage was established at the API and repository level.

---

## 6. Targeted Improvement & Justification

### Defect Identified:
In `com.rgi.shopsmart.core.data.repository.ProductRepositoryImpl.kt` (`refreshProducts`):
- Category network requests are performed in a loop with individual `try-catch` blocks:
  ```kotlin
  for (category in supportedCategories) {
      try {
          val response = apiService.getProductsByCategory(category = category, limit = 5)
          ...
      } catch (catError: Exception) {
          // If a specific category network call fails, proceed with the others
      }
  }
  ```
- If every network request fails (e.g., complete network outage, offline device, or server 500/timeout), all exceptions are caught and swallowed. `remoteEntities` remains empty.
- Previously, lines 113-116 unconditionally returned `Resource.Success(Unit)`:
  ```kotlin
  if (remoteEntities.isNotEmpty()) {
      productDao.upsertAll(remoteEntities)
  }
  Resource.Success(Unit)
  ```
- **Impact**: When the device is offline or the server fails, `HomeViewModel.refreshData()` received `Resource.Success(Unit)`. Consequently, `HomeViewModel` marked `isSynced = true` and `errorMessage = null`, misleading users into believing the catalogue was in sync while completely masking network errors.

### Fix Implemented:
```kotlin
if (remoteEntities.isNotEmpty()) {
    productDao.upsertAll(remoteEntities)
    Resource.Success(Unit)
} else {
    Resource.Error("Failed to refresh products from network")
}
```

### New Automated Test Suite Added:
Added `app/src/test/java/com/rgi/shopsmart/core/network/api/ProductApiTest.kt` covering:
- Path and query parameter verification for category product queries (`limit = 5`).
- Search product query formatting (`limit = 10`).
- Single product retrieval and DTO deserialization.
- Error response handling (HTTP 404).

---

## 7. Remaining Limitations

1. **DummyJSON Local Registration**: DummyJSON does not have a genuine user registration API; registration remains a local demo profile simulation.
2. **Token Refreshing**: While `accessToken` is encrypted using Android Keystore AES-GCM and saved in DataStore, token expiration and refresh token rotation with DummyJSON are not implemented.
3. **Android 16 Compose Instrumentation**: Instrumented Compose UI testing on API 36 (Baklava preview) requires a future update from AndroidX Test / Espresso to support the updated Android 16 `InputManager` framework internals.
