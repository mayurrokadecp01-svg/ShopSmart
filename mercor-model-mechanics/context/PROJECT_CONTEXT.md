# ShopSmart Android — Project Context & Catalogue Architecture

## 1. Project Overview & Technology Stack

ShopSmart (`com.rgi.shopsmart`) is a native Android e-commerce application designed around an **offline-first Single-Source-of-Truth (SSOT)** pattern.

### Technology Stack
- **Language**: Kotlin 1.9+ (Coroutines, StateFlow, Flow)
- **UI Framework**: Jetpack Compose with Material Design 3 (M3)
- **Architecture**: MVVM + Clean Architecture with Unidirectional Data Flow (UDF)
- **Local Persistence**: Room SQLite Database (Schema version 1, WAL mode)
- **Remote Networking**: Retrofit 2 + OkHttp 3 (Gson converter, base URL `https://dummyjson.com/`)
- **Dependency Injection**: Hilt (Dagger)
- **Local Key-Value Storage**: Jetpack DataStore Preferences
- **Image Loading**: Coil Compose (`AsyncImage`)

---

## 2. Android Architecture & Catalogue Data Flow

The application enforces strict layer separation: Presentation $\rightarrow$ Domain $\rightarrow$ Data.

```
┌────────────────────────────────────────────────────────┐
│               PRESENTATION LAYER                       │
│  HomeScreen | ProductListingScreen | Details | Search  │
│  StateFlow<UiState> observed via collectAsState()      │
└───────────────────────────▲────────────────────────────┘
                            │ Domain Models (Product)
┌───────────────────────────┴────────────────────────────┐
│                  DOMAIN LAYER                          │
│  ProductRepository (Interface), Product (Model)        │
└───────────────────────────▲────────────────────────────┘
                            │
┌───────────────────────────┴────────────────────────────┐
│                   DATA LAYER                           │
│  ProductRepositoryImpl (SSOT Coordinator)              │
│  ┌───────────────────────┐   ┌───────────────────────┐ │
│  │   Room SQLite (DAO)   │   │  Retrofit (DummyJSON) │ │
│  │   Table: "products"   │◄──┤  Category Sync Loop   │ │
│  └───────────────────────┘   └───────────────────────┘ │
└────────────────────────────────────────────────────────┘
```

### Data Flow Rules
1. **Single Source of Truth (SSOT)**: The UI layer **never** consumes raw network responses directly. All product screens observe Room DAO reactive Kotlin `Flow` streams mapped into domain models (`Product`).
2. **Cross-Table Flow Joining**: `ProductRepositoryImpl` combines `ProductDao.getAllProducts()` with `WishlistDao.getAllWishlistItems()` using Kotlin Coroutines `combine`, dynamically injecting `isWishlisted: Boolean` into domain models without mutating the database product record.
3. **Write Path**: Remote synchronizations and initial asset seeding insert/update products directly into Room SQLite using `upsertAll`. The Room database automatically pushes updated data to all active UI Flow collectors.

---

## 3. Local Room Database Behaviour

- **Database Class**: `ShopSmartDatabase` (`shopsmart_database.db`, version 1).
- **Entity**: `ProductEntity` (`@Entity(tableName = "products")`):
  - `@PrimaryKey val id: Int`
  - `title: String`, `description: String`, `category: String`
  - `price: Double`, `discountPercentage: Double`, `rating: Double`, `stock: Int`
  - `brand: String`, `thumbnail: String`, `images: List<String>` (stored via Gson Room `Converters`)
- **DAO (`ProductDao`) Key Methods**:
  - `getAllProducts(): Flow<List<ProductEntity>>` (ordered by `id ASC`)
  - `getProductById(productId: Int): Flow<ProductEntity?>`
  - `getProductsByCategory(category: String): Flow<List<ProductEntity>>`
  - `searchProducts(query: String): Flow<List<ProductEntity>>` (multi-field `LIKE` query)
  - `getFeaturedProducts(): Flow<List<ProductEntity>>` (`rating >= 4.7 ORDER BY rating DESC LIMIT 6`)
  - `getProductCount(): Int`
  - `upsertAll(products: List<ProductEntity>): List<Long>` (`OnConflictStrategy.REPLACE`)
  - `deleteAll(): Int`
- **Initial Bundled Seeding (`SeedDataLoader`)**:
  - Triggered by `seedIfNeeded()`: Checks `productDao.getProductCount() == 0`.
  - If empty, parses bundled APK asset `app/src/main/assets/seed_products.json` containing 30 curated products across 6 canonical categories (5 items per category).
  - Guarantees 100% offline operational capability immediately upon fresh installation.
- **Cache Re-Seeding**:
  - `clearAndReseed()` executes `productDao.deleteAll()` followed by `seedDataLoader.forceSeed()`, restoring initial 30 seed products without data corruption.

---

## 4. Retrofit API Integration

- **Service**: `DummyJsonApiService` (Base URL: `https://dummyjson.com/`).
- **Catalogue Endpoints**:
  - `GET products/category/{category}?limit=5`: Fetches products for a specific category.
  - `GET products/search?q={query}&limit=10`: Remote search endpoint. (*Note: Defined in Retrofit interface but not invoked by the presentation layer*).
  - `GET products/{id}`: Fetches single product details.
- **Category Sync Mechanics (`ProductRepositoryImpl.refreshProducts`)**:
  - Sequentially queries the 6 canonical categories with `limit = 5`.
  - Enclosed in a per-category `try-catch`: If an individual category fails, the loop continues.
  - Resilient outcome evaluation:
    - If $\ge 1$ category succeeds: Upserts received items into Room and returns `Resource.Success(Unit)`.
    - If all 6 categories fail: Returns `Resource.Error("Failed to refresh products from network")`.

---

## 5. Product Listing & Search Implementation

### Product Listing Screen (`ProductListingScreen` / `ProductListingViewModel`)
- **Route**: `product_listing_route/{categoryName}/{categorySlug}`.
- **Layout**: 2-column grid (`LazyVerticalGrid(columns = GridCells.Fixed(2))`).
- **Card UI (`ProductGridCard`)**: Aspect ratio 1.1f thumbnail (Coil), uppercase brand, single-line title with ellipsis, gold star rating (`#F59E0B`), price `$XX.XX`, strikethrough original price, discount badge, heart wishlist button, and `+` add to cart button.
- **Sorting Options (`ProductSortOption`)**:
  - `DEFAULT` ("All"): Natural database order.
  - `PRICE_LOW_TO_HIGH` ("Price: Low to High"): `rawProducts.sortedBy { it.price }`.
  - `PRICE_HIGH_TO_LOW` ("Price: High to Low"): `rawProducts.sortedByDescending { it.price }`.
  - `RATING` ("Highest Rated"): `rawProducts.sortedByDescending { it.rating }`.
  - *Note: Sorting executes in-memory on cached `rawProducts`; it does not trigger new database queries.*
- **Empty State**: Displays `EmptyStateView` when `state.products.isEmpty() && !state.isLoading`.

### Home Screen Catalogue Sections (`HomeScreen` / `HomeViewModel`)
- **Featured Products**: Local products with `rating >= 4.7`, max 6 items. Fallback: `allProducts.take(4)`.
- **Special Offers**: Local products sorted by `discountPercentage` descending, max 8 items. Fallback: `allProducts.drop(4).take(6)`.
- **Category Rail**: Horizontal `LazyRow` displaying circular category icons linking to category listing.

### Product Search (`SearchScreen` / `SearchViewModel`)
- **Route**: `search_route`.
- **Debounce**: 300 milliseconds (`debounce(300)`).
- **Search Scope**: Strictly local Room SQLite search (`ProductDao.searchProducts`).
  - Matches substring across `title`, `brand`, OR `category`. Case-insensitive.
  - Does **not** perform remote network search.
- **Recent Searches**:
  - Stored in DataStore as `Set<String>` (max 8 entries, deduplicated, most recent first).
  - Tapping an assist chip fills the query and triggers immediate search.
  - "Clear all" button wipes recent searches.
  - *Implementation detail: `onSearchSubmitted` is called on every keystroke in `SearchScreen.kt:67`.*
- **Zero Results**: Displays `EmptyStateView` with `"No Results Found"` when query is non-blank and no matches exist.

---

## 6. Category Handling

The application standardizes on **6 canonical categories**:
1. **Laptops** (`laptops`)
2. **Smartphones** (`smartphones`)
3. **Watches** (`mens-watches`)
4. **Fashion** (`mens-shirts`)
5. **Furniture** (`furniture`)
6. **Beauty** (`beauty`)

### Category Views
- **Categories Screen (`CategoriesScreen` / `CategoriesViewModel`)**:
  - Displays a 2-column grid of `CategoryGridCard`.
  - Product counts dynamically aggregated from Room: `products.groupBy { it.category }`.
  - Tapping card navigates to `Destinations.productListing(name, slug)`.
- **Home Category Rail**: Horizontal circular chips with Coil imagery.

---

## 7. Product Details Functionality

- **Route**: `product_details_route/{productId}`.
- **ViewModel**: `ProductDetailsViewModel` (receives `productId: Int` from `SavedStateHandle`).
- **Data Source**: `productRepository.getProductById(productId)`.
- **Image Showcase**: Aspect ratio 1.2f Coil `AsyncImage` with discount badge overlay.
- **Pricing & Calculation**:
  - Discounted price displayed prominently ($XX.XX).
  - Original price computed via domain model property:
    $$\text{originalPrice} = \begin{cases} \frac{\text{price}}{1.0 - (\text{discountPercentage} / 100.0)}, & \text{if } \text{discountPercentage} > 0 \\ \text{null}, & \text{otherwise} \end{cases}$$
- **Quantity Bounds**: Guarded strictly by `if (quantity in 1..99)`. Cannot decrement below 1; cannot increment above 99.
- **Dynamic Price Display**: Sticky bottom button recalculates total price on quantity change:
  `String.format(Locale.US, "$%.2f", product.price * state.selectedQuantity)`
- **Variant Selector**: Filter chips for `"Standard"`, `"Pro Bundle"`, `"Refurbished"`.
- **Stock Badge**: Green `"In Stock"` (`stock > 0`) vs error-colored `"Out of Stock"` (`stock <= 0`).
- **Cart Execution**: Tapping "Add to Cart" inserts product into Room `cart_items` with chosen quantity and variant.

---

## 8. Loading, Error & Offline Behaviour

### Loading States
- **`ShimmerGridPlaceholder`**: 6 skeleton cards in a 2-column grid with a linear gradient brush sweeping infinitely over 1200ms (`tween(1200, easing = FastOutSlowInEasing)`).
- **Empty State Guard**: `ProductListingScreen` empty state is guarded by `!state.isLoading`, preventing false empty state flashes.
- **Search Debounce Indicator**: `SearchViewModel.isSearching` remains true while debouncing, suppressing "No Results Found" while user types.

### Error Handling & Network Resilience
- **API Error Handling**: Total network outage returns `Resource.Error("Failed to refresh products from network")`. The UI captures the error without crashing and continues serving local Room SQLite data.
- **Top App Bar Sync Badge**: Displays `"Synced"` (green) when online and synced, or `"Cached"` (neutral/amber) when offline or sync fails.
- **`ErrorStateView`**: Reusable component providing error icon, message, and retry button callback.

### Offline & Caching Architecture
- **Offline Readiness**: Fresh install runs immediately from `seed_products.json` without network access.
- **Application-Level Simulation**: `OfflineSimulationInterceptor` throws `IOException("Offline simulation active...")` when enabled via Developer Diagnostics without modifying device hardware radios.
- **Durability**: Room SQLite data persists across application force-stops, process death, and cold reboots.

---

## 9. Relevant Source File References

| Subsystem / Layer | File Path | Key Line Ranges |
| :--- | :--- | :--- |
| **Domain Model** | `app/src/main/java/com/rgi/shopsmart/domain/model/Product.kt` | L3–L23 (Discount formula) |
| **Domain Repository** | `app/src/main/java/com/rgi/shopsmart/domain/repository/ProductRepository.kt` | L7–L16 (Repository interface) |
| **Repository Impl** | `app/src/main/java/com/rgi/shopsmart/core/data/repository/ProductRepositoryImpl.kt` | L27–L34 (Categories), L36–L83 (Flow combine), L85–L122 (Category sync) |
| **Room Database** | `app/src/main/java/com/rgi/shopsmart/core/database/ShopSmartDatabase.kt` | L14–L27 (Database declaration) |
| **Room Entity** | `app/src/main/java/com/rgi/shopsmart/core/database/entity/ProductEntity.kt` | L6–L20 (Table definition) |
| **Room DAO** | `app/src/main/java/com/rgi/shopsmart/core/database/dao/ProductDao.kt` | L11–L41 (SQL queries, LIKE search, upsert) |
| **Seed Loader** | `app/src/main/java/com/rgi/shopsmart/core/data/seed/SeedDataLoader.kt` | L21–L51 (Seed loading from assets) |
| **Seed Asset** | `app/src/main/assets/seed_products.json` | 30 bundled product items |
| **Retrofit Service** | `app/src/main/java/com/rgi/shopsmart/core/network/api/DummyJsonApiService.kt` | L16–L32 (Endpoints) |
| **Offline Interceptor**| `app/src/main/java/com/rgi/shopsmart/core/network/interceptor/OfflineSimulationInterceptor.kt` | L11–L26 (AtomicBoolean simulation) |
| **Preferences Store** | `app/src/main/java/com/rgi/shopsmart/core/datastore/UserPreferencesRepository.kt` | L113–L131 (Recent searches DataStore) |
| **Home Screen** | `app/src/main/java/com/rgi/shopsmart/feature/home/HomeScreen.kt` | L117–L166 (Rail), L188–L257 (Grids) |
| **Home ViewModel** | `app/src/main/java/com/rgi/shopsmart/feature/home/HomeViewModel.kt` | L19–L26 (Canonical categories), L44–L73 (Logic) |
| **Listing Screen** | `app/src/main/java/com/rgi/shopsmart/feature/product/ProductListingScreen.kt` | L55–L68 (Sort chips), L78–L112 (Grid) |
| **Listing ViewModel** | `app/src/main/java/com/rgi/shopsmart/feature/product/ProductListingViewModel.kt` | L17–L22 (Sort enum), L75–L83 (Sorting logic) |
| **Details Screen** | `app/src/main/java/com/rgi/shopsmart/feature/product/ProductDetailsScreen.kt` | L88–L124 (Bottom bar), L134–L285 (Details UI) |
| **Details ViewModel** | `app/src/main/java/com/rgi/shopsmart/feature/product/ProductDetailsViewModel.kt` | L54–L58 (Quantity 1..99), L77–L91 (Add to cart) |
| **Search Screen** | `app/src/main/java/com/rgi/shopsmart/feature/search/SearchScreen.kt` | L63–L72 (Search bar), L90–L185 (States & grid) |
| **Search ViewModel** | `app/src/main/java/com/rgi/shopsmart/feature/search/SearchViewModel.kt` | L57–L73 (Debounce 300ms & Flow) |
| **Categories Screen** | `app/src/main/java/com/rgi/shopsmart/feature/categories/CategoriesScreen.kt` | L45–L63 (2-column category grid) |
| **Categories ViewModel**| `app/src/main/java/com/rgi/shopsmart/feature/categories/CategoriesViewModel.kt` | L34–L48 (groupBy category aggregation) |
| **Diagnostics Screen** | `app/src/main/java/com/rgi/shopsmart/feature/diagnostics/DeveloperDiagnosticsScreen.kt`| L140–L265 (Telemetry, simulation switch, reset) |
| **Diagnostics ViewModel**| `app/src/main/java/com/rgi/shopsmart/feature/diagnostics/DiagnosticsViewModel.kt` | L68–L98 (Sync, simulation, reset logic) |
| **Shimmer Component** | `app/src/main/java/com/rgi/shopsmart/core/designsystem/component/ShimmerGridPlaceholder.kt`| L33–L116 (Linear gradient animation) |
| **Grid Card Component**| `app/src/main/java/com/rgi/shopsmart/core/designsystem/component/ProductGridCard.kt` | L46–L202 (M3 Product card layout) |
| **Navigation Graph** | `app/src/main/java/com/rgi/shopsmart/core/navigation/ShopSmartAppNavHost.kt` | L124–L228 (Nav routes & arguments) |
