# ShopSmart Android – Comprehensive Architectural Analysis (Refined)

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android E-Commerce Application)  
**Package Namespace:** `com.rgi.shopsmart`

---

## 1. Executive Summary & Approved Architectural Vision

ShopSmart is a native Android e-commerce application developed to showcase modern Android development best practices: **Kotlin 2.2**, **Jetpack Compose**, **Material Design 3 (M3)**, **MVVM with Clean Architecture**, **Dagger Hilt**, **Retrofit** with the **DummyJSON API**, **Room Database** (Offline-First), **Kotlin Coroutines and Flow**, and **Coil** for image loading.

This document represents the refined architectural analysis incorporating all owner-approved decisions and corrections from Run 2:
- **Remote Data Integration:** Utilizes the public **DummyJSON API** (`https://dummyjson.com/`) via category-specific endpoints (`/products/category/{slug}?limit=5`).
- **Offline-First Persistence:** Uses **Room Database** as the local single source of truth for all catalogue, cart, wishlist, and order data, supporting complete offline product browsing.
- **Bundled Offline Seed Snapshot:** Includes a pre-packaged JSON file (`app/src/main/assets/seed_products.json`) containing **24–30 representative seed products across 6 canonical categories** to guarantee 100% offline functionality on fresh installations.
- **Pragmatic Sync & Error Handling:** Eliminates complex distributed conflict resolution in favor of straightforward local persistence with remote refresh and resilient network error fallback.
- **Demonstration Security & Scope Discipline:** Authentication uses **Jetpack DataStore** for session preferences with **no plaintext password storage**; checkout is simulated locally; barcode scanning and voice search are deferred; the SQL terminal is excluded in favor of safe, read-only diagnostics telemetry.

---

## 2. Workspace & Gradle Configuration Inspection

### 2.1 Existing Project Structure
The root workspace `/Users/mayurrokade/AndroidStudioProjects/ShopSmart` contains an initial single-module Android Studio project:

```
ShopSmart/
├── app/
│   ├── build.gradle.kts
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/rgi/shopsmart/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── ui/theme/
│   │   │   │       ├── Color.kt
│   │   │   │       ├── Theme.kt
│   │   │   │       └── Type.kt
│   │   │   └── res/
│   │   ├── test/
│   │   └── androidTest/
├── gradle/
│   ├── wrapper/
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── design/
│   └── stitch/android-v2/
├── docs/
│   ├── requirements/
│   │   └── SHOPSMART_FUNCTIONAL_SCOPE.md
│   └── architecture/
│       ├── ANDROID_PROJECT_ANALYSIS.md
│       ├── ANDROID_UI_COMPONENT_MAPPING.md
│       ├── ANDROID_NAVIGATION_PLAN.md
│       ├── ARCHITECTURE_DECISIONS.md
│       └── RUN2_REVIEW_AND_CORRECTIONS.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradlew
```

### 2.2 Tooling & Platform Versions
Inspected from `gradle/wrapper/gradle-wrapper.properties`, `gradle/libs.versions.toml`, `build.gradle.kts`, and `app/build.gradle.kts`:

| Parameter | Current Workspace Configuration | Architectural Evaluation |
|---|---|---|
| **Gradle Wrapper** | `9.6.0` (`gradle-9.6.0-bin.zip`) | Modern Gradle release with enhanced configuration cache support. |
| **Android Gradle Plugin (AGP)** | `9.4.1` | Modern declarative AGP release. |
| **Kotlin Version** | `2.2.10` | Kotlin 2.x architecture with native Compose compiler plugin. |
| **Compose Compiler Plugin** | `org.jetbrains.kotlin.plugin.compose` (`2.2.10`) | Native first-party Compose compiler aligned with Kotlin 2.x. |
| **Compose BOM** | `2026.02.01` | Latest stable Bill of Materials for Jetpack Compose libraries. |
| **Compile SDK / Target SDK** | `37` (`release(37)`) | Current Android SDK target matching modern platform behaviors. |
| **Min SDK** | `24` (Android 7.0 Nougat) | Covers >95% of active Android devices while supporting Java 8+ language features. |
| **Java Compatibility** | `JavaVersion.VERSION_11` | Standard Java 11 bytecode target. |
| **Compose Enabled** | `buildFeatures.compose = true` | Configured and active. |

---

### 2.3 Dependency Requirements & Tooling Compatibility Matrix

To support the approved technology stack without introducing dependency conflicts, the following dependencies will be required when implementation begins. All versions have been verified for compatibility with **Gradle 9.6.0**, **Kotlin 2.2.10**, and **AGP 9.4.1**:

```toml
# Targeted libs.versions.toml additions (for implementation phase)
[versions]
# Core Tooling & Plugins
ksp = "2.2.10-1.0.29"               # Compatible with Kotlin 2.2.10
hilt = "2.55"                       # Compatible with KSP & Kotlin 2.x
hiltNavigationCompose = "1.2.0"

# Jetpack & AndroidX
navigationCompose = "2.8.5"
room = "2.6.1"
dataStore = "1.1.2"
materialIconsExtended = "1.7.6"

# Networking & Image Loading
retrofit = "2.11.0"
okhttp = "4.12.0"
coil = "2.7.0"
kotlinxCoroutines = "1.10.1"
kotlinxSerialization = "1.8.0"

[libraries]
# Dependency Injection (Hilt)
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

# Navigation
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# Persistence (Room)
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# Networking (Retrofit & OkHttp)
retrofit-core = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

# Image Loading
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

# DataStore & UI Helpers
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "dataStore" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended", version.ref = "materialIconsExtended" }

[plugins]
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt-android = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

*Note: Per strict constraints, no dependencies have been added to the build files yet; this table establishes the verified plan for approval.*

---

## 3. Explicit DummyJSON Category Mapping & Sizing

The application standardizes on **6 canonical categories** mapped directly to verified DummyJSON slugs:

| # | ShopSmart Category Display Name | Verified DummyJSON Category Slug | Verification Endpoint | Target Curated Items |
|---|---|---|---|---|
| 1 | **Electronics & Laptops** | `laptops` | `https://dummyjson.com/products/category/laptops` | 4–5 items |
| 2 | **Smartphones** | `smartphones` | `https://dummyjson.com/products/category/smartphones` | 4–5 items |
| 3 | **Wearables & Watches** | `mens-watches` | `https://dummyjson.com/products/category/mens-watches` | 4–5 items |
| 4 | **Fashion & Apparel** | `mens-shirts` | `https://dummyjson.com/products/category/mens-shirts` | 4–5 items |
| 5 | **Home & Living** | `furniture` | `https://dummyjson.com/products/category/furniture` | 4–5 items |
| 6 | **Beauty & Personal Care** | `beauty` | `https://dummyjson.com/products/category/beauty` | 4–5 items |
| **Total** | **6 Canonical Categories** | **6 Verified Slugs** | **Category-Specific Retrieval** | **24–30 Seed Items** |

### Retrieval & Seeding Mechanics
- **Category-Specific Retrieval:** To avoid skewed data distributions (items 1–30 in DummyJSON are predominantly beauty/groceries), the repository fetches products per category: `GET /products/category/{slug}?limit=5`.
- **Bundled Offline Seed Snapshot:** A pre-packaged JSON snapshot (`app/src/main/assets/seed_products.json`) containing 24–30 curated products is bundled directly in the APK. On initial launch, Room is seeded from this snapshot, guaranteeing instant offline usability.

---

## 4. Discovered Design Inconsistencies & Approved Resolutions

| Identified Inconsistency in Stitch | Root Cause in Export | Approved Architectural Resolution |
|---|---|---|
| **Top Bar Content Leakage in Cart & Wishlist** | Cloned from Home template (`"Home / ShopSmart M3"`) | Replace with dedicated titles: `"Shopping Cart"` and `"Saved Items"`. |
| **Top Bar Mismatch in Product Details** | PNG displays `"Home"`; HTML displays `"Product Details"` | Follow `code.html`: Back arrow (`arrow_back`), title `"Product Details"`, subtitle `"ShopSmart"`. |
| **Top Bar Cloned in Search Screen** | Displays `"Shopsmart Checkout / ShopSmart M3"` & SSL badge | Replace with Back arrow and `"Search Catalog"`. |
| **Security Badge in Settings Screen** | Displays `"256-bit SSL"` in Settings top bar | Replace with `"Preferences & App Controls"`. |
| **Onboarding Header Clutter** | Displays back, share, and profile buttons | Strip all navigation actions; display only a clean `"Skip"` text button. |
| **Dual Bottom Bars on Product Details** | Bottom navigation bar rendered over "Add to Cart" CTA | Enforce `bottomBar = null` on Product Details (and all secondary stack screens). |
| **Branding Name Discrepancy** | Header logo displays `"Spark Shop"` | Standardize application branding to **ShopSmart**. |
| **Primary Color Ambiguity** | Frontmatter `#4F378A` vs Narrative `#6750A4` | Adopt authoritative canonical token `#6750A4` (M3 Purple 40) for Light theme. |

---

## 5. Scope Restrictions & Feature Deferrals

Per owner decisions, the following features are explicitly excluded from the initial version to eliminate complexity and risk:

1. **Voice Search & Barcode Scanning (Deferred):**
   - The microphone and camera icons in the search bar are removed/disabled to prevent exposing non-functional controls.
2. **SQL Terminal (Excluded):**
   - Developer Diagnostics will **not** include a raw SQL query execution terminal or live unformatted logcat view. Instead, it provides safe, read-only entity counters (`UserEntity`, `ProductEntity`, `CartEntity`, `OrderEntity`).
3. **Application-Level Offline Simulation:**
   - The "Simulate Offline Mode" toggle is an application-level network bypass interceptor, **not** a claim that device connectivity is disabled.
4. **Data Reset Confirmation:**
   - "Reset Demo Data" in Developer Diagnostics requires explicit user confirmation via an `AlertDialog`.
5. **No Plaintext Passwords:**
   - Demonstration authentication validates input in memory and stores session state in **DataStore Preferences**. Passwords are never saved in plaintext.
6. **Order History In Scope; Help & Support Deferred:**
   - Order History is formally in scope as a lightweight list screen. Help & Support is deferred for initial release.

---

## 6. Offline-First Architecture & DummyJSON Integration

```
                         ┌────────────────────────────────────┐
                         │       Remote DummyJSON API         │
                         │    https://dummyjson.com/products  │
                         └─────────────────▲──────────────────┘
                                           │
                                  Retrofit 2 + OkHttp
                            (Category-Specific Fetch & Refresh)
                                           │
                         ┌─────────────────▼──────────────────┐
                         │      Offline-First Repository      │
                         │      (Single Source of Truth)      │
                         └─────────────────▲──────────────────┘
                                           │
                                Reads & Writes (Always Local)
                                           │
                         ┌─────────────────▼──────────────────┐
                         │        Room SQLite Database        │
                         │   (Product, Cart, Wishlist, Order) │
                         └─────────────────▲──────────────────┘
                                           │
                                Kotlin Flow<T> Streams
                                           │
                         ┌─────────────────▼──────────────────┐
                         │      Jetpack Compose UI Layer      │
                         │    (ViewModels & Screen States)    │
                         └────────────────────────────────────┘
```

---

## 7. Scalable Android Package Structure

```
com.rgi.shopsmart/
│
├── ShopSmartApp.kt                    // Application class (@HiltAndroidApp)
├── MainActivity.kt                    // Single Activity entry point (@AndroidEntryPoint)
│
├── navigation/                        // Root navigation and tab orchestration
│   ├── ShopSmartNavHost.kt            // Central Jetpack Compose NavHost
│   ├── Destinations.kt                // Type-safe route definitions & arguments
│   ├── TopLevelDestination.kt         // 5 Primary bottom-bar destinations
│   └── NavGraphBuilders.kt            // Feature navigation builders
│
├── core/                              // Reusable cross-cutting foundation
│   ├── common/                        // Result<T>, AppDispatchers, Extensions, Constants
│   ├── model/                         // Pure domain models (Product, CartItem, Order, User)
│   ├── database/                      // Room Database infrastructure
│   │   ├── ShopSmartDatabase.kt       // RoomDatabase abstract class
│   │   ├── entity/                    // ProductEntity, CartEntity, WishlistEntity, OrderEntity
│   │   └── dao/                       // ProductDao, CartDao, WishlistDao, OrderDao
│   ├── network/                       // Retrofit & DummyJSON API
│   │   ├── api/                       // DummyJsonApiService
│   │   ├── model/                     // DummyProductDto, DummyCategoryDto
│   │   └── interceptor/               // OfflineSimulationInterceptor, LoggingInterceptor
│   ├── data/                          // Repository implementations (SSOT pattern)
│   │   ├── repository/                // ProductRepositoryImpl, CartRepositoryImpl, WishlistRepositoryImpl, etc.
│   │   └── seed/                      // Local seed data provider (assets/seed_products.json)
│   ├── datastore/                     // Preferences DataStore (User session, Theme preferences)
│   └── designsystem/                  // Material Design 3 Design System
│       ├── theme/                     // Color.kt, Type.kt, Shape.kt, Theme.kt, Spacing.kt
│       └── component/                 // Reusable Compose UI components (Buttons, Cards, Chips, AppBars)
│
└── feature/                           // Feature modules (Presentation + ViewModel + UiState)
    ├── onboarding/                    // OnboardingScreen, OnboardingViewModel
    ├── auth/                          // LoginScreen, RegistrationScreen, AuthViewModel
    ├── home/                          // HomeScreen, HomeViewModel
    ├── categories/                    // CategoriesScreen, CategoriesViewModel
    ├── productlist/                   // ProductListingScreen, ProductListingViewModel
    ├── productdetail/                 // ProductDetailsScreen, ProductDetailsViewModel
    ├── search/                        // SearchScreen, SearchViewModel
    ├── wishlist/                      // WishlistScreen, WishlistViewModel
    ├── cart/                          // CartScreen, CartViewModel
    ├── checkout/                      // CheckoutScreen, CheckoutViewModel
    ├── orderconfirmation/             // OrderConfirmationScreen, OrderConfirmationViewModel
    ├── orderhistory/                  // OrderHistoryScreen, OrderHistoryViewModel (In Scope)
    ├── profile/                       // ProfileScreen, ProfileViewModel
    ├── settings/                      // SettingsScreen, SettingsViewModel
    └── diagnostics/                   // DeveloperDiagnosticsScreen, DiagnosticsViewModel (Read-Only)
```

---

## 8. Refined Implementation Sequence (Small, Reviewable Milestones)

```
Milestone 1: Tooling & Dependency Configuration
  - Add KSP, Hilt, Room, Retrofit, Coil, Navigation Compose, DataStore to build files.
  - Configure Application class with @HiltAndroidApp.
  - Verification: Clean build and successful app launch.

Milestone 2: Design System Foundation
  - Implement Color.kt, Type.kt, Shape.kt, Spacing.kt, Theme.kt.
  - Build atomic components (AppBars, Buttons, Chips, Product Cards, Quantity Counter, Badges).
  - Verification: Compose Previews in Light & Dark modes.

Milestone 3: Database & DummyJSON Networking
  - Implement Room entities, DAOs, and ShopSmartDatabase (WAL mode).
  - Bundle assets/seed_products.json (24–30 curated products across 6 categories).
  - Implement Retrofit DummyJsonApiService and category-specific loader.
  - Implement ProductRepositoryImpl with Flow observation and basic network error handling.
  - Verification: Unit tests verifying Room CRUD and Repository offline fallback.

Milestone 4: Root Navigation & Top-Level Scaffold
  - Implement ShopSmartNavHost, TopLevelDestination, and dynamic BottomBar visibility.
  - Connect the 5 primary tabs (Home, Categories, Wishlist, Cart, Profile) with backstack preservation.
  - Verification: Interactive bottom navigation tab switching with state preservation.

Milestone 5: Catalogue Browsing & Search Features
  - Build HomeScreen, CategoriesScreen, ProductListingScreen, ProductDetailsScreen, and SearchScreen.
  - Integrate Coil image loading with placeholder/error fallbacks.
  - Verification: End-to-end browsing, category filtering, search queries, and offline cache verification.

Milestone 6: Transactional Features (Wishlist, Cart, Checkout & Order History)
  - Build WishlistScreen, CartScreen, CheckoutScreen (3-step stepper), OrderConfirmationScreen, and OrderHistoryScreen.
  - Implement voucher discount calculation, quantity adjustments, and local order archival in Room.
  - Verification: Complete purchase simulation from product card to order confirmation and history review.

Milestone 7: Profile, Settings, Developer Diagnostics & Polish
  - Build ProfileScreen, SettingsScreen (Theme/Cache controls), and read-only DeveloperDiagnosticsScreen.
  - Add application-level "Simulate Offline Mode" toggle and safe cache reset with confirmation dialog.
  - Verification: Full end-to-end user journeys and offline resilience testing.
```

---
*End of Refined Architectural Analysis.*
