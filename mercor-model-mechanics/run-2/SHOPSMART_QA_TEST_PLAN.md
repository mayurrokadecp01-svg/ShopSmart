# ShopSmart Android — Product Catalogue QA Test Plan
**Run 2: Improved QA Engineering Specification**

| Document Attribute | Specification |
| :--- | :--- |
| **Document Version** | 2.0.0 (Run 2 — Verified Architecture Specification) |
| **Author** | Senior Android QA Engineer |
| **Application Under Test** | ShopSmart Native Android E-Commerce Application |
| **Application ID / Package** | `com.rgi.shopsmart` |
| **Target Architecture** | Jetpack Compose, Material 3, MVVM, Clean Architecture, Room Database (SQLite), Retrofit 2 + OkHttp 3, Hilt DI, Coroutines & Flow |
| **Target Subsystem** | Product Catalogue (Listing, Categories & Sorting, Search, Details, Loading States, API Error Handling, Offline Cache & Room SSOT) |
| **Date** | November 28, 2026 |

---

## 1. Executive Summary & Objective

This QA Test Plan establishes a rigorous, production-grade test specification for the **Product Catalogue** subsystem of the ShopSmart native Android application.

ShopSmart implements a **Single-Source-of-Truth (SSOT) offline-first architecture**. The UI layer strictly observes reactive Kotlin `Flow` streams from a local Room database (`ShopSmartDatabase`). Remote synchronization communicates with the DummyJSON REST API (`https://dummyjson.com/`). When network access is unavailable, slow, or intentionally bypassed via an OkHttp simulation interceptor, the application gracefully operates from Room SQLite, which is initialized on fresh install with a bundled 30-product snapshot across 6 canonical categories.

The objective of this document is to provide:
1. Codebase-verified technical analysis distinguishing implemented functionality from assumptions.
2. An audit of current automated test coverage and identification of critical testing gaps.
3. Fifty-two (52) formal test cases across the 7 required catalogue domains, specifying preconditions, step-by-step procedures, expected results, priorities, and concrete **automation suitability** strategies.
4. Documented technical uncertainties, architectural risks, and boundary edge cases.

---

## 2. Verified Implementation vs. Assumptions

To prevent defect misclassification, every feature under test was cross-checked against actual source code rather than documentation alone. The table below delineates verified code implementation from external assumptions:

| Feature / Subsystem | Verified Source Code Implementation | Identified Code Location | Documentation vs Code Divergence / Clarification |
| :--- | :--- | :--- | :--- |
| **Canonical Categories** | Exactly 6 hardcoded canonical categories: `laptops`, `smartphones`, `mens-watches`, `mens-shirts`, `furniture`, `beauty`. | `feature/home/HomeViewModel.kt:19-26` | Any other DummyJSON categories (e.g. `groceries`, `automotive`) are excluded from catalogue sync and browsing. |
| **Featured Products** | Filters local products with `rating >= 4.7`, capped at 6. If empty, falls back to `allProducts.take(4)`. | `feature/home/HomeViewModel.kt:47, 52` | Not an API endpoint; purely client-side evaluation of local Room entities. |
| **Special Offers** | Sorts local products by `discountPercentage` descending, capped at 8. If empty, falls back to `allProducts.drop(4).take(6)`. | `feature/home/HomeViewModel.kt:48, 53` | Client-side sort based on cached entity values. |
| **Product Sorting** | 4 sort options: `DEFAULT` (DB order), `PRICE_LOW_TO_HIGH`, `PRICE_HIGH_TO_LOW`, `RATING`. | `feature/product/ProductListingViewModel.kt:17-22, 75-83` | Sorting is performed in-memory on `rawProducts` collection; it does not issue new SQL queries. |
| **Search Mechanism** | Multi-field SQL query: `SELECT * FROM products WHERE title LIKE '%' \|\| :query \|\| '%' OR brand LIKE '%' \|\| :query \|\| '%' OR category LIKE '%' \|\| :query \|\| '%' ORDER BY id ASC`. | `core/database/dao/ProductDao.kt:21-28` | **Critical Finding:** Retrofit defines `searchProducts` (`DummyJsonApiService.kt:22-26`), but `SearchViewModel` **never** calls the API. Search is 100% local SQLite `LIKE`. |
| **Search Debounce** | Debounced by `300` milliseconds using Kotlin Coroutines `debounce(300)`. | `feature/search/SearchViewModel.kt:60` | Keystrokes within 300ms do not trigger repository emissions. |
| **Recent Searches** | Stored in DataStore as a `Set<String>` (max 8 items, deduplicated, prepended). Triggered on every query change in `SearchScreen.kt:67`. | `core/datastore/UserPreferencesRepository.kt:117-125` | Calling `onSearchSubmitted(it)` on every character change causes intermediate substrings to save to recent searches. |
| **Quantity Boundaries** | Quantity changes are guarded by `if (quantity in 1..99)`. | `feature/product/ProductDetailsViewModel.kt:55-58` | Decrement disabled at 1; increment disabled at 99. |
| **Dynamic Pricing** | Formatted via `String.format(Locale.US, "$%.2f", product.price * state.selectedQuantity)`. | `feature/product/ProductDetailsScreen.kt:111` | Bottom button text dynamically updates on quantity state change. |
| **Variant Selection** | Hardcoded chips: `"Standard"`, `"Pro Bundle"`, `"Refurbished"`. | `feature/product/ProductDetailsScreen.kt:232` | Cosmetic option tag attached to `CartEntity`; does not alter product unit price. |
| **Remote Category Sync** | Sequentially queries `GET products/category/{slug}?limit=5` for 6 categories. Try-catch per category preserves partial batches. | `core/data/repository/ProductRepositoryImpl.kt:85-122` | If $\ge 1$ category succeeds $\rightarrow$ `Resource.Success(Unit)`. If all 6 fail $\rightarrow$ `Resource.Error("Failed to refresh products from network")`. |
| **Initial Seeding** | Checks `productDao.getProductCount() == 0`. If true, deserializes `app/src/main/assets/seed_products.json` (30 products). | `core/data/seed/SeedDataLoader.kt:21-51` | Delivers 100% functional catalogue on fresh install even in Airplane mode. |
| **Offline Simulation** | `OfflineSimulationInterceptor` checks `AtomicBoolean`. When enabled, throws `IOException("Offline simulation active...")`. | `core/network/interceptor/OfflineSimulationInterceptor.kt:11-26` | Application-level bypass; does not alter device Wi-Fi/Cellular hardware radios. |
| **Demo Data Reset** | `SettingsScreen` wipes & re-seeds catalogue only. `DeveloperDiagnosticsScreen` wipes catalogue, cart, and wishlist, then re-seeds catalogue. | `feature/settings/SettingsViewModel.kt:57-71`, `feature/diagnostics/DiagnosticsViewModel.kt:88-98` | Both require confirmation in `ShopSmartConfirmDialog` before database execution. |

---

## 3. Test Coverage Audit & Gap Analysis

An audit of existing unit and instrumentation tests in `app/src/test` and `app/src/androidTest` revealed the following coverage status:

### Existing Automated Tests
- `ProductRepositoryImplTest.kt` (5 tests): Covers category API success, total failure, partial category failure, Room fallback reading, and product Flow mapping.
- `ProductApiTest.kt` (4 tests): Covers MockWebServer request verification for category products, search endpoint, single product endpoint, and 404 HTTP handling.
- `ProductModelTest.kt` (3 tests): Covers original price formula calculation, null original price when discount is 0, and cart item total price calculation.
- `OfflineSimulationInterceptorTest.kt` (2 tests): Covers default disabled state and atomic toggle state change.

### Identified Testing Gaps (Missing Coverage)
1. **Zero Automated Compose UI Tests:**
   - No UI tests exist for `ProductListingScreen`, `SearchScreen`, `ProductDetailsScreen`, `HomeScreen`, or `CategoriesScreen`.
   - Visual regression, screen recomposition, and user interaction click paths are currently unautomated.
2. **Missing ViewModel Unit Tests:**
   - `ProductListingViewModelTest` is missing: No automated verification of `applySort()` sorting algorithms, category slug routing, or error state emissions.
   - `SearchViewModelTest` is missing: No automated verification of 300ms debounce timing, empty query handling, or recent search DataStore integration.
   - `ProductDetailsViewModelTest` is missing: No automated verification of `1..99` quantity boundary limits or cart insertion parameters.
   - `CategoriesViewModelTest` is missing: No automated verification of category item count aggregation (`groupBy`).
   - `HomeViewModelTest` is missing: No automated verification of the 4.7 rating filter or sync state updates.
3. **Missing Room DAO Integration Tests:**
   - `ProductDaoTest` is missing: No verification of SQLite `LIKE` edge cases (e.g. `%` wildcards, single quotes, uppercase vs lowercase collation, non-Latin Unicode characters, empty strings).
4. **DataStore Preferences Test Gap:**
   - No test verifying that `UserPreferencesRepository.addRecentSearch` strictly truncates to 8 entries and deduplicates duplicate search terms.

---

## 4. Test Suite 1: Product Listing

### Domain Architecture
- **Screens**: `HomeScreen` (`feature/home/HomeScreen.kt`), `ProductListingScreen` (`feature/product/ProductListingScreen.kt`).
- **ViewModels**: `HomeViewModel` (`feature/home/HomeViewModel.kt`), `ProductListingViewModel` (`feature/product/ProductListingViewModel.kt`).
- **Components**: `ProductGridCard` (`core/designsystem/component/ProductGridCard.kt`), `EmptyStateView` (`core/designsystem/component/EmptyStateView.kt`).

---

#### TC-PL-001: Featured Products Rendering on Home Screen
- **Feature**: Product Listing — Home Featured
- **Source Code**: `feature/home/HomeViewModel.kt:47, 52`, `HomeScreen.kt:188-215`
- **Scenario Type**: Positive
- **Preconditions**: Application installed with default 30 seed products.
- **Test Steps**:
  1. Launch ShopSmart and navigate to Home screen.
  2. Scroll to the "Featured Products" section.
  3. Inspect the displayed product cards and count.
- **Expected Result**: Displays up to 6 products, all with `rating >= 4.7`. Each card renders thumbnail, brand (uppercase), title, rating star, and price.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`HomeViewModelTest`) + Compose UI Screenshot Test.

#### TC-PL-002: Featured Products Fallback when Ratings are Low
- **Feature**: Product Listing — Home Featured Fallback
- **Source Code**: `feature/home/HomeViewModel.kt:52`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Local database modified such that 0 products have `rating >= 4.7`.
- **Test Steps**:
  1. Seed database with products having `rating < 4.7`.
  2. Launch app and observe "Featured Products" on Home screen.
- **Expected Result**: Fallback condition executes: `if (featured.isNotEmpty()) featured else allProducts.take(4)`. Exactly the first 4 products from the catalogue are rendered.
- **Priority**: Medium
- **Automation Suitability**: Automated — Unit Test (`HomeViewModelTest`) with Fake Repository.

#### TC-PL-003: Special Offers (Discount Sorting) on Home Screen
- **Feature**: Product Listing — Home Popular Discounts
- **Source Code**: `feature/home/HomeViewModel.kt:48, 53`, `HomeScreen.kt:216-257`
- **Scenario Type**: Positive
- **Preconditions**: Application running on Home screen.
- **Test Steps**:
  1. Scroll down to the "Special Offers" section.
  2. Compare the discount percentages of consecutive items.
- **Expected Result**: Displays up to 8 products ordered by `discountPercentage` descending. Each item with a discount displays a percentage discount badge (e.g. `-12%`) and strikethrough original price.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test (`HomeViewModelTest`) with Turbine.

#### TC-PL-004: Product Grid Card UI Composition & Data Binding
- **Feature**: Product Listing — Grid Card Component
- **Source Code**: `core/designsystem/component/ProductGridCard.kt:46-202`
- **Scenario Type**: Positive
- **Preconditions**: Product listing screen open (e.g., Laptops).
- **Test Steps**:
  1. Inspect an individual `ProductGridCard` on screen.
  2. Verify: thumbnail aspect ratio is 1.1f, brand is uppercase, title is capped at 1 line with ellipsis overflow, rating has gold star icon (`#F59E0B`), and price is formatted `$%.2f`.
- **Expected Result**: All UI elements render without overlapping text or clipped prices according to Material Design 3 guidelines.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Component Test (`ProductGridCardTest`).

#### TC-PL-005: Quick "Add to Cart" Action from Card
- **Feature**: Product Listing — Quick Cart Action
- **Source Code**: `feature/product/ProductListingScreen.kt:103-108`, `ProductListingViewModel.kt:85-95`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen; bottom bar cart badge count = 0.
- **Test Steps**:
  1. Tap the `+` (Add to Cart) icon button on any product card.
  2. Observe Snackbar notification.
  3. Inspect bottom navigation bar cart badge.
  4. Navigate to Cart screen (Tab 4).
- **Expected Result**: Snackbar appears: `"Added '<Product Title>' to cart"`. Bottom bar cart badge increments to 1. Cart screen contains item with `quantity = 1`.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test (`ProductListingScreenTest`).

#### TC-PL-006: Quick Wishlist Toggle from Card
- **Feature**: Product Listing — Quick Wishlist Action
- **Source Code**: `feature/product/ProductListingScreen.kt:96-102`, `ProductListingViewModel.kt:97-107`
- **Scenario Type**: Positive
- **Preconditions**: Product listing open; target item is un-wishlisted.
- **Test Steps**:
  1. Tap heart icon on card $\rightarrow$ Observe visual state and snackbar.
  2. Navigate to Wishlist screen (Tab 3) $\rightarrow$ Verify presence.
  3. Return to Product Listing and tap heart icon again $\rightarrow$ Observe state.
- **Expected Result**: First tap fills heart red (`MaterialTheme.colorScheme.error`), shows `"Added to Wishlist"`, and increments wishlist badge. Second tap reverts heart to outline, shows `"Removed from Wishlist"`, and decrements badge.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`) + Compose UI Test.

#### TC-PL-007: Product Listing Empty State
- **Feature**: Product Listing — Empty State View
- **Source Code**: `feature/product/ProductListingScreen.kt:70-76`, `EmptyStateView.kt:21-65`
- **Scenario Type**: Negative / Boundary
- **Preconditions**: Navigating to `product_listing_route/Empty/empty-slug` where 0 matching products exist.
- **Test Steps**:
  1. Open product listing screen with an empty product set.
  2. Verify screen content when `isLoading == false`.
  3. Tap `"Go Back"` action button.
- **Expected Result**: `EmptyStateView` renders with title `"No Products Found"`, message `"We couldn't find any products in this category right now."`, and action `"Go Back"`. Tapping action pops backstack.
- **Priority**: Medium
- **Automation Suitability**: Automated — Compose UI Component Test.

#### TC-PL-008: Rapid Grid Scrolling & Image Loading Performance
- **Feature**: Product Listing — Performance & Lazy Layout
- **Source Code**: `feature/product/ProductListingScreen.kt:78-111`, `ProductGridCard.kt:77-83`
- **Scenario Type**: Performance / Edge Case
- **Preconditions**: Product listing screen populated with 30 items.
- **Test Steps**:
  1. Rapidly fling and scroll up and down through the grid.
  2. Observe UI thread frame drops, memory allocation, and Coil image lifecycle.
- **Expected Result**: Grid maintains smooth 60/120 fps scroll performance without ANR. Off-screen images are recycled; on-screen images render placeholders before loading.
- **Priority**: Medium
- **Automation Suitability**: Manual — Device Performance Profiling (Android Studio Profiler / Macrobenchmark).

---

## 5. Test Suite 2: Category Filtering & Sorting

### Domain Architecture
- **Screens**: `CategoriesScreen` (`feature/categories/CategoriesScreen.kt`), `ProductListingScreen` (`feature/product/ProductListingScreen.kt`).
- **ViewModels**: `CategoriesViewModel` (`feature/categories/CategoriesViewModel.kt`), `ProductListingViewModel` (`feature/product/ProductListingViewModel.kt`).
- **Components**: `CategoryGridCard` (`core/designsystem/component/CategoryGridCard.kt`), `ShopSmartFilterChip` (`core/designsystem/component/ShopSmartFilterChip.kt`).

---

#### TC-CAT-001: 6 Canonical Categories Grid Rendering
- **Feature**: Category Filtering — Canonical Categories
- **Source Code**: `feature/home/HomeViewModel.kt:19-26`, `feature/categories/CategoriesScreen.kt:45-63`
- **Scenario Type**: Positive
- **Preconditions**: Default 30 seed products loaded.
- **Test Steps**:
  1. Open ShopSmart and tap Categories tab (Tab 2).
  2. Count and inspect the rendered category cards.
- **Expected Result**: Exactly 6 categories appear: Laptops, Smartphones, Watches, Fashion, Furniture, Beauty. Each card shows designated image, name, and item count.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`CategoriesScreenTest`).

#### TC-CAT-002: Dynamic Category Item Count Aggregation
- **Feature**: Category Filtering — Live Product Counts
- **Source Code**: `feature/categories/CategoriesViewModel.kt:34-48`
- **Scenario Type**: Positive / Integration
- **Preconditions**: On Categories screen.
- **Test Steps**:
  1. Observe initial item count badges (5 items each for default 30-product seed).
  2. Sync new products via Diagnostics sync or Room database insertion.
  3. Observe category badges without manual screen refresh.
- **Expected Result**: Counts are computed dynamically via `products.groupBy { it.category }`. Badge counts update automatically as Room emits new data via Flow.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`CategoriesViewModelTest`) with Turbine.

#### TC-CAT-003: Category Navigation from Categories Screen
- **Feature**: Category Filtering — Navigation
- **Source Code**: `feature/categories/CategoriesScreen.kt:59`, `core/navigation/ShopSmartAppNavHost.kt:142-147`
- **Scenario Type**: Positive
- **Preconditions**: On Categories screen.
- **Test Steps**:
  1. Tap the "Laptops" category card.
  2. Inspect the navigated screen route and Top App Bar title.
- **Expected Result**: Navigates to `product_listing_route/Laptops/laptops`. Top App Bar title displays `"Laptops"`. Grid displays only products where `category == "laptops"`.
- **Priority**: Critical
- **Automation Suitability**: Automated — Navigation Compose Test (`ShopSmartAppNavHostTest`).

#### TC-CAT-004: Home Screen Horizontal Category Rail Navigation
- **Feature**: Category Filtering — Home Category Rail
- **Source Code**: `feature/home/HomeScreen.kt:117-166`
- **Scenario Type**: Positive
- **Preconditions**: On Home screen.
- **Test Steps**:
  1. Locate the horizontal Categories scroller under Spring Tech Drop banner.
  2. Scroll horizontally to "Fashion" chip.
  3. Tap "Fashion".
- **Expected Result**: Navigates to `product_listing_route/Fashion/mens-shirts`. Top App Bar title displays `"Fashion"`. Displays only fashion items.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`HomeScreenTest`).

#### TC-CAT-005: Sorting — Price: Low to High
- **Feature**: Category Filtering — Sorting Algorithm
- **Source Code**: `feature/product/ProductListingViewModel.kt:76-83`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Laptops" (5 items with varying prices).
- **Test Steps**:
  1. Tap `"Price: Low to High"` filter chip.
  2. Inspect product order in grid.
- **Expected Result**: Chip is selected. Products sort in ascending order: `rawProducts.sortedBy { it.price }` ($899.00 $\le$ $1499.99 $\le$ $1749.00 $\le$ $1899.99 $\le$ $1999.00).
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

#### TC-CAT-006: Sorting — Price: High to Low
- **Feature**: Category Filtering — Sorting Algorithm
- **Source Code**: `feature/product/ProductListingViewModel.kt:76-83`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Laptops".
- **Test Steps**:
  1. Tap `"Price: High to Low"` filter chip.
  2. Inspect product order in grid.
- **Expected Result**: Chip is selected. Products sort in descending order: `rawProducts.sortedByDescending { it.price }` ($1999.00 $\ge$ $1899.99 $\ge$ $1749.00 $\ge$ $1499.99 $\ge$ $899.00).
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

#### TC-CAT-007: Sorting — Highest Rated
- **Feature**: Category Filtering — Sorting Algorithm
- **Source Code**: `feature/product/ProductListingViewModel.kt:76-83`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Smartphones".
- **Test Steps**:
  1. Tap `"Highest Rated"` filter chip.
  2. Inspect product ratings.
- **Expected Result**: Chip is selected. Products sort in descending order: `rawProducts.sortedByDescending { it.rating }`. Tapping `"All"` restores initial database order.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

---

## 6. Test Suite 3: Product Search

### Domain Architecture
- **Screen**: `SearchScreen` (`feature/search/SearchScreen.kt`).
- **ViewModel**: `SearchViewModel` (`feature/search/SearchViewModel.kt`).
- **DAO & Query**: `ProductDao.searchProducts` (`core/database/dao/ProductDao.kt:21-28`).
- **Preferences**: `UserPreferencesRepository` (`core/datastore/UserPreferencesRepository.kt:113-131`).
- **Component**: `ShopSmartSearchBar` (`core/designsystem/component/ShopSmartSearchBar.kt`).

---

#### TC-SRCH-001: Initial Search Blank State
- **Feature**: Product Search — Initial Prompt View
- **Source Code**: `feature/search/SearchScreen.kt:90-142`
- **Scenario Type**: Positive
- **Preconditions**: Fresh app launch; DataStore has no saved recent searches.
- **Test Steps**:
  1. Tap Search magnifying glass icon in Home screen Top App Bar.
  2. Inspect search screen.
- **Expected Result**: Top App Bar contains `ShopSmartSearchBar` with placeholder `"Search electronics, shirts, watches..."`. Empty query shows initial state: title `"Search ShopSmart"`, description `"Type a product title, category, or brand to find what you are looking for."`.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`SearchScreenTest`).

#### TC-SRCH-002: 300ms Debounce Timing
- **Feature**: Product Search — Coroutine Debounce
- **Source Code**: `feature/search/SearchViewModel.kt:60-73`
- **Scenario Type**: Timing / Performance
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter text characters rapidly (e.g. "M", "a", "c") with $< 100$ms between keystrokes.
  2. Observe query execution timing.
- **Expected Result**: Flow debounce postpones database query until 300ms elapse without a new keystroke, preventing database churn.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test (`SearchViewModelTest`) using `TestCoroutineScheduler.advanceTimeBy(300)`.

#### TC-SRCH-003: Multi-Field Matching — Product Title Substring
- **Feature**: Product Search — Title Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"Pro"` into search bar.
  2. Wait 300ms for results.
- **Expected Result**: Returns all products containing "Pro" in title (e.g., MacBook Pro 14 M3, iPhone 15 Pro, iPhone 13 Pro).
- **Priority**: Critical
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-004: Multi-Field Matching — Brand Substring
- **Feature**: Product Search — Brand Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"Dell"` into search bar.
- **Expected Result**: Returns products where `brand LIKE '%Dell%'` (e.g. Dell XPS 13 Plus). Non-Dell products are excluded.
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-005: Multi-Field Matching — Category Substring
- **Feature**: Product Search — Category Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"watches"` into search bar.
- **Expected Result**: Returns products where `category LIKE '%watches%'` (all mens-watches items).
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-006: Case-Insensitivity & SQL Special Character Safety
- **Feature**: Product Search — SQL Collation & Injection Resilience
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter uppercase `"APPLE"`, lowercase `"apple"`, and mixed case `"aPpLe"`.
  2. Enter SQL wildcard character: `"%"`.
  3. Enter single quote: `"' OR '1'='1"`.
- **Expected Result**: Step 1 yields identical results regardless of casing (case-insensitive SQLite LIKE). Steps 2 and 3 do not crash, throw SQLiteException, or cause SQL injection; Room parameter binding safely treats characters as string literals.
- **Priority**: Critical
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-007: Zero Results Found State
- **Feature**: Product Search — No Results View
- **Source Code**: `feature/search/SearchScreen.kt:143-149`
- **Scenario Type**: Negative
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter non-existent keyword: `"NonExistentWidget404"`.
  2. Wait 300ms for debounce.
- **Expected Result**: `EmptyStateView` appears with title `"No Results Found"` and message `"We couldn't find matches for \"NonExistentWidget404\". Try a different search term."`. Grid is empty.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`SearchScreenTest`).

#### TC-SRCH-008: Recent Searches Persistence & Clear All
- **Feature**: Product Search — DataStore Recent Searches
- **Source Code**: `core/datastore/UserPreferencesRepository.kt:113-131`, `feature/search/SearchScreen.kt:92-135`
- **Scenario Type**: Positive / Boundary
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter 9 distinct search terms sequentially.
  2. Clear search bar and inspect "Recent Searches" section.
  3. Tap one of the assist chips $\rightarrow$ Verify query populates and executes.
  4. Tap `"Clear all"` button.
- **Expected Result**: Exactly 8 recent searches are retained (oldest 9th term dropped via `.take(8)`). Tapping an assist chip fills search bar and triggers search. Tapping "Clear all" wipes DataStore preference and restores initial "Search ShopSmart" state.
- **Priority**: High
- **Automation Suitability**: Automated — Unit / Integration Test (`UserPreferencesRepositoryTest`).

---

## 7. Test Suite 4: Product Details

### Domain Architecture
- **Screen**: `ProductDetailsScreen` (`feature/product/ProductDetailsScreen.kt`).
- **ViewModel**: `ProductDetailsViewModel` (`feature/product/ProductDetailsViewModel.kt`).
- **Repository / DAO**: `ProductRepository.getProductById` (`core/data/repository/ProductRepositoryImpl.kt:46-53`).
- **Components**: `ShopSmartQuantityCounter` (`core/designsystem/component/ShopSmartQuantityCounter.kt`), `ShopSmartPrimaryButton` (`core/designsystem/component/ShopSmartButtons.kt`).

---

#### TC-DET-001: Details Screen Navigation & Data Population
- **Feature**: Product Details — View Rendering
- **Source Code**: `feature/product/ProductDetailsScreen.kt:127-285`, `ProductDetailsViewModel.kt:41-52`
- **Scenario Type**: Positive
- **Preconditions**: On Home or Listing screen.
- **Test Steps**:
  1. Tap product "MacBook Pro 14 M3" (ID 1, Price $1999.00, Discount 10.0%, Stock 18, Brand Apple).
  2. Inspect details screen.
- **Expected Result**: Top App Bar shows `"MacBook Pro 14 M3"`. Image renders with `-10%` discount badge. Brand displays `"APPLE"`. Stock shows `"In Stock"`. Price shows `$1999.00`; strikethrough price shows original price ($\approx \$2221.11$). Specifications card displays 18 units, Apple, Laptops, 100% Genuine.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test (`ProductDetailsScreenTest`).

#### TC-DET-002: Dynamic Price Recalculation on Quantity Change
- **Feature**: Product Details — Dynamic Pricing
- **Source Code**: `feature/product/ProductDetailsScreen.kt:111`, `ProductDetailsViewModel.kt:54-58`
- **Scenario Type**: Positive / Mathematical
- **Preconditions**: Viewing product with unit price $1499.99 ("Dell XPS 13 Plus"). Quantity = 1.
- **Test Steps**:
  1. Observe bottom bar button text at quantity 1.
  2. Tap increment button (`+`) to set quantity = 2.
  3. Tap increment button (`+`) to set quantity = 3.
- **Expected Result**:
  - Quantity 1: `"Add to Cart • $1499.99"`
  - Quantity 2: `"Add to Cart • $2999.98"`
  - Quantity 3: `"Add to Cart • $4499.97"`
  - Bottom bar button text dynamically recalculates without latency using US locale formatting `$%.2f`.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`) + Compose UI Test.

#### TC-DET-003: Quantity Lower Bound Enforcement (Minimum = 1)
- **Feature**: Product Details — Quantity Bounds
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:55-58`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Product details open with default quantity = 1.
- **Test Steps**:
  1. Tap decrement button (`-`) when quantity is 1.
  2. Inspect quantity value and bottom button text.
- **Expected Result**: Guard `if (quantity in 1..99)` prevents reduction below 1. Quantity remains 1; price remains unchanged.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`).

#### TC-DET-004: Quantity Upper Bound Enforcement (Maximum = 99)
- **Feature**: Product Details — Quantity Bounds
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:55-58`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Product details open. Quantity set to 99 via ViewModel or repeated taps.
- **Test Steps**:
  1. Attempt to tap increment button (`+`) when quantity is 99.
- **Expected Result**: Guard `if (quantity in 1..99)` rejects value 100. Quantity remains locked at 99.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`).

#### TC-DET-005: Variant Selection
- **Feature**: Product Details — Variant Options
- **Source Code**: `feature/product/ProductDetailsScreen.kt:224-240`, `ProductDetailsViewModel.kt:60-62`
- **Scenario Type**: Positive
- **Preconditions**: Product details open. Default variant is "Standard".
- **Test Steps**:
  1. Tap `"Pro Bundle"`.
  2. Tap `"Refurbished"`.
  3. Tap `"Standard"`.
- **Expected Result**: Tapped chip becomes selected; previous chip deselects. State flow `selectedVariant` updates accordingly.
- **Priority**: Medium
- **Automation Suitability**: Automated — ViewModel Unit Test + Compose UI Test.

#### TC-DET-006: Stock Badge Rendering (In Stock vs Out of Stock)
- **Feature**: Product Details — Stock Indicator
- **Source Code**: `feature/product/ProductDetailsScreen.kt:197`, `core/designsystem/component/ShopSmartBadges.kt:39-55`
- **Scenario Type**: Positive / Boundary
- **Preconditions**: Product with `stock > 0` vs product with `stock == 0`.
- **Test Steps**:
  1. Open details for product with `stock = 18` $\rightarrow$ Inspect badge.
  2. Open details for product with `stock = 0` $\rightarrow$ Inspect badge.
- **Expected Result**: Step 1 displays green `"In Stock"` badge (`stock > 0`). Step 2 displays error-colored `"Out of Stock"` badge (`stock <= 0`).
- **Priority**: Medium
- **Automation Suitability**: Automated — Compose UI Component Test.

#### TC-DET-007: Add to Cart Execution with Selected Parameters
- **Feature**: Product Details — Cart Integration
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:77-91`, `ProductDetailsScreen.kt:110-120`
- **Scenario Type**: Positive
- **Preconditions**: Quantity set to 3; variant set to "Pro Bundle".
- **Test Steps**:
  1. Tap `"Add to Cart • $XXXX.XX"` button.
  2. Observe Snackbar notification.
  3. Open Cart screen (Tab 4).
- **Expected Result**: Snackbar appears: `"Added 3 item(s) to Cart"`. Room `cart_items` table contains entry with `quantity = 3` and `variant = "Pro Bundle"`. Cart badge increments.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test.

#### TC-DET-008: Wishlist Toggle from Details Top App Bar
- **Feature**: Product Details — Wishlist Integration
- **Source Code**: `feature/product/ProductDetailsScreen.kt:76-85`, `ProductDetailsViewModel.kt:64-75`
- **Scenario Type**: Positive
- **Preconditions**: Product details open; item un-wishlisted.
- **Test Steps**:
  1. Tap heart icon in Top App Bar $\rightarrow$ Observe icon change.
  2. Back-navigate to previous list $\rightarrow$ Observe item card.
- **Expected Result**: Heart changes to solid red (`Icons.Filled.Favorite`). Returning to product list shows card heart is also red (reactive Flow observation).
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Instrumented Test.

---

## 8. Test Suite 5: Loading States & Shimmer Transitions

### Domain Architecture
- **Components**: `ShimmerGridPlaceholder` (`core/designsystem/component/ShimmerGridPlaceholder.kt`), Coil `AsyncImage`.
- **ViewModels**: `ProductListingViewModel.isLoading`, `SearchViewModel.isSearching`, `ProductDetailsViewModel.isLoading`, `DiagnosticsViewModel.isSyncing`.

---

#### TC-LOAD-001: Shimmer Grid Placeholder Layout & Animation
- **Feature**: Loading States — Shimmer Component
- **Source Code**: `core/designsystem/component/ShimmerGridPlaceholder.kt:33-116`
- **Scenario Type**: UI / Component
- **Preconditions**: Shimmer placeholder displayed during data load.
- **Test Steps**:
  1. Inspect `ShimmerGridPlaceholder` composition.
  2. Verify animation specification: linear gradient translates with `tween(1200, easing = FastOutSlowInEasing)` in an infinite restart loop.
- **Expected Result**: Renders 6 placeholder skeleton cards in a 2-column grid. Shimmer smoothly sweeps across thumbnail and text skeletons without stutter.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Screenshot / Visual Regression Test.

#### TC-LOAD-002: Product Listing Loading Transition & State Guard
- **Feature**: Loading States — Empty State Guard
- **Source Code**: `feature/product/ProductListingScreen.kt:70`, `ProductListingViewModel.kt:29, 56, 82`
- **Scenario Type**: State / Lifecycle
- **Preconditions**: Navigating to Product Listing screen.
- **Test Steps**:
  1. Trigger screen load with simulated 500ms delay.
  2. Observe UI during delay.
- **Expected Result**: `state.isLoading` is true initially. Empty state view is strictly guarded: `if (state.products.isEmpty() && !state.isLoading)`. "No Products Found" **never** flickers before products load.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`) with Coroutines test scheduler.

#### TC-LOAD-003: Search Debounce Loading Indicator
- **Feature**: Loading States — Search In-Progress State
- **Source Code**: `feature/search/SearchViewModel.kt:77`, `SearchScreen.kt:143`
- **Scenario Type**: State / Transition
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter query text.
  2. Inspect `state.isSearching` during the 300ms debounce interval.
- **Expected Result**: `isSearching` transitions to true immediately on non-blank input. "No Results Found" is suppressed while `isSearching == true`.
- **Priority**: Medium
- **Automation Suitability**: Automated — Unit Test (`SearchViewModelTest`).

#### TC-LOAD-004: Product Details Initial Loading State
- **Feature**: Loading States — Product Details Initial Load
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:21, 48`, `ProductDetailsScreen.kt:127`
- **Scenario Type**: State / Lifecycle
- **Preconditions**: Opening product details.
- **Test Steps**:
  1. Inspect UI state before `productRepository.getProductById` emits entity.
- **Expected Result**: `isLoading` defaults to true. UI gracefully skips null product body without NullPointerExceptions until emission occurs.
- **Priority**: Medium
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`).

#### TC-LOAD-005: Coil Asynchronous Image Loading & Placeholders
- **Feature**: Loading States — Coil Image Placeholder
- **Source Code**: `core/designsystem/component/ProductGridCard.kt:77-83`
- **Scenario Type**: UI / Network
- **Preconditions**: Slow network connection.
- **Test Steps**:
  1. Navigate to newly fetched products with uncached images.
  2. Observe image containers while downloading.
- **Expected Result**: Image box displays `surfaceVariant` background color while downloading. Image cross-fades upon completion. Download errors log to `ShopSmartImage` tag without crashing.
- **Priority**: Medium
- **Automation Suitability**: Manual — Network Throttling / Device Inspection.

#### TC-LOAD-006: Developer Diagnostics Syncing & Resetting Progress States
- **Feature**: Loading States — Diagnostics Controls
- **Source Code**: `feature/diagnostics/DeveloperDiagnosticsScreen.kt:190-201, 237-243`, `DiagnosticsViewModel.kt:75, 90`
- **Scenario Type**: State / UI
- **Preconditions**: Developer Diagnostics screen open.
- **Test Steps**:
  1. Tap `"Sync Now"` $\rightarrow$ Observe button state and label.
  2. Tap `"Reset Demo Data"` and confirm $\rightarrow$ Observe button progress indicator.
- **Expected Result**: "Sync Now" button disables and shows `"Syncing..."` while `isSyncing == true`. "Reset Demo Data" shows circular progress indicator while `isResetting == true`.
- **Priority**: Low
- **Automation Suitability**: Automated — Compose UI Test.

---

## 9. Test Suite 6: API Error Handling & Network Resilience

### Domain Architecture
- **API**: `DummyJsonApiService` (`core/network/api/DummyJsonApiService.kt`).
- **Repository**: `ProductRepositoryImpl.refreshProducts` (`core/data/repository/ProductRepositoryImpl.kt:85-122`).
- **Interceptor**: `OfflineSimulationInterceptor` (`core/network/interceptor/OfflineSimulationInterceptor.kt`).
- **Components**: `ErrorStateView` (`core/designsystem/component/ErrorStateView.kt`), `ShopSmartMainTopAppBar` (`core/designsystem/component/ShopSmartMainTopAppBar.kt`).

---

#### TC-ERR-001: Total Network Outage during Catalogue Refresh
- **Feature**: API Error Handling — Total Network Failure
- **Source Code**: `core/data/repository/ProductRepositoryImpl.kt:116-121`, `feature/home/HomeViewModel.kt:61-72`
- **Scenario Type**: Negative / Resilience
- **Preconditions**: Device in Airplane mode or offline simulation enabled.
- **Test Steps**:
  1. Trigger catalogue refresh via `refreshProducts()` or Home screen launch.
  2. Inspect repository return value and Home screen UI state.
- **Expected Result**: OkHttp throws `IOException`. `remoteEntities` remains empty. Repository returns `Resource.Error("Failed to refresh products from network")`. Top App Bar sync badge displays `"Cached"`. Existing Room data is **not** wiped.
- **Priority**: Critical
- **Automation Suitability**: Automated — Unit Test (`ProductRepositoryImplTest: scenario 2`).

#### TC-ERR-002: Partial Category API Failure Resilience
- **Feature**: API Error Handling — Partial Batch Resilience
- **Source Code**: `core/data/repository/ProductRepositoryImpl.kt:90-115`
- **Scenario Type**: Negative / Resilience
- **Preconditions**: MockWebServer configured where 2 categories (laptops, furniture) return HTTP 500, while the remaining 4 categories return HTTP 200.
- **Test Steps**:
  1. Call `ProductRepositoryImpl.refreshProducts()`.
  2. Inspect returned `Resource` and Room upsert batch.
- **Expected Result**: Exception in category loop is caught: `catch (catError: Exception)`. The 4 successful categories are upserted to Room. Because `remoteEntities.isNotEmpty()`, repository returns `Resource.Success(Unit)`.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test (`ProductRepositoryImplTest: scenario 3`).

#### TC-ERR-003: HTTP 404 Not Found on Single Product Fetch
- **Feature**: API Error Handling — 404 Not Found
- **Source Code**: `core/network/api/DummyJsonApiService.kt:28-31`, `ProductApiTest.kt:152-163`
- **Scenario Type**: Negative
- **Preconditions**: Mock server enqueued with HTTP 404 for product ID 9999.
- **Test Steps**:
  1. Call `apiService.getProductById(9999)`.
- **Expected Result**: Throws `retrofit2.HttpException` with code 404. Application catches exception without unhandled runtime crash.
- **Priority**: High
- **Automation Suitability**: Automated — MockWebServer Unit Test (`ProductApiTest`).

#### TC-ERR-004: HTTP 500 / 503 Internal Server Error Handling
- **Feature**: API Error Handling — Server Outage
- **Source Code**: `core/data/repository/ProductRepositoryImpl.kt:119-121`
- **Scenario Type**: Negative
- **Preconditions**: Server returning HTTP 500 or 503 on category endpoints.
- **Test Steps**:
  1. Trigger sync when backend returns 5xx.
- **Expected Result**: Exception is caught; repository returns `Resource.Error`. UI falls back to local Room database cached data without crashing.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test with MockWebServer.

#### TC-ERR-005: Socket Timeout Resilience
- **Feature**: API Error Handling — Timeout
- **Source Code**: `di/NetworkModule.kt`, `core/data/repository/ProductRepositoryImpl.kt:119-121`
- **Scenario Type**: Boundary / Network
- **Preconditions**: Proxy configured to delay responses beyond OkHttp read timeout (30s).
- **Test Steps**:
  1. Trigger catalogue refresh on slow connection.
- **Expected Result**: `SocketTimeoutException` is caught gracefully; repository emits `Resource.Error`; UI progress indicator terminates cleanly.
- **Priority**: Medium
- **Automation Suitability**: Automated — Unit Test with MockWebServer (`MockResponse().setSocketPolicy(NO_RESPONSE)`).

#### TC-ERR-006: Top App Bar Offline Sync Badge State Transition
- **Feature**: API Error Handling — Sync Indicator
- **Source Code**: `core/designsystem/component/ShopSmartMainTopAppBar.kt:43`, `feature/home/HomeViewModel.kt:54, 68`
- **Scenario Type**: Positive / UI
- **Preconditions**: Home screen open.
- **Test Steps**:
  1. When online and refreshed: Observe sync badge.
  2. Enable offline simulation in Diagnostics and return to Home: Observe badge.
- **Expected Result**: Step 1 displays `"Synced"` (green cloud check icon). Step 2 displays `"Cached"` (neutral/amber cloud-off icon).
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Component Test.

#### TC-ERR-007: ErrorStateView Component & Retry Callback
- **Feature**: API Error Handling — Error UI View
- **Source Code**: `core/designsystem/component/ErrorStateView.kt:21-65`
- **Scenario Type**: UI / Component
- **Preconditions**: `ErrorStateView` displayed on screen.
- **Test Steps**:
  1. Inspect layout: error outline icon (56dp), error title, description, and "Retry" button.
  2. Tap "Retry" button.
- **Expected Result**: `onRetry` lambda is executed exactly once to re-attempt data retrieval.
- **Priority**: Medium
- **Automation Suitability**: Automated — Compose UI Component Test (`ErrorStateViewTest`).

---

## 10. Test Suite 7: Offline & Cached Catalogue Behaviour

### Domain Architecture
- **SSOT**: Room Database `ShopSmartDatabase` (`core/database/ShopSmartDatabase.kt`, table `products`).
- **Seed Loader**: `SeedDataLoader` (`core/data/seed/SeedDataLoader.kt`).
- **Offline Interceptor**: `OfflineSimulationInterceptor` (`core/network/interceptor/OfflineSimulationInterceptor.kt`).
- **Telemetry & Reset**: `DeveloperDiagnosticsScreen`, `SettingsScreen`.

---

#### TC-OFF-001: Fresh Install Auto-Seeding in Complete Airplane Mode
- **Feature**: Offline Catalogue — Zero-Network Seeding
- **Source Code**: `core/data/seed/SeedDataLoader.kt:21-51`, `core/data/repository/ProductRepositoryImpl.kt:87, 125`
- **Scenario Type**: Critical Positive / Architecture
- **Preconditions**: App data wiped (`pm clear com.rgi.shopsmart`); device placed in Airplane mode (no Wi-Fi/Cellular).
- **Test Steps**:
  1. Launch ShopSmart for the first time while offline.
  2. Skip onboarding and select "Continue as Guest".
  3. Browse Home screen and Categories.
- **Expected Result**: `SeedDataLoader.seedIfNeeded()` detects count == 0 and populates Room with 30 items from `seed_products.json`. All 6 categories show 5 items each. Full browsing, details, and search work 100% offline.
- **Priority**: Critical
- **Automation Suitability**: Automated — InstrumentedTest on Offline Emulator + Room In-Memory Test.

#### TC-OFF-002: Offline Product Browsing & Details Navigation
- **Feature**: Offline Catalogue — Offline Browsing
- **Source Code**: `feature/product/ProductListingScreen.kt`, `feature/product/ProductDetailsScreen.kt`
- **Scenario Type**: Positive / Offline
- **Preconditions**: Device in Airplane mode; catalogue seeded.
- **Test Steps**:
  1. Open Categories tab $\rightarrow$ Tap "Smartphones" $\rightarrow$ Tap "iPhone 13 Pro".
  2. Inspect specifications, description, and pricing.
- **Expected Result**: All screens populate instantly from local Room SQLite without network errors, blank pages, or blocking dialogs.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test on Offline Emulator.

#### TC-OFF-003: Offline Multi-Field Search Execution
- **Feature**: Offline Catalogue — Local Search
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`, `feature/search/SearchViewModel.kt:67`
- **Scenario Type**: Positive / Offline
- **Preconditions**: Device in Airplane mode.
- **Test Steps**:
  1. Open Search screen.
  2. Search for `"MacBook"` or `"Apple"`.
- **Expected Result**: Search executes locally against Room SQLite; matching products render immediately without network dependency.
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO Test (`ProductDaoTest`).

#### TC-OFF-004: Offline Cart & Wishlist Cross-Table Flow Reactivity
- **Feature**: Offline Catalogue — Reactive Local Storage
- **Source Code**: `core/data/repository/ProductRepositoryImpl.kt:36-44`, `combine`
- **Scenario Type**: Positive / Integration
- **Preconditions**: Device in Airplane mode.
- **Test Steps**:
  1. While offline, tap heart icon on a product card.
  2. Tap `+` (Add to Cart) on the same product.
  3. Inspect card UI, bottom navigation badges, and Wishlist/Cart screens.
- **Expected Result**: Repository `combine(productDao.getAllProducts(), wishlistDao.getAllWishlistItems())` reactively updates domain model `isWishlisted = true`. Heart turns red immediately. Cart badge increments. All operations persist to Room SQLite offline.
- **Priority**: Critical
- **Automation Suitability**: Automated — Repository Integration Test with Room.

#### TC-OFF-005: Developer Diagnostics Offline Simulation Toggle
- **Feature**: Offline Catalogue — OkHttp Bypass Simulation
- **Source Code**: `core/network/interceptor/OfflineSimulationInterceptor.kt:11-26`, `feature/diagnostics/DiagnosticsViewModel.kt:68-72`
- **Scenario Type**: Positive / Simulation
- **Preconditions**: Active Wi-Fi connection. Navigate to Developer Diagnostics.
- **Test Steps**:
  1. Toggle `"Simulate Network Outage"` to ON.
  2. Tap `"Sync Now"`. Observe status.
  3. Return to Home screen.
  4. Return to Diagnostics and toggle `"Simulate Network Outage"` to OFF.
  5. Tap `"Sync Now"`. Observe status.
- **Expected Result**: When ON: OkHttp throws `IOException`; "Sync Now" reports `"Offline / Error • Offline simulation active..."`; Home shows `"Cached"`; catalogue continues running from Room. When OFF: "Sync Now" calls live API and reports `"Success"`; Home shows `"Synced"`.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test (`OfflineSimulationInterceptorTest`) + ViewModel Test.

#### TC-OFF-006: Catalogue Re-seed from Settings Screen
- **Feature**: Offline Catalogue — Cache Re-seeding
- **Source Code**: `feature/settings/SettingsScreen.kt:154-160, 254-270`, `SettingsViewModel.kt:57-71`
- **Scenario Type**: Positive / Maintenance
- **Preconditions**: Settings screen open (`Destinations.SETTINGS`).
- **Test Steps**:
  1. In "Storage & Cache" card, tap `"Reset & Re-seed Catalogue"`.
  2. In dialog, tap `"Cancel"` $\rightarrow$ Verify DB unchanged.
  3. Tap `"Reset & Re-seed Catalogue"` again, tap `"Reset"` $\rightarrow$ Observe feedback.
- **Expected Result**: Cancel dismisses dialog without action. Reset executes `productDao.deleteAll()` followed by `seedDataLoader.forceSeed()`. Snackbar displays `"Catalogue reset and re-seeded"`. Cached count displays 30 products. User cart and wishlist are preserved.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`SettingsViewModelTest`) + Compose Test.

#### TC-OFF-007: Full Demo Data Reset from Developer Diagnostics
- **Feature**: Offline Catalogue — Complete Demo Reset
- **Source Code**: `feature/diagnostics/DeveloperDiagnosticsScreen.kt:237-265`, `DiagnosticsViewModel.kt:88-98`
- **Scenario Type**: Positive / Maintenance
- **Preconditions**: Developer Diagnostics screen open. Cart and Wishlist contain items.
- **Test Steps**:
  1. Tap `"Reset Demo Data"`.
  2. Confirm in `ShopSmartConfirmDialog` by tapping `"Reset All"`.
- **Expected Result**: Resets `products` to 30 seed items. Clears `cart_items` to 0. Clears `wishlist_items` to 0. Live telemetry counters immediately reflect 30 products, 0 cart, 0 wishlist.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`DiagnosticsViewModelTest`).

#### TC-OFF-008: Process Death & Cold Restart Persistence
- **Feature**: Offline Catalogue — SQLite Durability
- **Source Code**: `core/database/ShopSmartDatabase.kt`, `ProductEntity.kt`
- **Scenario Type**: Reliability / Persistence
- **Preconditions**: User has added items to cart and modified wishlist.
- **Test Steps**:
  1. Force-kill the application process via ADB:
     ```bash
     adb shell am force-stop com.rgi.shopsmart
     ```
  2. Re-launch ShopSmart from launcher while offline.
- **Expected Result**: Room SQLite database completely preserves all catalogue entities, cart items, wishlist items, and search history across process death. No data corruption or migration crashes occur.
- **Priority**: Critical
- **Automation Suitability**: Automated — AndroidTest (`androidx.test.core.app.ActivityScenario`).

---

## 11. Traceability Matrix

| Requirement / Component | Code Files & Line Ranges | Test Cases |
| :--- | :--- | :--- |
| **Product Listing & Grids** | `ProductListingScreen.kt:78-111`, `ProductGridCard.kt:46-202`, `HomeScreen.kt:188-257` | TC-PL-001, TC-PL-002, TC-PL-003, TC-PL-004, TC-PL-008 |
| **Quick Cart & Wishlist Actions** | `ProductGridCard.kt:102-113, 184-197`, `ProductListingViewModel.kt:85-107` | TC-PL-005, TC-PL-006, TC-OFF-004 |
| **Empty State Handling** | `EmptyStateView.kt:21-65`, `ProductListingScreen.kt:70-76` | TC-PL-007, TC-SRCH-007 |
| **Categories & Dynamic Counts** | `CategoriesScreen.kt:45-63`, `CategoriesViewModel.kt:34-48`, `CategoryGridCard.kt:28-87` | TC-CAT-001, TC-CAT-002, TC-CAT-003, TC-CAT-004 |
| **Catalogue Sorting** | `ProductListingViewModel.kt:17-22, 75-83` | TC-CAT-005, TC-CAT-006, TC-CAT-007 |
| **Debounced Multi-Field Search** | `SearchScreen.kt:60-72, 150-185`, `SearchViewModel.kt:57-73`, `ProductDao.kt:21-28` | TC-SRCH-001, TC-SRCH-002, TC-SRCH-003, TC-SRCH-004, TC-SRCH-005, TC-SRCH-006 |
| **Recent Searches DataStore** | `UserPreferencesRepository.kt:113-131`, `SearchScreen.kt:92-135` | TC-SRCH-008 |
| **Product Details UI & Bounds** | `ProductDetailsScreen.kt:127-285`, `ProductDetailsViewModel.kt:54-62` | TC-DET-001, TC-DET-003, TC-DET-004, TC-DET-005, TC-DET-006 |
| **Dynamic Price Recalculation** | `ProductDetailsScreen.kt:111`, `ProductModelTest.kt:10-23` | TC-DET-002, TC-DET-007 |
| **Loading & Shimmer States** | `ShimmerGridPlaceholder.kt:33-116`, `ProductListingScreen.kt:70` | TC-LOAD-001, TC-LOAD-002, TC-LOAD-003, TC-LOAD-004, TC-LOAD-005, TC-LOAD-006 |
| **Network Resilience & Partial Failures**| `ProductRepositoryImpl.kt:85-122`, `DummyJsonApiService.kt:16-20` | TC-ERR-001, TC-ERR-002, TC-ERR-003, TC-ERR-004, TC-ERR-005 |
| **Sync Status & Error UI** | `ShopSmartMainTopAppBar.kt:26-66`, `ErrorStateView.kt:21-65` | TC-ERR-006, TC-ERR-007 |
| **Room Offline SSOT & Seeding** | `SeedDataLoader.kt:21-51`, `ProductDao.kt:12-40`, `ProductEntity.kt:6-20` | TC-OFF-001, TC-OFF-002, TC-OFF-003, TC-OFF-008 |
| **Offline Simulation & Data Reset** | `OfflineSimulationInterceptor.kt:11-26`, `DeveloperDiagnosticsScreen.kt:149-265` | TC-OFF-005, TC-OFF-006, TC-OFF-007 |

---

## 12. Defect Classification & Severity Matrix

| Severity Level | Definition | Catalogue Subsystem Example | Target SLA |
| :--- | :--- | :--- | :--- |
| **Severity 1 (Blocker)** | Critical crash, database corruption, or complete loss of catalogue access. | Room table crash on launch; SQLite injection or syntax crash in `searchProducts`; crash in Airplane mode on fresh launch. | Immediate / Blocks Release |
| **Severity 2 (Critical)** | Core business workflow failure without crash; severe calculation error. | Add to Cart fails to persist to Room; dynamic price calculation returns negative/NaN; sorting drops products. | Fix within 24 hours |
| **Severity 3 (Major)** | Feature operates partially or displays inconsistent state; workaround exists. | Category item count badge does not update after sync; search debounce fails and floods queries; image fails to show fallback placeholder. | Fix before Release Candidate |
| **Severity 4 (Minor)** | Minor visual defect, formatting anomaly, or non-blocking cosmetic issue. | Currency missing trailing zero (`$14.5` instead of `$14.50`); minor spacing anomaly in filter chips. | Scheduled in regular sprint |

---

## 13. Technical Uncertainties & Architectural Risks

1. **Uncalled Remote Search API:**
   - *Finding*: `DummyJsonApiService.searchProducts` (`DummyJsonApiService.kt:22-26`) is defined in Retrofit and tested in `ProductApiTest.kt:81-115`, but is **never invoked** anywhere in the repository or presentation layer.
   - *Risk / Uncertainty*: If product catalogue grows beyond the 30 seed items via remote sync, searches will only find items currently in the local Room database. Unsynchronized remote items will not appear in search results.
2. **Intermediate Substring Storage in Recent Searches:**
   - *Finding*: `SearchScreen.kt:67` calls `viewModel.onSearchSubmitted(it)` immediately on each query change.
   - *Risk*: As a user types `"laptop"`, DataStore saves intermediate substrings (`"l"`, `"la"`, `"lap"`, `"lapt"`, `"lapto"`, `"laptop"`). Because the set is capped at 8, intermediate keystrokes quickly push genuine previous searches out of history. A submit listener (IME Done action) would be more appropriate.
3. **Coil Image Caching in True Offline Mode:**
   - *Finding*: Product images are URLs pointing to `cdn.dummyjson.com`.
   - *Risk*: On a fresh install in Airplane mode, Coil has no pre-cached disk cache. Image boxes gracefully display the neutral `surfaceVariant` background without crashing, but product imagery is unavailable until an online connection occurs.
4. **Lack of Category Pagination:**
   - *Finding*: `ProductRepositoryImpl.refreshProducts` hardcodes `limit = 5` per category query (`ProductRepositoryImpl.kt:91`).
   - *Risk*: Only 5 products per category (30 total) are synchronized from DummyJSON. Any additional remote products under those categories cannot be accessed by the user.
5. **Android 16 (API 36 Baklava) Instrumented Testing Risk:**
   - *Finding*: AndroidX Espresso's `InputManagerEventInjectionStrategy` encounters a `NoSuchMethodException` on Android 16 previews.
   - *Strategy*: UI tests must be executed via Robolectric local Compose testing or on API 34/35 emulators to avoid platform reflection incompatibilities.
