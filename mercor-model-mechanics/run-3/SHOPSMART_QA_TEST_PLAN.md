# ShopSmart Android — Product Catalogue QA Test Plan
**Run 3: Context-Engineered QA Specification**

| Document Attribute | Specification |
| :--- | :--- |
| **Document Version** | 3.0.0 (Run 3 — Context-Engineered QA Specification) |
| **Author** | Senior Android QA Engineer |
| **Application Under Test** | ShopSmart Native Android E-Commerce Application |
| **Application ID / Package** | `com.rgi.shopsmart` |
| **Target Architecture** | Jetpack Compose, Material Design 3, MVVM, Clean Architecture, Room Database (SQLite), Retrofit 2 + OkHttp 3, Hilt DI, Coroutines & Flow |
| **Primary References** | `mercor-model-mechanics/context/PROJECT_CONTEXT.md`, `mercor-model-mechanics/context/QA_STANDARDS.md` |
| **Target Subsystem** | Product Catalogue (Listing, Promos, Categories, Sorting, Local Search, Details, Loading/Empty, API Errors, Offline/Room SSOT) |
| **Date** | November 28, 2026 |

---

## 1. Executive Summary & Architecture Overview

This Quality Assurance Test Plan establishes the verified testing specification for the **Product Catalogue** subsystem of the ShopSmart native Android application. It has been authored in strict compliance with the project's engineered context documents:
- [PROJECT_CONTEXT.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-model-mechanics/context/PROJECT_CONTEXT.md)
- [QA_STANDARDS.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-model-mechanics/context/QA_STANDARDS.md)

### Architectural Foundation
ShopSmart is an **offline-first application** built on a **Single Source of Truth (SSOT)** pattern:
1. **Local Storage as Primary Source**: The UI layer observes reactive Kotlin Coroutines `Flow` streams from Room SQLite (`ShopSmartDatabase`, table `products`). The presentation layer never consumes raw network responses directly.
2. **Cross-Table Flow Joining**: `ProductRepositoryImpl` combines `ProductDao.getAllProducts()` with `WishlistDao.getAllWishlistItems()` using `combine`, dynamically mapping database entities to domain models (`Product`) with reactive `isWishlisted: Boolean` states.
3. **Resilient Background Sync**: Remote synchronization via Retrofit (`DummyJsonApiService`) sequentially queries the 6 canonical categories with `limit = 5`. It catches individual category errors, upserting successful batches into Room and returning `Resource.Success` if at least one category succeeds.
4. **Zero-Network Cold Start Readiness**: A bundled asset snapshot (`seed_products.json`) containing 30 products across 6 canonical categories is auto-seeded into Room by `SeedDataLoader.seedIfNeeded()` if `productDao.getProductCount() == 0`, ensuring complete catalogue functionality on a fresh install in Airplane mode.
5. **Local vs. Remote Search Scope**: In accordance with verified code implementation, **product search is 100% local SQLite `LIKE` matching**. While `DummyJsonApiService.searchProducts` exists in Retrofit, it is **not invoked** by the presentation layer.

This document contains **58 detailed test cases** structured across **9 functional areas**, providing complete positive, negative, boundary, and edge-case coverage.

---

## 2. Test Suite 1: Product Listing and Product Cards

### Domain Overview
- **Screens**: `ProductListingScreen` (`feature/product/ProductListingScreen.kt`).
- **ViewModels**: `ProductListingViewModel` (`feature/product/ProductListingViewModel.kt`).
- **Components**: `ProductGridCard` (`core/designsystem/component/ProductGridCard.kt`).
- **Architecture**: Displays products for a specific category slug in a 2-column grid (`LazyVerticalGrid(columns = GridCells.Fixed(2))`). Individual cards support quick cart addition and wishlist toggling.

---

#### TC-PL-001: 2-Column Product Grid Layout Rendering
- **Feature**: Product Listing — Grid Layout
- **Source Code**: `feature/product/ProductListingScreen.kt:78-112`
- **Scenario Type**: Positive
- **Preconditions**: Category listing opened for "Laptops" (`categorySlug = "laptops"`); 5 laptop seed products loaded in Room SQLite.
- **Test Steps**:
  1. Navigate to the Laptops product listing screen.
  2. Inspect the grid arrangement, item spacing, and column structure.
- **Expected Result**: Products are rendered in an adaptive 2-column vertical grid (`GridCells.Fixed(2)`). Content padding is 16dp with 12dp horizontal and vertical spacing between cards. Exactly 5 products are rendered with no clipped card boundaries.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Component Test (`ProductListingScreenTest`).

#### TC-PL-002: ProductGridCard Visual Elements & Data Mapping
- **Feature**: Product Listing — Grid Card Component
- **Source Code**: `core/designsystem/component/ProductGridCard.kt:46-202`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen displaying "MacBook Pro 14 M3".
- **Test Steps**:
  1. Inspect the visual composition of the "MacBook Pro 14 M3" card.
  2. Verify: thumbnail image container (aspect ratio 1.1f), brand text in uppercase (`APPLE`), title restricted to single line with ellipsis, gold star rating (`#F59E0B`), discount percentage badge (`-10%`), price formatted as `$1999.00`, strikethrough original price, circular wishlist icon, and filled `+` Add to Cart button (32dp).
- **Expected Result**: All card visual elements conform to ShopSmart Material Design 3 specifications with proper typography, contrasting colors, and zero text overlap.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose Preview Screenshot / Visual Regression Test.

#### TC-PL-003: Product Card Click Navigation
- **Feature**: Product Listing — Navigation
- **Source Code**: `feature/product/ProductListingScreen.kt:95`, `core/navigation/Destinations.kt:21-23`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen.
- **Test Steps**:
  1. Tap the card body of product ID 1 ("MacBook Pro 14 M3").
  2. Observe navigation destination and route arguments.
- **Expected Result**: Navigates to `product_details_route/1`. The `ProductDetailsScreen` opens immediately displaying the tapped product's data.
- **Priority**: Critical
- **Automation Suitability**: Automated — Navigation Compose Test (`ShopSmartAppNavHostTest`).

#### TC-PL-004: Quick "Add to Cart" Execution & Bottom Bar Badge Increment
- **Feature**: Product Listing — Quick Cart Action
- **Source Code**: `feature/product/ProductListingScreen.kt:103-108`, `feature/product/ProductListingViewModel.kt:85-95`
- **Scenario Type**: Positive
- **Preconditions**: Product listing open; bottom navigation bar cart badge count = 0.
- **Test Steps**:
  1. Tap the `+` (Add to Cart) icon button on "Dell XPS 13 Plus".
  2. Observe Snackbar notification.
  3. Inspect bottom navigation bar cart badge.
  4. Navigate to Cart screen (Tab 4).
- **Expected Result**: Snackbar appears: `"Added 'Dell XPS 13 Plus' to cart"`. Bottom bar cart badge increments from 0 to 1. Cart screen contains "Dell XPS 13 Plus" with unit price $1499.99 and quantity 1.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test (`ProductListingScreenTest`).

#### TC-PL-005: Quick Wishlist Toggle & Reactive State Update
- **Feature**: Product Listing — Quick Wishlist Action
- **Source Code**: `feature/product/ProductListingScreen.kt:96-102`, `feature/product/ProductListingViewModel.kt:97-107`
- **Scenario Type**: Positive
- **Preconditions**: Product listing open; target product is un-wishlisted.
- **Test Steps**:
  1. Tap the heart icon on the card $\rightarrow$ Observe visual state and snackbar.
  2. Open Wishlist screen (Tab 3) $\rightarrow$ Confirm presence.
  3. Return to Product Listing and tap heart icon again $\rightarrow$ Observe visual state.
- **Expected Result**: On first tap: Heart turns solid red (`MaterialTheme.colorScheme.error`), Snackbar displays `"Added to Wishlist"`, wishlist badge increments, and item appears in Wishlist screen. On second tap: Heart reverts to outline, Snackbar displays `"Removed from Wishlist"`, and item is removed from Wishlist screen.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`) + Compose UI Test.

#### TC-PL-006: Rapid Grid Fling Scrolling & Coil Image Recycling
- **Feature**: Product Listing — Scroll Performance & Memory
- **Source Code**: `feature/product/ProductListingScreen.kt:78-111`, `core/designsystem/component/ProductGridCard.kt:77-83`
- **Scenario Type**: Performance / Edge Case
- **Preconditions**: Product listing screen populated with 30 items.
- **Test Steps**:
  1. Perform rapid flings up and down through the 2-column grid.
  2. Monitor UI thread frame rendering and Coil image memory allocation.
- **Expected Result**: Scrolling remains fluid at 60/120 fps without ANR or dropped frames. Off-screen bitmaps are recycled; on-screen images display `surfaceVariant` placeholders before rendering downloaded bitmaps.
- **Priority**: Medium
- **Automation Suitability**: Manual — Android Studio Profiler / Macrobenchmark.

---

## 3. Test Suite 2: Featured Products and Special Offers

### Domain Overview
- **Screens**: `HomeScreen` (`feature/home/HomeScreen.kt`).
- **ViewModels**: `HomeViewModel` (`feature/home/HomeViewModel.kt`).
- **Domain**: `Product` (`domain/model/Product.kt`).
- **Architecture**: In-memory filtering and sorting of all local Room products. Featured section filters items where `rating >= 4.7` (max 6). Special offers section sorts items by `discountPercentage` descending (max 8).

---

#### TC-PL-007: Home Featured Products Rating Cutoff (Rating >= 4.7)
- **Feature**: Featured Products — Rating Filter
- **Source Code**: `feature/home/HomeViewModel.kt:47, 52`, `HomeScreen.kt:188-215`
- **Scenario Type**: Positive
- **Preconditions**: Default 30 seed products loaded in Room SQLite.
- **Test Steps**:
  1. Launch ShopSmart and view Home screen.
  2. Inspect items rendered in the "Featured Products" grid section.
- **Expected Result**: Displays up to 6 products. Every displayed product strictly satisfies `rating >= 4.7` (e.g. iPhone 15 Pro Max 4.90, Samsung Galaxy S24 Ultra 4.88, MacBook Pro 14 M3 4.85, Annibale Colombo Bed 4.82, Rolex Submariner Watch 4.75).
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`HomeViewModelTest`) using Turbine.

#### TC-PL-008: Home Featured Products Low-Rating Fallback (< 4.7)
- **Feature**: Featured Products — Fallback Logic
- **Source Code**: `feature/home/HomeViewModel.kt:52`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Database populated with products where all ratings are $< 4.7$.
- **Test Steps**:
  1. Launch app and observe "Featured Products" section.
- **Expected Result**: The fallback condition executes: `if (featured.isNotEmpty()) featured else allProducts.take(4)`. Exactly the first 4 products from the catalogue are rendered, preventing an empty section.
- **Priority**: Medium
- **Automation Suitability**: Automated — ViewModel Unit Test (`HomeViewModelTest`) with Fake Repository.

#### TC-PL-009: Special Offers Sorting by Discount Percentage Descending
- **Feature**: Special Offers — Discount Sorting
- **Source Code**: `feature/home/HomeViewModel.kt:48, 53`, `HomeScreen.kt:216-257`
- **Scenario Type**: Positive
- **Preconditions**: Application running on Home screen.
- **Test Steps**:
  1. Scroll to the "Special Offers" section.
  2. Compare the discount percentages of consecutive items.
- **Expected Result**: Displays up to 8 products sorted by `discountPercentage` descending. Each item with `discountPercentage > 0` renders a discount badge (e.g. `-15%`) and strikethrough original price.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`HomeViewModelTest`).

#### TC-PL-010: Special Offers Zero-Discount Fallback
- **Feature**: Special Offers — Fallback Logic
- **Source Code**: `feature/home/HomeViewModel.kt:53`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Database populated with products where all `discountPercentage == 0.0`.
- **Test Steps**:
  1. Launch app and inspect "Special Offers" section.
- **Expected Result**: Fallback condition executes: `if (popular.isNotEmpty()) popular else allProducts.drop(4).take(6)`. Products are rendered from the catalogue offset without crashing.
- **Priority**: Medium
- **Automation Suitability**: Automated — ViewModel Unit Test (`HomeViewModelTest`).

#### TC-PL-011: Mathematical Discount Calculation Formula & Original Price
- **Feature**: Special Offers — Discount Math Formula
- **Source Code**: `domain/model/Product.kt:17-23`, `ProductModelTest.kt:10-23`
- **Scenario Type**: Mathematical / Positive
- **Preconditions**: Unit test environment executing `Product.originalPrice` getter.
- **Test Steps**:
  1. Evaluate product with `price = 80.0` and `discountPercentage = 20.0`.
  2. Evaluate product with `price = 100.0` and `discountPercentage = 0.0`.
- **Expected Result**:
  - Step 1: `originalPrice` equals $80.0 / (1.0 - 0.20) = 100.0$.
  - Step 2: `originalPrice` returns `null` when discount is 0.0.
- **Priority**: High
- **Automation Suitability**: Automated — JVM Unit Test (`ProductModelTest`).

---

## 4. Test Suite 3: Categories and Category Navigation

### Domain Overview
- **Screens**: `CategoriesScreen` (`feature/categories/CategoriesScreen.kt`), `HomeScreen` (`feature/home/HomeScreen.kt`).
- **ViewModels**: `CategoriesViewModel` (`feature/categories/CategoriesViewModel.kt`).
- **Components**: `CategoryGridCard` (`core/designsystem/component/CategoryGridCard.kt`).
- **Architecture**: 6 canonical categories (`laptops`, `smartphones`, `mens-watches`, `mens-shirts`, `furniture`, `beauty`). Item counts dynamically aggregated via `groupBy { it.category }`.

---

#### TC-CAT-001: 6 Canonical Categories Grid Rendering
- **Feature**: Categories — Canonical Sizing
- **Source Code**: `feature/home/HomeViewModel.kt:19-26`, `feature/categories/CategoriesScreen.kt:45-63`
- **Scenario Type**: Positive
- **Preconditions**: Application running with 30 seed products.
- **Test Steps**:
  1. Tap Categories tab (Tab 2) in bottom navigation bar.
  2. Verify rendered categories.
- **Expected Result**: Exactly 6 category cards appear in a 2-column grid: Laptops, Smartphones, Watches, Fashion, Furniture, Beauty. Each card renders thumbnail, title, and item count.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`CategoriesScreenTest`).

#### TC-CAT-002: Dynamic Category Item Count Aggregation
- **Feature**: Categories — Count Aggregation
- **Source Code**: `feature/categories/CategoriesViewModel.kt:34-48`
- **Scenario Type**: Positive / Integration
- **Preconditions**: Categories screen open.
- **Test Steps**:
  1. Observe initial badge counts (5 items per category for default 30 seed items).
  2. Insert 2 new products under `category = "laptops"` in Room SQLite.
  3. Observe category badge counts without manual refresh.
- **Expected Result**: The item count for Laptops automatically updates to `7 items` via Flow `collect`. Sum of all category counts matches total products in Room `products` table.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`CategoriesViewModelTest`) with Turbine.

#### TC-CAT-003: Categories Screen Card Navigation Passing Route Arguments
- **Feature**: Categories — Navigation
- **Source Code**: `feature/categories/CategoriesScreen.kt:59`, `core/navigation/ShopSmartAppNavHost.kt:142-147`
- **Scenario Type**: Positive
- **Preconditions**: On Categories screen.
- **Test Steps**:
  1. Tap "Smartphones" category card.
  2. Inspect navigated route and Top App Bar title.
- **Expected Result**: Navigates to `product_listing_route/Smartphones/smartphones`. Top App Bar displays `"Smartphones"`. Grid displays only products where `category == "smartphones"`.
- **Priority**: Critical
- **Automation Suitability**: Automated — Navigation Compose Test (`ShopSmartAppNavHostTest`).

#### TC-CAT-004: Home Screen Horizontal Category Rail Navigation
- **Feature**: Categories — Home Rail
- **Source Code**: `feature/home/HomeScreen.kt:117-166`
- **Scenario Type**: Positive
- **Preconditions**: On Home screen.
- **Test Steps**:
  1. Locate horizontal category scroller.
  2. Scroll to "Watches" circular chip and tap it.
- **Expected Result**: Navigates to `product_listing_route/Watches/mens-watches`. Top App Bar displays `"Watches"`. Grid displays only mens-watches products.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`HomeScreenTest`).

#### TC-CAT-005: Category Filtering Isolation
- **Feature**: Categories — Isolation & Leakage Prevention
- **Source Code**: `feature/product/ProductListingViewModel.kt:57-61`, `core/database/dao/ProductDao.kt:18-19`
- **Scenario Type**: Negative / Boundary
- **Preconditions**: Navigating to "Fashion" category (`categorySlug = "mens-shirts"`).
- **Test Steps**:
  1. Inspect all items in the grid.
  2. Confirm product categories in Room database.
- **Expected Result**: No cross-category products leak into the list. Products from laptops, smartphones, watches, furniture, or beauty are completely excluded.
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO Test (`ProductDaoTest`).

---

## 5. Test Suite 4: Product Sorting

### Domain Overview
- **ViewModel**: `ProductListingViewModel` (`feature/product/ProductListingViewModel.kt:17-22, 75-83`).
- **Screen**: `ProductListingScreen` (`feature/product/ProductListingScreen.kt:55-68`).
- **Components**: `ShopSmartFilterChip` (`core/designsystem/component/ShopSmartFilterChip.kt`).
- **Architecture**: In-memory sorting executed on cached `rawProducts` collection via `applySort()`.

---

#### TC-CAT-006: Default Sorting ("All") Natural Database Order
- **Feature**: Product Sorting — Default Order
- **Source Code**: `feature/product/ProductListingViewModel.kt:77`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Laptops".
- **Test Steps**:
  1. Observe initial order with `"All"` filter chip active.
  2. Switch to another sort, then tap `"All"` again.
- **Expected Result**: Products return to their initial natural Room database order (`id ASC`).
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

#### TC-CAT-007: Client-Side Sorting — Price: Low to High
- **Feature**: Product Sorting — Price Ascending
- **Source Code**: `feature/product/ProductListingViewModel.kt:78`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Laptops" (5 items with prices from $899 to $1999).
- **Test Steps**:
  1. Tap `"Price: Low to High"` filter chip.
  2. Inspect product sequence in the grid.
- **Expected Result**: Filter chip becomes active. Products re-order in ascending numerical order: $899.00 $\le$ $1499.99 $\le$ $1749.00 $\le$ $1899.99 $\le$ $1999.00. No items are lost or duplicated.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

#### TC-CAT-008: Client-Side Sorting — Price: High to Low
- **Feature**: Product Sorting — Price Descending
- **Source Code**: `feature/product/ProductListingViewModel.kt:79`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Laptops".
- **Test Steps**:
  1. Tap `"Price: High to Low"` filter chip.
  2. Inspect product sequence.
- **Expected Result**: Filter chip becomes active. Products re-order in descending numerical order: $1999.00 $\ge$ $1899.99 $\ge$ $1749.00 $\ge$ $1499.99 $\ge$ $899.00.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

#### TC-CAT-009: Client-Side Sorting — Highest Rated
- **Feature**: Product Sorting — Rating Descending
- **Source Code**: `feature/product/ProductListingViewModel.kt:80`
- **Scenario Type**: Positive
- **Preconditions**: On Product Listing screen for "Smartphones".
- **Test Steps**:
  1. Tap `"Highest Rated"` filter chip.
  2. Inspect product sequence.
- **Expected Result**: Filter chip becomes active. Products re-order in descending numerical order by `rating`: 4.90 $\ge$ 4.88 $\ge$ 4.82 $\ge$ 4.75 $\ge$ 4.65.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductListingViewModelTest`).

---

## 6. Test Suite 5: Local Product Search and Recent Searches

### Domain Overview
- **Screen**: `SearchScreen` (`feature/search/SearchScreen.kt`).
- **ViewModel**: `SearchViewModel` (`feature/search/SearchViewModel.kt`).
- **DAO**: `ProductDao.searchProducts` (`core/database/dao/ProductDao.kt:21-28`).
- **Preferences**: `UserPreferencesRepository` (`core/datastore/UserPreferencesRepository.kt:113-131`).
- **Architecture**: **100% Local Room SQLite Search**. Multi-field `LIKE` query across `title`, `brand`, and `category`. 300ms debounce. Max 8 recent searches stored in DataStore.

---

#### TC-SRCH-001: Initial Search Blank State Prompt
- **Feature**: Product Search — Initial Prompt View
- **Source Code**: `feature/search/SearchScreen.kt:90-142`
- **Scenario Type**: Positive
- **Preconditions**: Fresh app launch; DataStore has no saved recent searches.
- **Test Steps**:
  1. Tap Search magnifying glass icon in Home screen Top App Bar.
  2. Inspect search screen.
- **Expected Result**: Top App Bar contains `ShopSmartSearchBar` with placeholder `"Search electronics, shirts, watches..."`. Empty query displays initial prompt view: title `"Search ShopSmart"`, description `"Type a product title, category, or brand to find what you are looking for."`, and search icon.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`SearchScreenTest`).

#### TC-SRCH-002: 300ms Coroutine Debounce Timing Verification
- **Feature**: Product Search — Debounce Timing
- **Source Code**: `feature/search/SearchViewModel.kt:60-73`
- **Scenario Type**: Timing / Performance
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter text characters rapidly (e.g. "D", "e", "l", "l") with $< 100$ms between keystrokes.
  2. Observe query execution timing.
- **Expected Result**: Flow debounce postpones database query until 300ms elapse without a new keystroke, preventing database churn.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test (`SearchViewModelTest`) using `TestCoroutineScheduler.advanceTimeBy(300)`.

#### TC-SRCH-003: Multi-Field SQLite LIKE Search — Product Title Substring
- **Feature**: Product Search — Title Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open; 30 seed products loaded.
- **Test Steps**:
  1. Enter `"MacBook"` into search bar.
  2. Wait 300ms for debounce.
- **Expected Result**: Returns all products containing "MacBook" in title (e.g., MacBook Pro 14 M3, Apple MacBook Air 13 M2).
- **Priority**: Critical
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-004: Multi-Field SQLite LIKE Search — Brand Substring
- **Feature**: Product Search — Brand Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"Apple"` into search bar.
- **Expected Result**: Returns all products where `brand LIKE '%Apple%'` (iPhone 15 Pro Max, MacBook Pro, MacBook Air). Non-Apple products are excluded.
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-005: Multi-Field SQLite LIKE Search — Category Substring
- **Feature**: Product Search — Category Matching
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Positive
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"furniture"` or `"watches"` into search bar.
- **Expected Result**: Returns all products where `category LIKE '%furniture%'` or `category LIKE '%watches%'`.
- **Priority**: High
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-006: Case-Insensitivity & SQLite Special Character Safety
- **Feature**: Product Search — SQL Injection & Special Character Safety
- **Source Code**: `core/database/dao/ProductDao.kt:21-28`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter uppercase `"APPLE"`, lowercase `"apple"`, and mixed-case `"aPpLe"`.
  2. Enter SQL wildcard character: `"%"`.
  3. Enter SQL single-quote injection string: `"' OR '1'='1"`.
- **Expected Result**: Step 1 yields identical results regardless of casing (case-insensitive SQLite LIKE). Steps 2 and 3 do not crash, throw SQLiteException, or cause SQL injection; Room parameter binding safely treats characters as string literals.
- **Priority**: Critical
- **Automation Suitability**: Automated — Room DAO In-Memory Test (`ProductDaoTest`).

#### TC-SRCH-007: Zero Results Found Empty State Rendering
- **Feature**: Product Search — Empty State View
- **Source Code**: `feature/search/SearchScreen.kt:143-149`
- **Scenario Type**: Negative
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter a query with no matches: `"QuantumComputerX99"`.
  2. Wait 300ms for debounce.
- **Expected Result**: `EmptyStateView` appears with title `"No Results Found"` and message `"We couldn't find matches for \"QuantumComputerX99\". Try a different search term."`. Grid is empty.
- **Priority**: High
- **Automation Suitability**: Automated — Compose UI Test (`SearchScreenTest`).

#### TC-SRCH-008: Recent Searches DataStore Management & Clear All
- **Feature**: Product Search — Recent Searches Management
- **Source Code**: `core/datastore/UserPreferencesRepository.kt:113-131`, `feature/search/SearchScreen.kt:92-135`
- **Scenario Type**: Positive / Boundary
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter 9 distinct search queries sequentially.
  2. Clear search bar using "X" icon.
  3. Inspect "Recent Searches" section.
  4. Tap one of the assist chips $\rightarrow$ Verify query populates and executes.
  5. Tap `"Clear all"` button.
- **Expected Result**: Exactly 8 recent searches are retained (oldest 9th term dropped via `.take(8)`). Tapping an assist chip fills search bar and triggers search. Tapping "Clear all" wipes DataStore preference and restores initial "Search ShopSmart" state.
- **Priority**: High
- **Automation Suitability**: Automated — Unit / Integration Test (`UserPreferencesRepositoryTest`).

---

## 7. Test Suite 6: Product Details and Quantity Boundaries

### Domain Overview
- **Screen**: `ProductDetailsScreen` (`feature/product/ProductDetailsScreen.kt`).
- **ViewModel**: `ProductDetailsViewModel` (`feature/product/ProductDetailsViewModel.kt`).
- **Repository**: `ProductRepository.getProductById(productId)` (`core/data/repository/ProductRepositoryImpl.kt:46-53`).
- **Components**: `ShopSmartQuantityCounter`, `StockBadge`, `ShopSmartPrimaryButton`.
- **Architecture**: Displays complete entity data, dynamic price calculation ($\text{price} \times \text{qty}$), variant selection, and strictly guards quantity bounds (`1..99`).

---

#### TC-DET-001: Product Details Screen Navigation & Attribute Rendering from Room
- **Feature**: Product Details — View Rendering
- **Source Code**: `feature/product/ProductDetailsScreen.kt:127-285`, `ProductDetailsViewModel.kt:41-52`
- **Scenario Type**: Positive
- **Preconditions**: On Home or Listing screen.
- **Test Steps**:
  1. Tap product "MacBook Pro 14 M3" (ID 1, Price $1999.00, Discount 10.0%, Stock 18, Brand Apple).
  2. Inspect details screen.
- **Expected Result**: Top App Bar shows `"MacBook Pro 14 M3"`. Image renders with `-10%` discount badge. Brand displays `"APPLE"`. Stock shows `"In Stock"`. Price shows `$1999.00`; strikethrough price shows original price ($\approx \$2221.11$). Specifications card displays 18 units, Apple, Laptops, 100% Genuine Certified.
- **Priority**: Critical
- **Automation Suitability**: Automated — Compose UI Instrumented Test (`ProductDetailsScreenTest`).

#### TC-DET-002: Dynamic Total Price Recalculation on Quantity Change
- **Feature**: Product Details — Dynamic Pricing
- **Source Code**: `feature/product/ProductDetailsScreen.kt:111`, `ProductDetailsViewModel.kt:54-58`
- **Scenario Type**: Mathematical / Positive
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

#### TC-DET-003: Quantity Counter Lower Bound Enforcement (Minimum = 1)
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

#### TC-DET-004: Quantity Counter Upper Bound Enforcement (Maximum = 99)
- **Feature**: Product Details — Quantity Bounds
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:55-58`
- **Scenario Type**: Boundary / Negative
- **Preconditions**: Product details open. Quantity set to 99 via ViewModel or repeated taps.
- **Test Steps**:
  1. Attempt to tap increment button (`+`) when quantity is 99.
- **Expected Result**: Guard `if (quantity in 1..99)` rejects value 100. Quantity remains locked at 99.
- **Priority**: High
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`).

#### TC-DET-005: Product Variant Selection Chips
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
- **Scenario Type**: Boundary / Positive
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

#### TC-DET-008: Details Top App Bar Wishlist Toggle & Reactive State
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

## 8. Test Suite 7: Loading and Empty States

### Domain Overview
- **Components**: `ShimmerGridPlaceholder` (`core/designsystem/component/ShimmerGridPlaceholder.kt`), `EmptyStateView` (`core/designsystem/component/EmptyStateView.kt`), Coil `AsyncImage`.
- **ViewModels**: `ProductListingViewModel.isLoading`, `SearchViewModel.isSearching`, `ProductDetailsViewModel.isLoading`, `DiagnosticsViewModel.isSyncing`.
- **Architecture**: Enforces visual loading feedback and guards against premature empty state flashes.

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

#### TC-LOAD-002: Product Listing Loading State Suppression of False Empty State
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

#### TC-LOAD-003: Product Listing Category Empty State View
- **Feature**: Loading States — Category Empty State
- **Source Code**: `feature/product/ProductListingScreen.kt:70-76`, `EmptyStateView.kt:21-65`
- **Scenario Type**: Negative / UI
- **Preconditions**: Category listing opened for an empty category (`state.products.isEmpty() && !state.isLoading`).
- **Test Steps**:
  1. Inspect screen layout when loading completes with 0 items.
  2. Tap `"Go Back"` button.
- **Expected Result**: `EmptyStateView` renders centered: title `"No Products Found"`, description `"We couldn't find any products in this category right now."`, action `"Go Back"`. Tapping action pops backstack.
- **Priority**: Medium
- **Automation Suitability**: Automated — Compose UI Component Test (`ProductListingScreenTest`).

#### TC-LOAD-004: Search Debounce In-Progress Indicator
- **Feature**: Loading States — Search In-Progress State
- **Source Code**: `feature/search/SearchViewModel.kt:77`, `SearchScreen.kt:143`
- **Scenario Type**: State / Timing
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter query text.
  2. Inspect `state.isSearching` during the 300ms debounce interval.
- **Expected Result**: `isSearching` transitions to true immediately on non-blank input. "No Results Found" is suppressed while `isSearching == true`.
- **Priority**: Medium
- **Automation Suitability**: Automated — Unit Test (`SearchViewModelTest`).

#### TC-LOAD-005: Product Details Screen Initial Load State
- **Feature**: Loading States — Details Initial Load
- **Source Code**: `feature/product/ProductDetailsViewModel.kt:21, 48`, `ProductDetailsScreen.kt:127`
- **Scenario Type**: State / Lifecycle
- **Preconditions**: Opening product details.
- **Test Steps**:
  1. Inspect UI state before `productRepository.getProductById` emits entity.
- **Expected Result**: `isLoading` defaults to true. UI gracefully skips null product body without NullPointerExceptions until emission occurs.
- **Priority**: Medium
- **Automation Suitability**: Automated — ViewModel Unit Test (`ProductDetailsViewModelTest`).

#### TC-LOAD-006: Coil Asynchronous Image Loading Placeholder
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

#### TC-LOAD-007: Developer Diagnostics Syncing & Resetting Button Progress States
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

## 9. Test Suite 8: API Errors and Partial Category Sync Failures

### Domain Overview
- **API**: `DummyJsonApiService` (`core/network/api/DummyJsonApiService.kt`).
- **Repository**: `ProductRepositoryImpl.refreshProducts` (`core/data/repository/ProductRepositoryImpl.kt:85-122`).
- **Interceptor**: `OfflineSimulationInterceptor` (`core/network/interceptor/OfflineSimulationInterceptor.kt`).
- **Components**: `ErrorStateView` (`core/designsystem/component/ErrorStateView.kt`), `ShopSmartMainTopAppBar` (`core/designsystem/component/ShopSmartMainTopAppBar.kt`).
- **Architecture**: Enforces resilience in multi-category sync loop. Partial category success upserts received items and returns `Resource.Success`. Total failure falls back to Room SQLite without data loss.

---

#### TC-ERR-001: Total Network Outage during Category Sync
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

#### TC-ERR-003: HTTP 404 Not Found on Single Product API Lookup
- **Feature**: API Error Handling — 404 Not Found
- **Source Code**: `core/network/api/DummyJsonApiService.kt:28-31`, `ProductApiTest.kt:152-163`
- **Scenario Type**: Negative
- **Preconditions**: Mock server enqueued with HTTP 404 for product ID 9999.
- **Test Steps**:
  1. Call `apiService.getProductById(9999)`.
- **Expected Result**: Throws `retrofit2.HttpException` with code 404. Application catches exception without unhandled runtime crash.
- **Priority**: High
- **Automation Suitability**: Automated — MockWebServer Unit Test (`ProductApiTest`).

#### TC-ERR-004: HTTP 500 / 503 Internal Server Error Handling during Sync
- **Feature**: API Error Handling — Server Outage
- **Source Code**: `core/data/repository/ProductRepositoryImpl.kt:119-121`
- **Scenario Type**: Negative
- **Preconditions**: Server returning HTTP 500 or 503 on category endpoints.
- **Test Steps**:
  1. Trigger sync when backend returns 5xx.
- **Expected Result**: Exception is caught; repository returns `Resource.Error`. UI falls back to local Room database cached data without crashing.
- **Priority**: High
- **Automation Suitability**: Automated — Unit Test with MockWebServer.

#### TC-ERR-005: OkHttp Socket Timeout Handling & UI State Recovery
- **Feature**: API Error Handling — Timeout
- **Source Code**: `di/NetworkModule.kt`, `core/data/repository/ProductRepositoryImpl.kt:119-121`
- **Scenario Type**: Boundary / Network
- **Preconditions**: Proxy configured to delay responses beyond OkHttp read timeout (30s).
- **Test Steps**:
  1. Trigger catalogue refresh on slow connection.
- **Expected Result**: `SocketTimeoutException` is caught gracefully; repository emits `Resource.Error`; UI progress indicator terminates cleanly.
- **Priority**: Medium
- **Automation Suitability**: Automated — Unit Test with MockWebServer (`MockResponse().setSocketPolicy(NO_RESPONSE)`).

#### TC-ERR-006: Top App Bar Sync Badge State Transition ("Synced" vs "Cached")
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

#### TC-ERR-007: ErrorStateView Component Layout & Retry Action Callback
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

## 10. Test Suite 9: Offline Browsing and Room Database Persistence

### Domain Overview
- **SSOT**: Room Database `ShopSmartDatabase` (`core/database/ShopSmartDatabase.kt`, table `products`).
- **Seed Loader**: `SeedDataLoader` (`core/data/seed/SeedDataLoader.kt`).
- **Offline Interceptor**: `OfflineSimulationInterceptor` (`core/network/interceptor/OfflineSimulationInterceptor.kt`).
- **Telemetry & Reset**: `DeveloperDiagnosticsScreen`, `SettingsScreen`.
- **Architecture**: Local-first architecture guarantees full catalogue availability without internet. Process death durability preserves data across restarts.

---

#### TC-OFF-001: Fresh Installation Auto-Seeding in Zero-Network Airplane Mode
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

#### TC-OFF-002: Complete Offline Catalogue Browsing in Airplane Mode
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

#### TC-OFF-003: Offline Search Execution against Local Room SQLite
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

#### TC-OFF-005: Developer Diagnostics Application-Level OkHttp Offline Simulation Toggle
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

#### TC-OFF-006: Settings Screen Catalogue Re-seed & Cache Reset Confirmation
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

#### TC-OFF-007: Developer Diagnostics Full Demo Data Reset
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

#### TC-OFF-008: Process Death and Cold Restart SQLite Durability
- **Feature**: Offline Catalogue — SQLite Durability
- **Source Code**: `core/database/ShopSmartDatabase.kt`, `ProductEntity.kt`
- **Scenario Type**: Durability / Lifecycle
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

| Functional Area | Primary Code Files & Line Ranges | Test Cases |
| :--- | :--- | :--- |
| **1. Product Listing & Cards** | `ProductListingScreen.kt:78-112`, `ProductGridCard.kt:46-202` | TC-PL-001, TC-PL-002, TC-PL-003, TC-PL-004, TC-PL-005, TC-PL-006 |
| **2. Featured & Offers** | `HomeViewModel.kt:47-53`, `HomeScreen.kt:188-257`, `Product.kt:17-23` | TC-PL-007, TC-PL-008, TC-PL-009, TC-PL-010, TC-PL-011 |
| **3. Categories & Navigation** | `CategoriesScreen.kt:45-63`, `CategoriesViewModel.kt:34-48`, `HomeScreen.kt:117-166` | TC-CAT-001, TC-CAT-002, TC-CAT-003, TC-CAT-004, TC-CAT-005 |
| **4. Product Sorting** | `ProductListingViewModel.kt:17-22, 75-83`, `ProductListingScreen.kt:55-68` | TC-CAT-006, TC-CAT-007, TC-CAT-008, TC-CAT-009 |
| **5. Local Search & Recents** | `SearchScreen.kt:60-72, 90-185`, `SearchViewModel.kt:57-73`, `ProductDao.kt:21-28`, `UserPreferencesRepository.kt:113-131` | TC-SRCH-001, TC-SRCH-002, TC-SRCH-003, TC-SRCH-004, TC-SRCH-005, TC-SRCH-006, TC-SRCH-007, TC-SRCH-008 |
| **6. Details & Quantity Bounds** | `ProductDetailsScreen.kt:88-124, 127-285`, `ProductDetailsViewModel.kt:54-91` | TC-DET-001, TC-DET-002, TC-DET-003, TC-DET-004, TC-DET-005, TC-DET-006, TC-DET-007, TC-DET-008 |
| **7. Loading & Empty States** | `ShimmerGridPlaceholder.kt:33-116`, `EmptyStateView.kt:21-65`, `ProductListingScreen.kt:70` | TC-LOAD-001, TC-LOAD-002, TC-LOAD-003, TC-LOAD-004, TC-LOAD-005, TC-LOAD-006, TC-LOAD-007 |
| **8. API Errors & Partial Sync**| `ProductRepositoryImpl.kt:85-122`, `DummyJsonApiService.kt:16-32`, `ShopSmartMainTopAppBar.kt:43`, `ErrorStateView.kt:21-65` | TC-ERR-001, TC-ERR-002, TC-ERR-003, TC-ERR-004, TC-ERR-005, TC-ERR-006, TC-ERR-007 |
| **9. Offline & Room SSOT** | `SeedDataLoader.kt:21-51`, `ProductDao.kt:11-41`, `ProductEntity.kt:6-20`, `OfflineSimulationInterceptor.kt:11-26`, `DeveloperDiagnosticsScreen.kt:140-265`, `SettingsScreen.kt:140-270` | TC-OFF-001, TC-OFF-002, TC-OFF-003, TC-OFF-004, TC-OFF-005, TC-OFF-006, TC-OFF-007, TC-OFF-008 |

---

## 12. Technical Uncertainties & Discrepancy Analysis

1. **Unused Remote Search Endpoint:**  
   `DummyJsonApiService.searchProducts` is defined in Retrofit and tested via MockWebServer, but is **never invoked** in the presentation layer. As verified in `SearchViewModel.kt:67`, search is strictly local to Room SQLite.
2. **Intermediate Substring Saturation in DataStore:**  
   In `SearchScreen.kt:67`, `viewModel.onSearchSubmitted(it)` is called inside `onQueryChange`. Typing `"laptops"` persists `"l"`, `"la"`, `"lap"`, `"lapt"`, `"lapto"`, `"laptops"` into DataStore, displacing older genuine search terms.
3. **Coil Image Caching in True Zero-Network Environment:**  
   Product image URLs point to `cdn.dummyjson.com`. On a fresh install in Airplane mode, image boxes display `surfaceVariant` background placeholders without crashing, but bitmaps cannot be viewed until an initial online connection occurs.
4. **Hardcoded Category Pagination Limit:**  
   `ProductRepositoryImpl.refreshProducts` hardcodes `limit = 5` per category query. Only 5 products per category (30 total) can be synchronized from DummyJSON.
5. **Android 16 (API 36 Baklava) Instrumented Testing Risk:**  
   AndroidX Espresso's `InputManagerEventInjectionStrategy` encounters a `NoSuchMethodException` on Android 16 previews. UI tests should be executed via Robolectric local Compose testing or on API 34/35 emulators.
