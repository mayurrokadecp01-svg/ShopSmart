# Run 2 Test Results Report — Regression Testing and Verification

**Role**: Senior Android QA Engineer  
**Date**: 2026-11-21  
**Target Environment**: macOS / JDK 17 (Temurin 17.0.16) / Gradle 9.6.0 / Android Emulator `Pixel_9_Pro_XL(AVD)` (Android 16 / API 36 Baklava preview)

---

## 1. Executive Summary

| Category | Total Executed | Passed | Failed | Status |
| :--- | :--- | :--- | :--- | :--- |
| **Local Unit Tests** | 26 | 26 | 0 | **PASSED** |
| **Connected Android Tests** | 1 | 1 | 0 | **PASSED** |
| **Build Assembly (`assembleDebug`)** | 1 | 1 | 0 | **PASSED** |
| **Regression Scenarios** | 6 | 6 | 0 | **VERIFIED** |

---

## 2. Regression Scenarios Matrix

| Scenario | Objective | Test Implementation | Expected Outcome | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Scenario 1: All requests succeed** | Verify repository when all 6 categories succeed | `ProductRepositoryImplTest` -> `scenario 1` | `Resource.Success(Unit)`, all 6 items upserted into Room | Returned `Resource.Success(Unit)`, `items.size == 6`, 1 batch upserted | **PASSED** |
| **Scenario 2: All requests fail** | Verify failure handling fix when network is dead | `ProductRepositoryImplTest` -> `scenario 2` | `Resource.Error("Failed to refresh products from network")`, 0 items upserted | Returned `Resource.Error("Failed to refresh products from network")`, 0 items upserted | **PASSED** |
| **Scenario 3: Partial category failure** | Verify partial success handling (2 fail, 4 succeed) | `ProductRepositoryImplTest` -> `scenario 3` | `Resource.Success(Unit)`, only 4 successful items upserted | Returned `Resource.Success(Unit)`, `items.size == 4`, 1 batch upserted | **PASSED** |
| **Scenario 4: Local Room catalogue usable on offline** | Verify offline-first source of truth | `ProductRepositoryImplTest` -> `scenario 4` | Pre-populated Room cache readable via `getAllProducts()` Flow despite network failure | Returned `Resource.Error`, but `getAllProducts().first()` returned pre-existing cached product intact | **PASSED** |
| **Scenario 5: Resource state & data integrity** | Verify single product lookup and wishlist combination | `ProductRepositoryImplTest` -> `scenario 5` | `getProductById(55)` maps to domain `Product` with `isWishlisted = false` | Mapped correctly, verified domain model attributes | **PASSED** |
| **Scenario 6: Existing test suites regression** | Verify no regressions across auth, cart, models, interceptor | Full test execution across all 8 test classes | All 26 unit tests pass | 26 tests passed in 6 seconds | **PASSED** |

---

## 3. Unit Test Breakdown (26 Tests Across 8 Suites)

Command executed:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:testDebugUnitTest
```
Outcome: **BUILD SUCCESSFUL in 6s** (26 tests, 0 failures, 0 skipped)

1. **`com.rgi.shopsmart.core.data.repository.ProductRepositoryImplTest`** (5 tests)
   - `scenario 1 - all category API requests succeed returns Resource Success and upserts all` — **PASSED** (0.001s)
   - `scenario 2 - all category API requests fail returns Resource Error and skips upsert` — **PASSED** (0.003s)
   - `scenario 3 - partial category API failure returns Resource Success and upserts successful items` — **PASSED** (0.070s)
   - `scenario 4 - local Room catalogue remains usable when network fails` — **PASSED** (0.004s)
   - `scenario 5 - repository returns correct Resource result and preserves data integrity` — **PASSED** (0.029s)
2. **`com.rgi.shopsmart.core.network.api.ProductApiTest`** (4 tests)
   - `getProductsByCategory requests correct path and parses response` — **PASSED** (0.006s)
   - `searchProducts requests query and limit parameters` — **PASSED** (0.008s)
   - `getProductById returns single product details` — **PASSED** (0.005s)
   - `getProductById handles 404 not found error` — **PASSED** (0.009s)
3. **`com.rgi.shopsmart.core.data.repository.AuthRepositoryImplTest`** (2 tests)
   - `login posts credentials and maps user response` — **PASSED** (0.206s)
   - `login reports invalid credentials response` — **PASSED** (0.007s)
4. **`com.rgi.shopsmart.core.network.interceptor.OfflineSimulationInterceptorTest`** (2 tests)
   - `toggling offline simulation changes state correctly` — **PASSED** (0.000s)
   - `offline simulation is disabled by default` — **PASSED** (0.000s)
5. **`com.rgi.shopsmart.feature.auth.AuthValidationTest`** (4 tests)
   - `password with mixed case digits and special chars returns STRONG` — **PASSED** (0.011s)
   - `password with mixed case and min length returns MEDIUM or STRONG` — **PASSED** (0.000s)
   - `short simple password returns WEAK strength` — **PASSED** (0.000s)
   - `empty password returns EMPTY strength` — **PASSED** (0.000s)
6. **`com.rgi.shopsmart.feature.cart.CartCalculationTest`** (5 tests)
   - `empty cart calculates zero total and zero shipping` — **PASSED** (0.000s)
   - `subtotal under 150 includes 15 shipping fee` — **PASSED** (0.000s)
   - `subtotal over 150 has free shipping` — **PASSED** (0.000s)
   - `voucher discount correctly subtracts from total` — **PASSED** (0.001s)
   - `total does not drop below zero when discount exceeds subtotal` — **PASSED** (0.000s)
7. **`com.rgi.shopsmart.domain.model.ProductModelTest`** (3 tests)
   - `product with discount calculates correct original price` — **PASSED** (0.000s)
   - `product without discount returns null original price` — **PASSED** (0.000s)
   - `cart item computes total price from quantity and unit price` — **PASSED** (0.000s)
8. **`com.rgi.shopsmart.ExampleUnitTest`** (1 test)
   - `addition_isCorrect` — **PASSED** (0.000s)

---

## 4. Connected Android Test Execution

Command executed:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./gradlew :app:connectedDebugAndroidTest
```
- **Device**: `Pixel_9_Pro_XL(AVD) - 16` (`emulator-5554`)
- **Outcome**: **BUILD SUCCESSFUL in 7s** (1 test passed: `ExampleInstrumentedTest.useAppContext`)

---

## 5. Code Quality & Architectural Evaluation

1. **Error Handling & Resource States**:
   - The fix in `ProductRepositoryImpl.kt` strictly returns `Resource.Error("Failed to refresh products from network")` when `remoteEntities.isEmpty()`.
   - When at least one category succeeds, it upserts the retrieved entities into Room and returns `Resource.Success(Unit)`.
   - `HomeViewModel` now displays accurate synchronization state: `isSynced` is `false` and `errorMessage` is shown when network synchronization fails.
2. **Partial Network Failure Resiliency**:
   - Category network calls are appropriately isolated with individual `try-catch` blocks so that a failure in one category (e.g. server 500 or timeout on "furniture") does not abort the entire catalogue refresh.
3. **Room Database Consistency**:
   - Room updates use `OnConflictStrategy.REPLACE`.
   - Local database queries remain decoupled from network state; even during network failures, existing cached data remains queryable via reactive flows.
4. **Dependencies & Cleanup**:
   - Confirmed no unnecessary dependencies, unused imports, or orphan configurations exist in `gradle/libs.versions.toml` or `app/build.gradle.kts`.
