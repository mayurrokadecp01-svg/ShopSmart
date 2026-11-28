# ShopSmart Android — Product Catalogue QA Test Plan
**Run 1: Baseline Architecture & Functionality Verification**

| Document Attribute | Specification |
| :--- | :--- |
| **Application Name** | ShopSmart Native Android Application |
| **Package Namespace** | `com.rgi.shopsmart` |
| **Target Architecture** | Jetpack Compose, Material 3, MVVM, Clean Architecture, Room SQLite, Retrofit/OkHttp, Hilt DI, Coroutines/Flow |
| **Target Module** | Product Catalogue (Listing, Categories, Search, Details, Loading, Error Handling, Offline Cache) |
| **Test Plan Author** | Antigravity QA Engineering |
| **Date** | November 28, 2026 |
| **Version** | 1.0.0 (Baseline Run 1) |

---

## 1. Executive Summary & Objective

The objective of this QA Test Plan is to validate the reliability, performance, data integrity, and user experience of the **Product Catalogue** subsystem of the ShopSmart native Android application. 

ShopSmart implements an **offline-first single-source-of-truth (SSOT) architecture**. All UI screens observe reactive Kotlin `Flow` streams originating from a local Room database (`ShopSmartDatabase`, table `products`). Remote synchronization occurs via Retrofit communicating with the DummyJSON REST API (`https://dummyjson.com/`). When network access is unavailable, intermittent, or simulated as offline, the catalogue seamlessly degrades to local Room SQLite storage seeded with a bundled snapshot of 30 curated products across 6 canonical categories.

This test plan defines structured, repeatable test suites covering all functional aspects of the product catalogue across 7 critical domains:
1. **Product Listing** (Featured items, special offers, category product grids, card components, quick cart/wishlist actions).
2. **Product Categories and Filtering** (Canonical category navigation, dynamic category item counts, client-side sorting algorithms).
3. **Product Search** (Debounced queries, multi-field SQLite matching across title/brand/category, recent search history persistence in DataStore, empty states).
4. **Product Details** (Variant selection, dynamic quantity and price recalculation, stock badges, specifications cards, sticky bottom action bar).
5. **Loading States** (Shimmer placeholder grids, debounced search indicators, button loading states, asynchronous image loading).
6. **API Error Handling** (Category sync partial/total failure handling, HTTP 404/500 resilience, timeout handling, retry mechanics).
7. **Offline Catalogue and Cached Data** (Zero-state seed loading from assets, airplane mode resilience, OkHttp offline simulation interceptor, database re-seeding).

---

## 2. Architecture & Component Mapping

The following table maps the architectural components under test to their concrete codebase implementations:

| Domain / Layer | Interface / Component | Implementation Class / File Location | Key Responsibilities |
| :--- | :--- | :--- | :--- |
| **Data: Remote** | `DummyJsonApiService` | `core/network/api/DummyJsonApiService.kt` | Retrofit interface for `GET products/category/{slug}`, `GET products/search`, `GET products/{id}` |
| **Data: Interceptor**| `OfflineSimulationInterceptor` | `core/network/interceptor/OfflineSimulationInterceptor.kt` | OkHttp interceptor enabling application-level offline simulation via `AtomicBoolean` |
| **Data: Database** | `ProductDao` | `core/database/dao/ProductDao.kt` | Room DAO with reactive Flow queries (`getAllProducts`, `searchProducts`, `getProductsByCategory`, `upsertAll`, `deleteAll`) |
| **Data: Entity** | `ProductEntity` | `core/database/entity/ProductEntity.kt` | Room table `products` holding ID, title, description, category, price, discount, rating, stock, brand, thumbnail, images |
| **Data: Seed** | `SeedDataLoader` | `core/data/seed/SeedDataLoader.kt` | Unpacks `app/src/main/assets/seed_products.json` into Room SQLite on first launch or reset |
| **Data: Repository**| `ProductRepository` | `core/data/repository/ProductRepositoryImpl.kt` | Repository orchestrating Room SSOT, combining wishlist state via `combine`, and handling API category sync |
| **Data: Preferences**| `UserPreferencesRepository` | `core/datastore/UserPreferencesRepository.kt` | Jetpack DataStore managing `recent_searches` string set (max 8 items) |
| **Presentation: Home**| `HomeViewModel` / `HomeScreen` | `feature/home/HomeViewModel.kt`, `HomeScreen.kt` | Manages featured products (`rating >= 4.7`), popular discounts, horizontal category rail, and sync status badge |
| **Presentation: List**| `ProductListingViewModel` / Screen | `feature/product/ProductListingViewModel.kt`, `ProductListingScreen.kt` | 2-column grid, sort chips (Default, Price Low-High, Price High-Low, Rating), empty state view |
| **Presentation: Detail**| `ProductDetailsViewModel` / Screen| `feature/product/ProductDetailsViewModel.kt`, `ProductDetailsScreen.kt` | Image showcase, quantity counter (1..99), variant selector, specification table, sticky Add to Cart CTA |
| **Presentation: Search**| `SearchViewModel` / Screen | `feature/search/SearchViewModel.kt`, `SearchScreen.kt` | 300ms debounced search, recent search assist chips, multi-field search results grid |
| **Presentation: Cats**| `CategoriesViewModel` / Screen | `feature/categories/CategoriesViewModel.kt`, `CategoriesScreen.kt` | 6 canonical category cards with live aggregated product count badges |
| **Presentation: Diag**| `DiagnosticsViewModel` / Screen | `feature/diagnostics/DeveloperDiagnosticsScreen.kt` | Telemetry panel, Room table row counters, offline simulation toggle, demo data reset |
| **Design System UI** | Core Components | `core/designsystem/component/` | `ProductGridCard`, `CategoryGridCard`, `ShopSmartSearchBar`, `ShimmerGridPlaceholder`, `OfflineBannerCard`, `ErrorStateView` |

---

## 3. Test Strategy & Test Environment

### 3.1 Test Levels
- **Unit Testing**: Repository data mapping, DTO conversion, Flow combinations, sorting calculations, and mock server API responses (`testDebugUnitTest`).
- **Integration Testing**: Room SQLite queries, DAO transactions, DataStore persistence, and OkHttp offline simulation.
- **UI / Component Testing**: Jetpack Compose state transitions, recomposition validation, navigation arguments, user input handling, and screen rendering.
- **End-to-End (E2E) Functional Testing**: Complete catalogue workflows spanning category browsing, search, item inspection, cart addition, and offline recovery on Android emulators or physical devices.

### 3.2 Test Environment Matrix
| Dimension | Specification |
| :--- | :--- |
| **Target OS Versions** | Android 8.0 (API 26, Min SDK) to Android 15/16 (API 35/36 Baklava preview) |
| **Reference Device / Emulator** | Pixel 9 Pro XL AVD, Pixel 8, Pixel 7a (1080x2400 to 1344x2992, 420-480 dpi) |
| **Network Conditions** | High-speed Wi-Fi (Live DummyJSON API), 3G / Throttled (Latency simulation), Airplane Mode (Zero connectivity), Application-level OkHttp Offline Simulation Toggle |
| **Build Configuration** | Debug build (`./gradlew :app:assembleDebug`) |
| **Database State** | Fresh Install (Auto-seed 30 items), Synchronized State (API refreshed), Cleared/Re-seeded State (Demo Reset) |

---

## 4. Test Suite 1: Product Listing Functionality

### Scope & Architectural Expectations
- Products are rendered in 2-column adaptive grids (`LazyVerticalGrid(columns = GridCells.Fixed(2))`).
- Every product card (`ProductGridCard`) presents: thumbnail image (via Coil), brand (uppercase), title (single line with ellipsis), star rating + score, discounted price ($XX.XX), strikethrough original price (if discount > 0), discount badge, interactive wishlist heart toggle, and "+ Add" quick cart button.
- Featured products on Home screen filter items with `rating >= 4.7` (capped at 6 items).
- Popular products on Home screen sort items by `discountPercentage` descending (capped at 8 items).
- Category product listing displays products matching the navigated `categorySlug`.
- Empty state view (`EmptyStateView`) appears when no products are present and loading is complete.

---

### Test Cases

#### TC-PL-001: Home Screen Featured Products Rendering
- **Priority**: High | **Type**: Functional / UI
- **Preconditions**: Application installed, default seed data present (30 products in Room).
- **Test Steps**:
  1. Launch the ShopSmart application.
  2. Complete or skip onboarding; log in or select "Continue as Guest".
  3. Observe the "Featured Products" section on the Home screen.
- **Expected Results**:
  - Exactly up to 6 products are displayed in the featured section.
  - Every displayed product has a rating $\ge 4.7$ (or fallback to top items if fewer exist).
  - Cards show brand, title, rating star, price, discount badge, and thumbnail image.
  - No visual clipping or overlapping occurs.

#### TC-PL-002: Home Screen Special Offers (Popular Discounts)
- **Priority**: High | **Type**: Functional / UI
- **Preconditions**: Application running on Home screen.
- **Test Steps**:
  1. Scroll down to the "Special Offers" section on the Home screen.
  2. Inspect the displayed products and discount badges.
- **Expected Results**:
  - Up to 8 products are displayed.
  - Products are ordered by `discountPercentage` descending.
  - Each item with a discount displays a percentage discount badge (e.g., `-12%`) and strikethrough original price calculated as $\text{originalPrice} = \frac{\text{price}}{1.0 - (\text{discountPercentage} / 100)}$.

#### TC-PL-003: Product Grid Card UI Elements Verification
- **Priority**: Critical | **Type**: Component / UI
- **Preconditions**: Product listing screen open (e.g., "Laptops" category).
- **Test Steps**:
  1. Inspect an individual `ProductGridCard` on screen.
  2. Verify:
     - Image thumbnail aspect ratio is 1.1f with rounded top corners.
     - Brand text is uppercase.
     - Title text is restricted to 1 line with ellipsis overflow.
     - Rating star is colored gold (`#F59E0B`).
     - Discounted price is formatted as `$XX.XX` in bold primary theme color.
     - Wishlist button is circular with surface alpha background.
     - Add to cart button is a filled 32dp icon button with a plus icon.
- **Expected Results**:
  - All visual elements conform to ShopSmart Material Design 3 specifications without overlap or truncated prices.

#### TC-PL-004: Quick "Add to Cart" Action from Card
- **Priority**: Critical | **Type**: Functional / Integration
- **Preconditions**: Product listing or Home screen open. Bottom navigation cart badge is visible.
- **Test Steps**:
  1. Note the current cart item badge count on the bottom navigation bar (e.g., 0).
  2. Tap the `+` (Add to Cart) button on any `ProductGridCard`.
  3. Observe bottom bar badge and screen feedback.
  4. Navigate to the Cart tab (Tab 4).
- **Expected Results**:
  - A transient Snackbar appears displaying: `"Added '<Product Title>' to cart"`.
  - The cart badge count in the bottom navigation bar increments by 1.
  - The Cart screen displays the added item with quantity 1, matching title, brand, and unit price.
  - Room table `cart_items` contains a new record for this product.

#### TC-PL-005: Quick Wishlist Toggle from Card
- **Priority**: High | **Type**: Functional / Integration
- **Preconditions**: Product listing open; target item is currently un-wishlisted (outlined heart).
- **Test Steps**:
  1. Tap the heart icon on a `ProductGridCard`.
  2. Observe heart icon visual state and screen feedback.
  3. Navigate to Wishlist tab (Tab 3).
  4. Return to the Product listing and tap the heart icon again.
- **Expected Results**:
  - On first tap: Heart icon turns solid red (`MaterialTheme.colorScheme.error`). Snackbar displays `"Added to Wishlist"`. Wishlist tab badge increments. Item appears in Wishlist tab.
  - On second tap: Heart icon reverts to outline (`onSurfaceVariant`). Snackbar displays `"Removed from Wishlist"`. Wishlist tab badge decrements. Item is removed from Wishlist tab.
  - Room table `wishlist_items` is reactively updated via Flow.

#### TC-PL-006: Product Card Click Navigation
- **Priority**: Critical | **Type**: Navigation / Functional
- **Preconditions**: Product listing screen open displaying items.
- **Test Steps**:
  1. Tap the body of any `ProductGridCard` (e.g., product ID 1, "MacBook Pro 14 M3").
- **Expected Results**:
  - The app navigates to `product_details_route/1`.
  - The `ProductDetailsScreen` opens immediately displaying the tapped product's full data.
  - Back navigation from details returns directly to the exact scroll position in the product listing.

#### TC-PL-007: Empty State View on Empty Product List
- **Priority**: Medium | **Type**: UI / Edge Case
- **Preconditions**: Database manipulated or queried with a non-existent category (e.g., via route manipulation or temporary filter).
- **Test Steps**:
  1. Open `ProductListingScreen` with 0 matching products.
  2. Observe screen content when `isLoading == false`.
- **Expected Results**:
  - `EmptyStateView` is rendered centered on screen.
  - Displays Title: `"No Products Found"`.
  - Displays Message: `"We couldn't find any products in this category right now."`.
  - Action button `"Go Back"` is rendered. Tapping it calls `onNavigateBack()` and pops the backstack.

#### TC-PL-008: Lazy Grid Scrolling Performance and Image Loading
- **Priority**: Medium | **Type**: Performance / Non-Functional
- **Preconditions**: Product listing containing 30 items.
- **Test Steps**:
  1. Rapidly fling and scroll up and down through the 2-column grid.
  2. Observe frame rendering, image placeholders, and memory behavior.
- **Expected Results**:
  - Scrolling remains smooth (60/120 fps) without stutter or ANR.
  - Coil displays `surfaceVariant` placeholder while downloading/decoding images and gracefully handles off-screen disposal.
  - Image failure logs an error to `ShopSmartImage` Logcat tag without crashing the app.

---

## 5. Test Suite 2: Product Categories and Filtering

### Scope & Architectural Expectations
- ShopSmart strictly standardizes on **6 canonical categories**:
  1. **Laptops** (`laptops`)
  2. **Smartphones** (`smartphones`)
  3. **Watches** (`mens-watches`)
  4. **Fashion** (`mens-shirts`)
  5. **Furniture** (`furniture`)
  6. **Beauty** (`beauty`)
- `CategoriesScreen` (Tab 2) lists these 6 categories in a 2-column grid. Each card displays category name, thumbnail image, and dynamic item count computed by grouping `productRepository.getAllProducts()` by `product.category`.
- `HomeScreen` provides a horizontal scrolling rail (`LazyRow`) of circular category chips.
- Tapping any category navigates to `ProductListingScreen` passing `categoryName` and `categorySlug`.
- `ProductListingScreen` provides horizontal sort filter chips:
  - `DEFAULT` ("All")
  - `PRICE_LOW_TO_HIGH` ("Price: Low to High")
  - `PRICE_HIGH_TO_LOW` ("Price: High to Low")
  - `RATING` ("Highest Rated")

---

### Test Cases

#### TC-CAT-001: Verification of 6 Canonical Categories on Categories Screen
- **Priority**: High | **Type**: Functional / UI
- **Preconditions**: Application installed with default 30 seed products.
- **Test Steps**:
  1. Open ShopSmart and tap the **Categories** icon (Tab 2) in the bottom navigation bar.
  2. Inspect the 2-column grid of category cards.
- **Expected Results**:
  - Exactly 6 categories appear: Laptops, Smartphones, Watches, Fashion, Furniture, Beauty.
  - Each card displays its designated image, category title, and item count badge.
  - Item count badge shows `5 items` for each category (under default 30-item seed data where 5 products exist per category).

#### TC-CAT-002: Dynamic Category Count Aggregation
- **Priority**: High | **Type**: Integration / Flow
- **Preconditions**: Categories screen open.
- **Test Steps**:
  1. Verify the item count on each category card reflects live Room database data:
     ```kotlin
     counts = products.groupBy { it.category }
     ```
  2. Trigger API sync or database re-seed.
- **Expected Results**:
  - The category counts update automatically via Flow without requiring screen recreation or manual pull-to-refresh.
  - Total sum of category counts equals total products in the Room `products` table.

#### TC-CAT-003: Category Navigation from Categories Screen
- **Priority**: Critical | **Type**: Navigation
- **Preconditions**: On Categories screen (Tab 2).
- **Test Steps**:
  1. Tap the "Smartphones" category card.
  2. Observe route change and Top App Bar title.
- **Expected Results**:
  - App navigates to `product_listing_route/Smartphones/smartphones`.
  - Top app bar title displays `"Smartphones"`.
  - Only products belonging to `category == "smartphones"` are rendered in the grid.
  - Tapping the back arrow returns to the Categories screen.

#### TC-CAT-004: Category Rail Navigation from Home Screen
- **Priority**: High | **Type**: Navigation / UI
- **Preconditions**: On Home screen (Tab 1).
- **Test Steps**:
  1. Locate the horizontal "Categories" section beneath the Spring Tech Drop banner.
  2. Scroll horizontally through the circular category chips.
  3. Tap the "Watches" circle.
- **Expected Results**:
  - Category chips scroll smoothly in a `LazyRow`.
  - Tapping "Watches" navigates to `product_listing_route/Watches/mens-watches`.
  - Top app bar title displays `"Watches"`.
  - Grid displays only mens-watches items (e.g., Rolex Submariner Watch, Omega Seamaster).

#### TC-CAT-005: Product Listing Sorting — Price: Low to High
- **Priority**: High | **Type**: Functional / Logic
- **Preconditions**: On Product Listing screen for "Laptops" category (5 items, prices ranging from $899 to $1999).
- **Test Steps**:
  1. Observe initial order (Default "All" chip selected).
  2. Tap the `"Price: Low to High"` filter chip in the top filter bar.
  3. Inspect the order of products in the grid.
- **Expected Results**:
  - `"Price: Low to High"` chip becomes highlighted/selected.
  - Products re-order in ascending numerical order by price ($899.00 $\rightarrow$ $1499.99 $\rightarrow$ $1749.00 $\rightarrow$ $1899.99 $\rightarrow$ $1999.00).
  - No items are dropped or duplicated.

#### TC-CAT-006: Product Listing Sorting — Price: High to Low
- **Priority**: High | **Type**: Functional / Logic
- **Preconditions**: On Product Listing screen for "Laptops".
- **Test Steps**:
  1. Tap the `"Price: High to Low"` filter chip.
  2. Inspect the product grid order.
- **Expected Results**:
  - Chip becomes active.
  - Products re-order in descending numerical order by price ($1999.00 $\rightarrow$ $1899.99 $\rightarrow$ $1749.00 $\rightarrow$ $1499.99 $\rightarrow$ $899.00).

#### TC-CAT-007: Product Listing Sorting — Highest Rated
- **Priority**: High | **Type**: Functional / Logic
- **Preconditions**: On Product Listing screen for "Smartphones".
- **Test Steps**:
  1. Tap the `"Highest Rated"` filter chip.
  2. Inspect product ratings.
- **Expected Results**:
  - Products re-order in descending order by `rating` (e.g., 4.90 $\rightarrow$ 4.88 $\rightarrow$ 4.82 $\rightarrow$ 4.75 $\rightarrow$ 4.65).
  - Tapping `"All"` restores the initial natural database order.

---

## 6. Test Suite 3: Product Search

### Scope & Architectural Expectations
- Search screen is triggered from Top App Bar search icon on Home screen.
- Auto-focus / manual entry in `ShopSmartSearchBar` with trailing clear button.
- Search query observation uses **300ms debounce** (`debounce(300)`), `distinctUntilChanged`, and `flatMapLatest`.
- Multi-field Room SQLite search query:
  ```sql
  SELECT * FROM products 
  WHERE title LIKE '%' || :query || '%' 
     OR brand LIKE '%' || :query || '%' 
     OR category LIKE '%' || :query || '%'
  ORDER BY id ASC
  ```
- Blank query states:
  - If `recentSearches.isEmpty()`: displays initial prompt `EmptyStateView` ("Search ShopSmart").
  - If `recentSearches.isNotEmpty()`: displays "Recent Searches" chips (`AssistChip`) and a "Clear all" button.
- Query with no results: displays `EmptyStateView` ("No Results Found" for "<query>").
- Query submission persists search term to `UserPreferencesRepository` (DataStore set, max 8 items, unique, prepended).

---

### Test Cases

#### TC-SRCH-001: Search Entry & Initial Blank State
- **Priority**: High | **Type**: Functional / UI
- **Preconditions**: Fresh app launch; no recent searches saved in DataStore.
- **Test Steps**:
  1. From Home screen, tap the Search magnifying glass icon in the top app bar.
  2. Observe the Search screen.
- **Expected Results**:
  - Search screen opens with `TopAppBar` containing `ShopSmartSearchBar`.
  - Placeholder displays: `"Search electronics, shirts, watches..."`.
  - Search bar input field is empty.
  - Main area displays initial empty state: title `"Search ShopSmart"`, description `"Type a product title, category, or brand to find what you are looking for."`, with search icon.

#### TC-SRCH-002: Title Substring Matching & Debounce
- **Priority**: Critical | **Type**: Functional / Performance
- **Preconditions**: Search screen open; seed products loaded.
- **Test Steps**:
  1. Type `"MacBook"` slowly into the search field.
  2. Observe network/database activity and results list.
- **Expected Results**:
  - Results update after a 300ms pause following typing (debounced).
  - Items matching "MacBook" (e.g. "MacBook Pro 14 M3", "Apple MacBook Air 13 M2") appear in the 2-column grid.
  - Clear icon ("X") appears at the end of the search bar.

#### TC-SRCH-003: Brand Substring Matching
- **Priority**: High | **Type**: Functional / Room Query
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"Apple"` in the search bar.
- **Expected Results**:
  - All products where `brand LIKE '%Apple%'` are returned (e.g., iPhone 15 Pro, MacBook Pro, MacBook Air).
  - Products from other brands (Samsung, Dell, Rolex) are filtered out.

#### TC-SRCH-004: Category Substring Matching
- **Priority**: High | **Type**: Functional / Room Query
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"furniture"` or `"watches"` in the search bar.
- **Expected Results**:
  - All products where `category LIKE '%furniture%'` or `category LIKE '%watches%'` are returned.
  - Matches across all 5 items in that category.

#### TC-SRCH-005: Case-Insensitive Matching & Special Characters
- **Priority**: Medium | **Type**: Edge Case / Functional
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter lowercase `"iphone"`. Verify results match "iPhone 15 Pro".
  2. Enter uppercase `"DELL"`. Verify results match "Dell XPS 13 Plus".
  3. Enter mixed case `"sAmSuNg"`. Verify results match "Samsung Galaxy S24 Ultra".
  4. Enter punctuation present in seed titles: `"&"` (matches "Blue & Black Check Shirt").
  5. Enter special characters not in DB: `"!@#$"`.
- **Expected Results**:
  - Steps 1-4 return matching products regardless of casing.
  - Step 5 returns 0 items and displays the "No Results Found" view.

#### TC-SRCH-006: No Results Found Empty State
- **Priority**: High | **Type**: UI / Functional
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter a query guaranteed to have no matches: `"UnicornHoverboard99"`.
  2. Wait 300ms for debounce.
- **Expected Results**:
  - `EmptyStateView` renders with title `"No Results Found"`.
  - Message reads: `"We couldn't find matches for \"UnicornHoverboard99\". Try a different search term."`.
  - No grid cards are displayed.

#### TC-SRCH-007: Recent Searches Management & Persistence
- **Priority**: High | **Type**: Integration / DataStore
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter `"laptops"` and trigger submission.
  2. Clear search bar using "X" icon.
  3. Enter `"Apple"` and trigger submission.
  4. Clear search bar.
  5. Observe the "Recent Searches" area.
  6. Tap the `"laptops"` assist chip.
- **Expected Results**:
  - "Recent Searches" section appears with title and "Clear all" button.
  - Chips for `"Apple"` and `"laptops"` are displayed with history clock icons.
  - Tapping `"laptops"` fills the search bar with `"laptops"` and immediately executes the search for laptops.
  - Order preserves most recent searches first; maximum 8 unique entries stored in DataStore.

#### TC-SRCH-008: Clear All Recent Searches
- **Priority**: Medium | **Type**: Functional / DataStore
- **Preconditions**: Search screen open with recent search chips visible.
- **Test Steps**:
  1. Ensure search bar is blank.
  2. Tap the `"Clear all"` text button next to "Recent Searches".
- **Expected Results**:
  - DataStore `recent_searches` preference is cleared.
  - The "Recent Searches" section disappears immediately.
  - Screen reverts to the initial `"Search ShopSmart"` empty state.

---

## 7. Test Suite 4: Product Details Functionality

### Scope & Architectural Expectations
- Navigation route: `product_details_route/{productId}`.
- Observed via `productRepository.getProductById(productId)`.
- Features verified:
  - Top Bar with product title, back button, and Wishlist toggle button.
  - Large thumbnail image (aspect ratio 1.2f, Coil `AsyncImage`).
  - Discount badge (if discount > 0).
  - Brand header (uppercase, primary color).
  - Product title (headlineSmall, bold).
  - Star rating + score.
  - Stock badge: `"In Stock"` (green) when `stock > 0`, `"Out of Stock"` (red) when `stock <= 0`.
  - Pricing: Discounted price in large font; strikethrough original price if discounted.
  - Variant selector: Chips for `"Standard"`, `"Pro Bundle"`, `"Refurbished"`.
  - Full product description text.
  - Product Specifications Card: Brand, Category, Units Available, Authenticity tag.
  - Sticky bottom action bar:
    - Quantity Counter (`ShopSmartQuantityCounter`): decrement (`-`), count, increment (`+`). Constrained to range `1..99`.
    - "Add to Cart • $<Total>" button: dynamically recalculates price based on quantity ($\text{price} \times \text{selectedQuantity}$).
    - Tapping "Add to Cart" saves product with quantity and variant to Room `cart_items` and shows snackbar.

---

### Test Cases

#### TC-DET-001: Navigation to Details and Data Rendering
- **Priority**: Critical | **Type**: Navigation / Functional
- **Preconditions**: On Home or Listing screen.
- **Test Steps**:
  1. Tap product "Dell XPS 13 Plus" ($1499.99, discount 12.5%, stock 14, brand Dell).
  2. Inspect the Product Details screen.
- **Expected Results**:
  - Top App Bar displays `"Dell XPS 13 Plus"`.
  - Brand displays `"DELL"`.
  - Rating displays `★ 4.6`.
  - Stock badge displays `"In Stock"`.
  - Price displays `$1499.99`; strikethrough original price displays calculated original price ($\approx \$1714.27$).
  - Description matches product entity text.
  - Specifications card displays Brand: Dell, Category: Laptops, Units Available: 14 units, Authenticity: 100% Genuine Certified.

#### TC-DET-002: Variant Selection Behavior
- **Priority**: Medium | **Type**: Component / State
- **Preconditions**: Product details screen open. Default variant is "Standard".
- **Test Steps**:
  1. Inspect variant filter chips: "Standard", "Pro Bundle", "Refurbished".
  2. Tap `"Pro Bundle"`.
  3. Tap `"Refurbished"`.
  4. Tap `"Standard"`.
- **Expected Results**:
  - The tapped variant chip becomes selected; previous selection deselects.
  - State variable `selectedVariant` updates in `ProductDetailsViewModel`.
  - Adding to cart captures the currently selected variant into the cart entity.

#### TC-DET-003: Quantity Counter Bounds (1 to 99)
- **Priority**: High | **Type**: Boundary / Component
- **Preconditions**: Product details screen open with initial quantity = 1.
- **Test Steps**:
  1. Attempt to tap the decrement button (`-`) when quantity is 1.
  2. Tap increment button (`+`) 3 times to reach 4.
  3. Observe dynamic button text.
  4. Programmatically or repeatedly increment toward 99, then attempt to increment past 99.
- **Expected Results**:
  - Quantity cannot decrement below 1 (button remains disabled or ignores decrement).
  - Incrementing increases count cleanly: 1 $\rightarrow$ 2 $\rightarrow$ 3 $\rightarrow$ 4.
  - Quantity cannot exceed 99 (`quantity in 1..99` guard in `onQuantityChanged`).

#### TC-DET-004: Dynamic Total Price Recalculation on Bottom Bar
- **Priority**: High | **Type**: Calculation / UI
- **Preconditions**: Product price is $1999.00 ("MacBook Pro 14 M3").
- **Test Steps**:
  1. At quantity = 1: Observe bottom button text.
  2. Increment quantity to 2: Observe bottom button text.
  3. Increment quantity to 3: Observe bottom button text.
- **Expected Results**:
  - Quantity 1: `"Add to Cart • $1999.00"`
  - Quantity 2: `"Add to Cart • $3998.00"`
  - Quantity 3: `"Add to Cart • $5997.00"`
  - Calculation accurately follows $\text{price} \times \text{quantity}$ formatted with US locale currency formatting `$%.2f`.

#### TC-DET-005: Add to Cart Execution from Details
- **Priority**: Critical | **Type**: Integration / Room DB
- **Preconditions**: Product details open; quantity set to 2; variant set to "Pro Bundle".
- **Test Steps**:
  1. Tap `"Add to Cart • $XXXX.XX"` button.
  2. Observe Snackbar notification.
  3. Navigate to Cart screen (Tab 4 or via top/bottom navigation).
- **Expected Results**:
  - Snackbar appears: `"Added 2 item(s) to Cart"`.
  - Item is inserted/updated in Room `cart_items` table with `quantity = 2` and `variant = "Pro Bundle"`.
  - Cart tab badge count reflects updated item count.

#### TC-DET-006: Wishlist Toggle from Details Top App Bar
- **Priority**: High | **Type**: Functional / Flow
- **Preconditions**: Product details open; product is currently un-wishlisted.
- **Test Steps**:
  1. Observe heart icon in Top App Bar (outlined).
  2. Tap heart icon.
  3. Back-navigate to previous product listing.
  4. Re-open product details.
- **Expected Results**:
  - On tap: Icon changes to solid red heart (`Icons.Filled.Favorite`).
  - Item is saved to Room `wishlist_items`.
  - Returning to product listing shows the card's heart icon is also filled red (reactive Flow synchronization).
  - Re-opening details preserves the filled red heart state.

#### TC-DET-007: Stock Badge Verification (In Stock vs Out of Stock)
- **Priority**: Medium | **Type**: Boundary / State
- **Preconditions**: Product with `stock > 0` vs product with `stock == 0`.
- **Test Steps**:
  1. Open a product with `stock = 18` (e.g., MacBook Pro). Observe badge.
  2. Open or simulate a product with `stock = 0`. Observe badge.
- **Expected Results**:
  - Step 1: Badge displays green "In Stock" indicator.
  - Step 2: Badge displays error-colored "Out of Stock" indicator.

#### TC-DET-008: Sticky Bottom Bar Accessibility during Scroll
- **Priority**: Medium | **Type**: Layout / Usability
- **Preconditions**: Product details open on a small screen or landscape orientation.
- **Test Steps**:
  1. Scroll the product description and specifications up and down.
  2. Verify the sticky bottom action bar position and touch accessibility.
- **Expected Results**:
  - Sticky bottom action bar remains anchored at the bottom with 8dp elevation/shadow.
  - Quantity counter and Add to Cart buttons remain fully interactive regardless of scroll position.
  - Content beneath the bottom bar is accessible via content padding (`paddingValues`).

---

## 8. Test Suite 5: Loading States and Shimmer Transitions

### Scope & Architectural Expectations
- Visual feedback during asynchronous data retrieval.
- `ShimmerGridPlaceholder`: Animated infinite transition (`tween(durationMillis = 1200, easing = FastOutSlowInEasing)`) with linear gradient brush on `surfaceVariant` placeholders.
- Screen loading flags:
  - `ProductListingUiState.isLoading` initialized to true.
  - `SearchUiState.isSearching` active while debouncing / querying.
  - `ProductDetailsUiState.isLoading` true until Room entity arrives.
  - `DiagnosticsUiState.isSyncing` and `isResetting` button progress states.
- Coil `AsyncImage` placeholder rendering.

---

### Test Cases

#### TC-LOAD-001: Shimmer Grid Placeholder Verification
- **Priority**: High | **Type**: UI / Component
- **Preconditions**: `ShimmerGridPlaceholder` rendered during catalogue fetch.
- **Test Steps**:
  1. Inspect the layout of `ShimmerGridPlaceholder`.
  2. Verify grid structure and animation.
- **Expected Results**:
  - Displays a 2-column grid of skeleton cards (default 6 placeholders).
  - Each placeholder card contains an aspect-ratio thumbnail box and 3 simulated text line boxes.
  - Linear gradient smoothly translates across the placeholder elements in an infinite 1.2-second loop.

#### TC-LOAD-002: Product Listing Loading Transition
- **Priority**: High | **Type**: State / Lifecycle
- **Preconditions**: Opening `ProductListingScreen`.
- **Test Steps**:
  1. Navigate to a category listing.
  2. Observe the screen state while data loads from the repository flow.
  3. Observe when `isLoading` becomes false.
- **Expected Results**:
  - Screen does **not** flash "No Products Found" empty state while loading.
  - Empty state is guarded: `if (state.products.isEmpty() && !state.isLoading)`.
  - Once Flow emits items, `isLoading` updates to false and the product grid replaces the loading placeholder cleanly.

#### TC-LOAD-003: Search Debounce Loading Indicator
- **Priority**: Medium | **Type**: UI / State
- **Preconditions**: Search screen open.
- **Test Steps**:
  1. Enter a search query.
  2. Observe `state.isSearching` behavior during the 300ms debounce interval.
- **Expected Results**:
  - `isSearching` is set to true immediately upon text change when query is non-blank.
  - The "No Results Found" view is suppressed while `isSearching == true`.
  - Once search results arrive from Room, `isSearching` transitions to false and results are rendered.

#### TC-LOAD-004: Product Details Initial Loading State
- **Priority**: Medium | **Type**: State / Lifecycle
- **Preconditions**: Navigating to `ProductDetailsScreen`.
- **Test Steps**:
  1. Navigate to product details for an ID.
  2. Verify screen behavior prior to Flow emission.
- **Expected Results**:
  - `ProductDetailsUiState.isLoading` defaults to true.
  - UI safely handles null product state during the loading frame without NullPointerExceptions.
  - As soon as Room emits the product entity, `isLoading` becomes false and full product details populate.

#### TC-LOAD-005: Developer Diagnostics Syncing State
- **Priority**: Low | **Type**: UI / State
- **Preconditions**: On Developer Diagnostics screen (`Destinations.DEVELOPER_DIAGNOSTICS`).
- **Test Steps**:
  1. Tap `"Sync Now (DummyJSON API)"` button.
  2. Observe button label, enabled state, and sync status text.
- **Expected Results**:
  - Button text changes from `"Sync Now (DummyJSON API)"` to `"Syncing..."`.
  - Button is disabled (`enabled = !state.isSyncing`) preventing concurrent duplicate requests.
  - Last sync state row shows `"Syncing with DummyJSON..."`.
  - Upon completion, button re-enables and status updates to `"Success"` or `"Offline / Error"`.

#### TC-LOAD-006: Asynchronous Image Loading Placeholders (Coil)
- **Priority**: Medium | **Type**: UI / Network
- **Preconditions**: Device connected to a throttled/slow network connection.
- **Test Steps**:
  1. Clear Coil disk/memory cache or navigate to newly synchronized products.
  2. Observe product grid cards while images download.
- **Expected Results**:
  - The card image box displays `surfaceVariant` background color while downloading.
  - Once downloaded, image cross-fades into the card.
  - If download fails (e.g. offline), the box remains neutrally styled and error is logged to Logcat without crash.

---

## 9. Test Suite 6: API Error Handling and Network Resilience

### Scope & Architectural Expectations
- Base URL: `https://dummyjson.com/`.
- Repository Category Refresh: `ProductRepositoryImpl.refreshProducts()` queries 6 category endpoints with `limit = 5`.
- Resilience logic in `ProductRepositoryImpl`:
  ```kotlin
  for (category in supportedCategories) {
      try {
          val response = apiService.getProductsByCategory(category = category, limit = 5)
          remoteEntities.addAll(entities)
      } catch (catError: Exception) {
          // If a specific category network call fails, proceed with the others
      }
  }
  if (remoteEntities.isNotEmpty()) {
      productDao.upsertAll(remoteEntities)
      Resource.Success(Unit)
  } else {
      Resource.Error("Failed to refresh products from network")
  }
  ```
- Error states:
  - Partial failure: Some categories fail, others succeed $\rightarrow$ Returns `Resource.Success`, upserts received items.
  - Total failure: All categories fail $\rightarrow$ Returns `Resource.Error("Failed to refresh products from network")`.
  - Network disconnected / Timeout $\rightarrow$ Caught, local Room data remains intact.
  - Top bar sync status badge switches to `"Cached"` when offline or sync fails.
  - `ErrorStateView` component verification.

---

### Test Cases

#### TC-ERR-001: Total Network Outage during Category Refresh
- **Priority**: Critical | **Type**: Integration / Error Handling
- **Preconditions**: Device in Airplane mode or OkHttp offline simulation active.
- **Test Steps**:
  1. Trigger catalogue refresh via `refreshProducts()` (or launch Home screen).
  2. Observe repository return value and UI state.
- **Expected Results**:
  - OkHttp throws `IOException` on API calls.
  - `remoteEntities` remains empty.
  - `refreshProducts()` returns `Resource.Error("Failed to refresh products from network")`.
  - `HomeViewModel` captures error message in `uiState.errorMessage`.
  - Top app bar sync badge displays `"Cached"` (`isSynced = false`).
  - Existing local Room products are **not** wiped or corrupted.

#### TC-ERR-002: Partial Category API Failure Resilience
- **Priority**: High | **Type**: Unit / MockWebServer / Logic
- **Preconditions**: Mock server configured where 2 categories (e.g. "laptops", "furniture") return HTTP 500, while the remaining 4 categories return HTTP 200 with valid products.
- **Test Steps**:
  1. Execute `ProductRepositoryImpl.refreshProducts()`.
  2. Inspect result and DAO upsert invocations.
- **Expected Results**:
  - The repository catches exceptions for failed categories without aborting the loop.
  - Valid products from the 4 successful categories (e.g. 20 items) are upserted to Room.
  - `refreshProducts()` returns `Resource.Success(Unit)` because `remoteEntities.isNotEmpty()`.
  - Verified by unit test `ProductRepositoryImplTest: scenario 3 - partial category API failure`.

#### TC-ERR-003: HTTP 404 Not Found on Single Product API Fetch
- **Priority**: High | **Type**: Unit / Integration
- **Preconditions**: Mock server or API service querying non-existent product ID `9999`.
- **Test Steps**:
  1. Call `apiService.getProductById(9999)`.
  2. Inspect thrown exception.
- **Expected Results**:
  - Retrofit throws `HttpException` with status code 404.
  - Application handles exception without crashing.
  - Verified by unit test `ProductApiTest: getProductById handles 404 not found error`.

#### TC-ERR-004: HTTP 500 / 503 Internal Server Error Handling
- **Priority**: High | **Type**: Integration / Error Handling
- **Preconditions**: API server returning 500 Internal Server Error or 503 Service Unavailable.
- **Test Steps**:
  1. Simulate server error response on `products/search` or `products/category`.
  2. Observe app behavior.
- **Expected Results**:
  - Network layer catches HTTP 5xx error.
  - UI falls back to local Room database cached data.
  - No unhandled runtime crash occurs.

#### TC-ERR-005: Network Request Timeout Resilience
- **Priority**: Medium | **Type**: Network / Boundary
- **Preconditions**: Throttled network proxy configured with 30-second delay exceeding OkHttp timeout.
- **Test Steps**:
  1. Trigger catalogue refresh on Home screen or diagnostics.
  2. Observe timeout behavior.
- **Expected Results**:
  - OkHttp triggers `SocketTimeoutException`.
  - Repository handles exception gracefully and reports `Resource.Error`.
  - UI loading indicator terminates cleanly; app remains responsive.

#### TC-ERR-006: Top App Bar Offline Sync Badge ("Synced" vs "Cached")
- **Priority**: High | **Type**: UI / Component
- **Preconditions**: Home screen open.
- **Test Steps**:
  1. When connected and refreshed: Observe Top App Bar title area.
  2. Enable offline simulation in Developer Diagnostics.
  3. Return to Home screen and observe Top App Bar.
- **Expected Results**:
  - When live and synced: Badge displays `"Synced"` with green cloud check icon.
  - When offline or sync failed: Badge displays `"Cached"` with neutral/amber offline icon.

#### TC-ERR-007: ErrorStateView Component Validation
- **Priority**: Medium | **Type**: UI / Component
- **Preconditions**: Rendering `ErrorStateView` with title, message, and retry callback.
- **Test Steps**:
  1. Inspect `ErrorStateView` layout.
  2. Verify:
     - Error outline icon in theme error color (56dp).
     - Title in titleMedium error style.
     - Body message in bodyMedium text.
     - "Retry" primary button rendered.
  3. Tap "Retry" button.
- **Expected Results**:
  - `onRetry` lambda is invoked exactly once.
  - Screen re-attempts data load.

---

## 10. Test Suite 7: Offline Catalogue, Room Caching and Data Seeding

### Scope & Architectural Expectations
- ShopSmart is an **offline-first application**.
- Room SQLite Database (`ShopSmartDatabase`, file: `shopsmart_database.db`, schema version 1).
- First launch data seeding via `SeedDataLoader`:
  - When `productDao.getProductCount() == 0`, reads `app/src/main/assets/seed_products.json`.
  - Unpacks 30 curated products across the 6 canonical categories (5 products per category) and upserts to Room.
- Application-level offline simulation via `OfflineSimulationInterceptor`:
  - Managed by `AtomicBoolean(isOfflineSimulated)`.
  - Toggled from Developer Diagnostics screen.
  - Throws `IOException` on remote OkHttp calls without disabling device radios.
- Demo State Reset:
  - Settings: "Reset & Re-seed Catalogue" (`productRepository.clearAndReseed()`).
  - Diagnostics: "Reset All Demo Data" (`clearAndReseed()`, `clearCart()`, `clearWishlist()`).
  - Confirms action via `ShopSmartConfirmDialog` before wiping Room.

---

### Test Cases

#### TC-OFF-001: Fresh Install Auto-Seeding (Zero-Network Airplane Mode)
- **Priority**: Critical | **Type**: E2E / Architecture
- **Preconditions**: App data wiped (`adb shell pm clear com.rgi.shopsmart`); device placed in Airplane mode with Wi-Fi disabled.
- **Test Steps**:
  1. Launch ShopSmart for the first time while completely offline.
  2. Complete/skip onboarding and select "Continue as Guest".
  3. Observe Home screen, Categories screen, and Product listings.
- **Expected Results**:
  - App launches immediately without hanging or crashing.
  - `SeedDataLoader.seedIfNeeded()` detects count == 0 and parses `seed_products.json`.
  - Exactly 30 products are populated into Room SQLite.
  - Home screen displays Featured products and Special offers from local seed data.
  - Categories screen displays all 6 categories with 5 items each.
  - Full product browsing and details work 100% offline.

#### TC-OFF-002: Offline Product Browsing and Detail Navigation
- **Priority**: Critical | **Type**: Functional / Offline
- **Preconditions**: Device in Airplane mode; catalogue seeded.
- **Test Steps**:
  1. Open Categories tab (Tab 2).
  2. Select "Fashion" category.
  3. Select "Blue & Black Check Shirt".
  4. View full specifications and description.
- **Expected Results**:
  - Categories list, product grid, and product details render completely from local Room SQLite.
  - Cached/bundled thumbnail images render.
  - No network error popups block user browsing.

#### TC-OFF-003: Offline Search Execution against Room SQLite
- **Priority**: High | **Type**: Functional / Offline
- **Preconditions**: Device in Airplane mode.
- **Test Steps**:
  1. Open Search screen.
  2. Search for `"Rolex"` or `"OLED"`.
- **Expected Results**:
  - Search executes locally against Room SQLite `ProductDao.searchProducts`.
  - Returns matching local products immediately without latency or network failures.

#### TC-OFF-004: Offline Wishlist and Cart Cross-Table Reactivity
- **Priority**: Critical | **Type**: Integration / Flow
- **Preconditions**: Device in Airplane mode.
- **Test Steps**:
  1. Browse offline catalogue items.
  2. Add an item to cart; add another item to wishlist.
  3. Observe product cards, cart badge, and wishlist badge.
- **Expected Results**:
  - `ProductRepositoryImpl` combines `productDao.getAllProducts()` with `wishlistDao.getAllWishlistItems()` via Kotlin Flow.
  - Wishlist heart icon updates reactively to red on the card.
  - Cart item badge increments.
  - All operations persist to Room SQLite tables `cart_items` and `wishlist_items` offline.

#### TC-OFF-005: Developer Diagnostics Offline Simulation Toggle
- **Priority**: High | **Type**: Architecture / Simulation
- **Preconditions**: Device has active internet access. Navigate to Settings $\rightarrow$ Developer Diagnostics.
- **Test Steps**:
  1. In the "Network & Offline Simulation" card, toggle `"Simulate Network Outage"` to ON.
  2. Tap `"Sync Now (DummyJSON API)"`.
  3. Observe last sync status.
  4. Return to Home screen and observe catalogue.
  5. Return to Diagnostics and toggle `"Simulate Network Outage"` to OFF.
  6. Tap `"Sync Now (DummyJSON API)"`.
- **Expected Results**:
  - When switch is ON: `OfflineSimulationInterceptor.isOfflineSimulated` is true. "Sync Now" reports `"Offline / Error • Offline simulation active (application-level network bypass)"`. Home top bar displays `"Cached"`. Catalogue continues operating smoothly from Room.
  - When switch is OFF: `isOfflineSimulated` is false. "Sync Now" calls live DummyJSON API and reports `"Success • Data updated from DummyJSON"`. Home top bar displays `"Synced"`.

#### TC-OFF-006: Catalogue Re-seed from Settings Screen
- **Priority**: High | **Type**: Functional / Data Management
- **Preconditions**: On Settings screen (`Destinations.SETTINGS`).
- **Test Steps**:
  1. Observe "Storage & Cache" card displaying cached catalogue item count (e.g., 30).
  2. Tap `"Reset & Re-seed Catalogue"`.
  3. In `ShopSmartConfirmDialog`, tap `"Cancel"`. Verify database is unchanged.
  4. Tap `"Reset & Re-seed Catalogue"` again, and tap `"Reset"`.
- **Expected Results**:
  - On Cancel: Dialog dismisses; no changes made.
  - On Reset: `ProductRepository.clearAndReseed()` executes `productDao.deleteAll()` followed by `seedDataLoader.forceSeed()`.
  - Snackbar displays: `"Catalogue reset and re-seeded"`.
  - Cached product count in settings updates and confirms 30 products.
  - User cart, orders, and wishlist remain intact.

#### TC-OFF-007: Demo State Reset from Developer Diagnostics
- **Priority**: High | **Type**: Functional / Data Management
- **Preconditions**: On Developer Diagnostics screen. Cart has items, Wishlist has items.
- **Test Steps**:
  1. Scroll to "Demo State Management" card.
  2. Tap `"Reset Demo Data"`.
  3. Confirm in dialog by tapping `"Reset All"`.
- **Expected Results**:
  - Room table row counts for `cart_items` and `wishlist_items` reset to 0 rows.
  - `products` table resets to 30 rows.
  - Snackbar confirms `"All demo data reset successfully"`.
  - Diagnostics telemetry cards immediately reflect updated counts (0 cart, 0 wishlist, 30 products).

#### TC-OFF-008: Process Death and Cold Restart Persistence
- **Priority**: Critical | **Type**: Reliability / Persistence
- **Preconditions**: User has modified wishlist, cart, and searched items.
- **Test Steps**:
  1. Note state of catalogue, cart, and search history.
  2. Force-stop the application via ADB or system app settings:
     ```bash
     adb shell am force-stop com.rgi.shopsmart
     ```
  3. Re-launch ShopSmart from launcher.
- **Expected Results**:
  - Application re-opens directly from Room SQLite database and DataStore preferences.
  - Catalogue data, cart items, wishlist items, and search history are completely preserved.
  - No database migration crash or data corruption occurs.

---

## 11. Traceability Matrix

| Requirement / Component | Code Locations | Covering Test Cases |
| :--- | :--- | :--- |
| **Product Listing & Grids** | `ProductListingScreen.kt`, `ProductGridCard.kt`, `HomeScreen.kt` | TC-PL-001, TC-PL-002, TC-PL-003, TC-PL-006, TC-PL-008 |
| **Quick Cart & Wishlist Actions** | `ProductGridCard.kt`, `ProductListingViewModel.kt` | TC-PL-004, TC-PL-005, TC-OFF-004 |
| **Empty State Handling** | `EmptyStateView.kt`, `ProductListingScreen.kt` | TC-PL-007, TC-SRCH-006 |
| **Categories & Dynamic Counts** | `CategoriesScreen.kt`, `CategoriesViewModel.kt`, `CategoryGridCard.kt` | TC-CAT-001, TC-CAT-002, TC-CAT-003, TC-CAT-004 |
| **Catalogue Sorting** | `ProductListingViewModel.kt`, `ProductSortOption` | TC-CAT-005, TC-CAT-006, TC-CAT-007 |
| **Debounced Multi-Field Search** | `SearchScreen.kt`, `SearchViewModel.kt`, `ProductDao.kt` | TC-SRCH-001, TC-SRCH-002, TC-SRCH-003, TC-SRCH-004, TC-SRCH-005 |
| **Recent Searches DataStore** | `UserPreferencesRepository.kt`, `SearchViewModel.kt` | TC-SRCH-007, TC-SRCH-008 |
| **Product Details UI & Bounds** | `ProductDetailsScreen.kt`, `ProductDetailsViewModel.kt` | TC-DET-001, TC-DET-002, TC-DET-003, TC-DET-007, TC-DET-008 |
| **Dynamic Price Recalculation** | `ProductDetailsScreen.kt`, `ProductModelTest.kt` | TC-DET-004, TC-DET-005 |
| **Loading & Shimmer States** | `ShimmerGridPlaceholder.kt`, `HomeViewModel.kt` | TC-LOAD-001, TC-LOAD-002, TC-LOAD-003, TC-LOAD-004, TC-LOAD-005, TC-LOAD-006 |
| **Network Resilience & Partial Failures**| `ProductRepositoryImpl.kt`, `DummyJsonApiService.kt` | TC-ERR-001, TC-ERR-002, TC-ERR-003, TC-ERR-004, TC-ERR-005 |
| **Sync Status & Error UI** | `ShopSmartMainTopAppBar.kt`, `ErrorStateView.kt` | TC-ERR-006, TC-ERR-007 |
| **Room Offline SSOT & Seeding** | `SeedDataLoader.kt`, `ProductDao.kt`, `ProductEntity.kt` | TC-OFF-001, TC-OFF-002, TC-OFF-003, TC-OFF-008 |
| **Offline Simulation & Data Reset** | `OfflineSimulationInterceptor.kt`, `DeveloperDiagnosticsScreen.kt`, `SettingsScreen.kt`| TC-OFF-005, TC-OFF-006, TC-OFF-007 |

---

## 12. Defect Classification & Triage Guidelines

| Severity Level | Definition | Catalogue Example | Target SLA |
| :--- | :--- | :--- | :--- |
| **Severity 1 (Blocker)** | Complete application crash, database corruption, or total loss of catalogue access. | Room table crash on launch; SQLite unhandled syntax exception on search query; app crashes in Airplane mode. | Immediate fix / Block release |
| **Severity 2 (Critical)** | Core catalogue functionality inoperable without crash; data loss or severe calculation flaw. | Add to Cart fails silently; dynamic total price calculates negative or NaN; sorting drops products. | Fix within 24 hours |
| **Severity 3 (Major)** | Feature operates partially or displays incorrect state; workaround exists. | Category item count badge does not update after sync; search debounce fails and floods queries; image fails to render fallback placeholder. | Fix before release candidate |
| **Severity 4 (Minor)** | Cosmetic defect, formatting flaw, or minor UX inconsistency. | Currency missing trailing zero (`$14.5` instead of `$14.50`); minor spacing anomaly in filter chips. | Scheduled in next sprint |

---

## 13. Assumptions, Risks & Technical Constraints

1. **Category Sizing Assumption**: The application strictly supports 6 canonical categories (`laptops`, `smartphones`, `mens-watches`, `mens-shirts`, `furniture`, `beauty`). The API refresh loop explicitly iterates over these 6 slugs with `limit = 5`. Other DummyJSON categories (e.g. groceries, automotive) are intentionally excluded from the sync scope.
2. **Local Search Scope**: Search is performed strictly as a local SQLite `LIKE` query against Room table `products`. It does not perform full-text fuzzy indexing (SQLite FTS5) or live remote search via `GET /products/search`. Voice search and barcode scanning are explicitly deferred.
3. **Image Caching Mechanism**: Product image URLs refer to remote CDN assets hosted by DummyJSON (`https://cdn.dummyjson.com/...`). Initial offline installation displays bundled placeholder representations unless the Coil image cache has pre-cached downloaded bitmaps.
4. **Offline Simulation Scope**: The Developer Diagnostics offline simulation switch activates an application-level OkHttp interceptor (`OfflineSimulationInterceptor`) that throws `IOException`. It does not interact with or disable the physical Android device Wi-Fi or cellular radio interfaces.
5. **Instrumentation Test Compatibility**: On Android 16 (API 36 Baklava), AndroidX Espresso (`InputManagerEventInjectionStrategy`) can encounter reflection incompatibilities (`NoSuchMethodException: InputManager.getInstance`). Manual testing and unit testing with Robolectric / MockWebServer are the primary automated verification mechanisms for this API level.
6. **Authentication Independence**: The product catalogue is accessible in both authenticated demo mode (DummyJSON login with `emilys`/`emilyspass`) and guest mode ("Continue as Guest"). Catalogue browsing does not require an active access token.
