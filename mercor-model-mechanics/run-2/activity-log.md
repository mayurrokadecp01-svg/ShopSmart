# Run 2 Activity Log: Improved QA Engineering Specification

**Execution Date:** November 28, 2026  
**Role:** Senior Android QA Engineer  
**Task:** Create an accurate, professional QA test plan for the existing ShopSmart product catalogue.  
**Run Mode:** Run 2 — Improved Prompt (No reusable context files from the context folder used).  

---

## 1. Summary of Actions Taken

### Step 1: Implementation Inspection & Verification
Conducted an exhaustive line-by-line inspection of the actual source code to verify application behavior directly from code rather than assumptions or high-level documentation:
1. **Repository & Remote Synchronization:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/core/data/repository/ProductRepositoryImpl.kt`.
   - Verified that `refreshProducts()` iterates through exactly 6 canonical categories (`laptops`, `smartphones`, `mens-watches`, `mens-shirts`, `furniture`, `beauty`) with `limit = 5`.
   - Verified the resilient loop: an individual category failure is caught in `catch (catError: Exception)`, allowing other categories to proceed. If at least one category succeeds, it upserts and returns `Resource.Success(Unit)`. Only if all fail does it return `Resource.Error`.
   - Verified that `getAllProducts()`, `getProductById()`, `getProductsByCategory()`, `searchProducts()`, and `getFeaturedProducts()` combine `ProductDao` flows with `WishlistDao.getAllWishlistItems()` to inject reactive `isWishlisted` state.
2. **Local Room SQLite Storage & Seeding:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/core/database/dao/ProductDao.kt`.
   - Verified that search query uses `SELECT * FROM products WHERE title LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY id ASC`.
   - Inspected `app/src/main/java/com/rgi/shopsmart/core/data/seed/SeedDataLoader.kt` and `app/src/main/assets/seed_products.json`.
   - Verified that on fresh install (`productDao.getProductCount() == 0`), exactly 30 products are deserialized from assets into Room, providing 100% offline operational capability immediately.
3. **Product Listing & Sorting:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/feature/product/ProductListingViewModel.kt` and `ProductListingScreen.kt`.
   - Verified that sorting options (`DEFAULT`, `PRICE_LOW_TO_HIGH`, `PRICE_HIGH_TO_LOW`, `RATING`) sort the cached `rawProducts` collection in memory via `applySort()`.
   - Verified empty state guard: `if (state.products.isEmpty() && !state.isLoading)` renders `EmptyStateView`.
4. **Search Implementation & DataStore:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/feature/search/SearchViewModel.kt`, `SearchScreen.kt`, and `core/datastore/UserPreferencesRepository.kt`.
   - Verified `debounce(300)` on search query flow.
   - Verified that `SearchViewModel` exclusively queries `productRepository.searchProducts(q)` (local Room DB); it does **not** call the remote Retrofit endpoint `DummyJsonApiService.searchProducts`.
   - Verified that recent searches are persisted to DataStore as a set capped at 8 entries.
5. **Product Details:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/feature/product/ProductDetailsViewModel.kt` and `ProductDetailsScreen.kt`.
   - Verified quantity counter bounds: `if (quantity in 1..99)`.
   - Verified dynamic price string calculation: `String.format(Locale.US, "$%.2f", product.price * state.selectedQuantity)`.
   - Verified variant selector updates `selectedVariant` ("Standard", "Pro Bundle", "Refurbished").
6. **Network & Error Handling:**
   - Inspected `app/src/main/java/com/rgi/shopsmart/core/network/interceptor/OfflineSimulationInterceptor.kt`.
   - Verified that `isOfflineSimulated` is an `AtomicBoolean`. When true, it throws `IOException("Offline simulation active (application-level network bypass)")` without modifying device hardware radios.
   - Inspected `core/designsystem/component/ErrorStateView.kt` and `OfflineBannerCard.kt`.

### Step 2: Automated Test Coverage Audit
Inspected existing tests in `app/src/test` and `app/src/androidTest`:
- `ProductRepositoryImplTest.kt` (5 unit tests)
- `ProductApiTest.kt` (4 MockWebServer tests)
- `ProductModelTest.kt` (3 unit tests)
- `OfflineSimulationInterceptorTest.kt` (2 unit tests)
- `CartCalculationTest.kt` (5 unit tests)
- `ExampleUnitTest.kt` (1 test)
- `ExampleInstrumentedTest.kt` (1 test)

Identified critical testing gaps:
1. Zero automated Jetpack Compose UI tests for catalogue screens (`ProductListingScreen`, `SearchScreen`, `ProductDetailsScreen`, `HomeScreen`, `CategoriesScreen`).
2. Missing ViewModel unit tests for `ProductListingViewModel`, `SearchViewModel`, `ProductDetailsViewModel`, `CategoriesViewModel`, and `HomeViewModel`.
3. Missing Room DAO integration tests for `ProductDao` covering SQL wildcards, case-insensitivity, and Unicode characters.
4. Missing DataStore preferences test for recent search truncation and deduplication.

### Step 3: Test Plan Formulation
Structured and authored the comprehensive Run 2 QA Test Plan covering the 7 core catalogue domains with 52 detailed test cases. Every test case contains:
- Unique Test Case ID
- Feature Name
- Exact Source Code Reference (file path and line numbers)
- Scenario Type (Positive, Negative, Boundary, Edge Case, Performance, Timing)
- Detailed Preconditions
- Clear Step-by-Step Execution Steps
- Explicit Expected Results (UI, State Flow, Database/Network)
- Priority Level (Critical, High, Medium, Low)
- **Automation Suitability** strategy with concrete technical justifications (e.g. Unit Test with Turbine/MockK, Compose UI Instrumented Test, Room In-Memory Test, MockWebServer Test, Manual Profiling).

---

## 2. Key Decisions & Rationale

1. **Distinguishing Verified Code from Assumptions:**
   - Explicitly noted that while `DummyJsonApiService` declares `searchProducts`, the presentation layer never uses it. The test plan evaluates search strictly against its verified implementation (local Room SQLite).
   - Documented that category counts on `CategoriesScreen` are not static values; they are dynamically aggregated from Room via `groupBy { it.category }`.
2. **Prioritization of Positive, Negative, and Boundary Scenarios:**
   - Included boundary cases for quantity limits (1 and 99), fallback ratings when featured threshold $\ge 4.7$ has no matches, empty search results, SQL wildcard queries (`%`, single quotes), and partial API failure resilience.
3. **Concrete Automation Suitability Recommendations:**
   - Rather than generic "Automated / Manual" labels, each test case specifies the exact automation layer (e.g., "Automated — ViewModel Unit Test with Turbine", "Automated — Compose UI Component Test", "Automated — Room DAO In-Memory Test").
4. **No Destructive Actions & No Code Changes:**
   - Strictly followed the restriction not to modify application source code, implement new features, or run destructive commands.

---

## 3. Discrepancies & Problems Identified in Codebase

1. **Dead / Unused Remote Search Endpoint:**
   - `DummyJsonApiService.kt:22-26` defines `searchProducts(@Query("q") query: String, @Query("limit") limit: Int = 10): DummyProductsResponseDto`.
   - `SearchViewModel` never calls this endpoint. Search is purely local to Room. If the remote database has new products that haven't been synced via category refresh, search will never find them.
2. **Suboptimal Search History Submission:**
   - In `SearchScreen.kt:67`, `viewModel.onSearchSubmitted(it)` is called inside `onQueryChange`. As a user types `"smartphones"`, every keystroke (`"s"`, `"sm"`, `"sma"`, etc.) is submitted to DataStore as a recent search, rapidly pushing older genuine searches out of the 8-item set.
3. **Hardcoded Category Pagination Limit:**
   - `ProductRepositoryImpl.kt:91` hardcodes `limit = 5` per category. Additional products in DummyJSON categories cannot be browsed or loaded.
4. **Espresso Reflection Issue on Android 16 (API 36 Baklava):**
   - On Android 16 previews, Espresso's `InputManagerEventInjectionStrategy` fails with `NoSuchMethodException` when injecting touch events. Compose UI tests should run on API 34/35 or via Robolectric.

---

## 4. Uncertainties & Architectural Risks Reported

1. **Coil Image Caching in True Zero-Network Environment:**
   - On a fresh install in Airplane mode, image URLs point to `cdn.dummyjson.com`. Coil displays `surfaceVariant` background placeholders without crashing, but product imagery is not pre-bundled in assets.
2. **Category Count Scalability:**
   - `CategoriesViewModel` fetches all products via `getAllProducts()` and performs in-memory `groupBy`. While efficient for 30 items, a larger catalogue should use a Room `SELECT category, COUNT(*) FROM products GROUP BY category` query.

---

## 5. Verification of Deliverables

- `mercor-model-mechanics/run-2/prompt.md` — Verified exact copy of user prompt.
- `mercor-model-mechanics/run-2/SHOPSMART_QA_TEST_PLAN.md` — Verified complete 52-test-case QA specification.
- `mercor-model-mechanics/run-2/activity-log.md` — Verified full audit trail, decisions, and problem analysis.
- **Application source code altered:** 0 files modified.
- **New features implemented:** 0.
- **Destructive commands executed:** 0.
