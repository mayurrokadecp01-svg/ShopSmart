# ShopSmart Android – Architectural Decision Records (ADRs) (Refined)

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android E-Commerce Application)  
**Package Namespace:** `com.rgi.shopsmart`

---

## Index of Architectural Decision Records

- [ADR-001: Jetpack Compose & Single-Activity Architecture](#adr-001-jetpack-compose--single-activity-architecture)
- [ADR-002: Offline-First Repository with Room as Local Source of Truth](#adr-002-offline-first-repository-with-room-as-local-source-of-truth)
- [ADR-003: Remote Catalogue Integration via DummyJSON & Category-Specific Retrieval](#adr-003-remote-catalogue-integration-via-dummyjson--category-specific-retrieval)
- [ADR-004: Pragmatic Synchronization & Network Error Handling Strategy](#adr-004-pragmatic-synchronization--network-error-handling-strategy)
- [ADR-005: 6 Canonical Categories & Bundled Offline Seed Snapshot](#adr-005-6-canonical-categories--bundled-offline-seed-snapshot)
- [ADR-006: Demo Authentication & DataStore Session Management (No Plaintext Passwords)](#adr-006-demo-authentication--datastore-session-management-no-plaintext-passwords)
- [ADR-007: Simulated Checkout & Local Order History Archival](#adr-007-simulated-checkout--local-order-history-archival)
- [ADR-008: Read-Only Developer Diagnostics & Application-Level Network Bypass](#adr-008-read-only-developer-diagnostics--application-level-network-bypass)
- [ADR-009: Bottom Navigation Bar Visibility on Primary vs. Secondary Destinations](#adr-009-bottom-navigation-bar-visibility-on-primary-vs-secondary-destinations)
- [ADR-010: Scope Exclusions & Feature Deferrals (Voice Search, Barcode, SQL Terminal)](#adr-010-scope-exclusions--feature-deferrals-voice-search-barcode-sql-terminal)
- [ADR-011: Dependency Compatibility & Tooling Strategy (Kotlin 2.2.10 & AGP 9.4.1)](#adr-011-dependency-compatibility--tooling-strategy-kotlin-2210--agp-941)

---

### ADR-001: Jetpack Compose & Single-Activity Architecture

**Status:** Proposed – Pending Owner Approval  
**Context:**  
ShopSmart requires a responsive, maintainable mobile UI adhering to Material Design 3 guidelines. Traditional multi-Activity or Fragment-based navigation introduces lifecycle complexity, state bundle serialization friction, and boilerplate.

**Decision:**  
Adopt a **100% Jetpack Compose Single-Activity Architecture** hosted in `MainActivity`. Navigation between screens is managed by `NavHost` from Jetpack Navigation Compose, passing type-safe destinations.

**Consequences:**  
- Eliminates Fragment lifecycle management issues.
- Enables declarative UI rendering and instant theme switching (System / Light / Dark / Dynamic Color).
- Requires strict state hoisting and unidirectional data flow (UDF) across all screens.

---

### ADR-002: Offline-First Repository with Room as Local Source of Truth

**Status:** Proposed – Pending Owner Approval  
**Context:**  
The application must support seamless offline product browsing, persistent cart management, and offline wishlist tracking. The UI must never stall or render blank screens when connectivity drops.

**Decision:**  
Implement the **Offline-First Single Source of Truth (SSOT)** pattern powered by **Room Database**:
1. All catalogue UI screens observe local Room tables via Kotlin `Flow<List<Product>>`.
2. When the user opens the catalogue or pulls to refresh, the Repository dispatches a network request via Retrofit.
3. Upon receiving remote data, the Repository upserts entities into Room.
4. Room automatically emits the updated data to the observing ViewModels and Composables.
5. If the network call fails or the device is offline, Room continues emitting cached records without interrupting the user.

**Consequences:**  
- Zero UI latency when opening screens.
- Graceful offline fallback without redundant in-memory caching.
- Cart and wishlist mutations are committed to SQLite immediately and persist across app reboots.

---

### ADR-003: Remote Catalogue Integration via DummyJSON & Category-Specific Retrieval

**Status:** Proposed – Pending Owner Approval  
**Context:**  
A realistic e-commerce application requires rich product data. DummyJSON (`https://dummyjson.com/`) provides an excellent public catalogue. However, assuming that a single `GET /products?limit=30` returns an even distribution across categories is incorrect: DummyJSON returns products sequentially by ID (items 1–30 are almost exclusively beauty, fragrances, and groceries).

**Decision:**  
1. **Explicit Category Slugs:** Map the 6 ShopSmart categories to verified DummyJSON slugs:
   - Electronics & Laptops: `laptops`
   - Smartphones: `smartphones`
   - Wearables & Watches: `mens-watches`
   - Fashion & Apparel: `mens-shirts`
   - Home & Living: `furniture`
   - Beauty & Personal Care: `beauty`
2. **Category-Specific Retrieval:** Query remote products by category using `GET /products/category/{slug}?limit=5` to ensure exactly 4–5 curated products per category (total 24–30 items).
3. **Bundled Offline Seed Snapshot:** Include a pre-packaged JSON file (`app/src/main/assets/seed_products.json`) containing these 24–30 items. On fresh install, Room is seeded from this file, guaranteeing complete offline browsing without any network access.

**Consequences:**  
- Guarantees balanced catalogue diversity across all 6 categories.
- Ensures immediate offline availability on fresh install.
- Eliminates reliance on arbitrary general queries.

---

### ADR-004: Pragmatic Synchronization & Network Error Handling Strategy

**Status:** Proposed – Pending Owner Approval  
**Context:**  
Real-world distributed sync requires conflict resolution algorithms, server timestamps, and multi-master transaction rollback, which introduces immense architectural complexity inappropriate for a client-side demo application.

**Decision:**  
Adopt a **Pragmatic, Local-First Synchronization Model**:
1. **Reads:** Room is always the local source of truth. Remote fetching updates Room in the background.
2. **Writes (Cart, Wishlist, Orders):** Committed immediately to local Room tables. Cart and Wishlist are device-persistent.
3. **Error Handling:** When a network request fails (timeout, 5xx, or offline), the error is caught at the repository layer, converted to a UI message / banner (e.g., `"Viewing cached catalogue. Pull to retry"`), and does not crash or block the UI.
4. **No Distributed Conflict Resolution:** Exclude vector clocks, multi-phase commit, or two-way mutation conflict resolution in this version.

**Consequences:**  
- Greatly simplifies the repository and data layer implementation.
- Extremely robust, predictable, and easy to maintain and test.
- Delivers an authentic offline user experience without distributed sync overhead.

---

### ADR-005: 6 Canonical Categories & Bundled Offline Seed Snapshot

**Status:** Proposed – Pending Owner Approval  
**Context:**  
Stitch mockup text referenced "819 catalog entities" and "24 categories". Bundling or mocking 819 items creates unnecessary memory overhead, large APK/asset footprints, and slow database seeding without adding functional architectural value.

**Decision:**  
Standardize on **20–30 representative seed products across 6 canonical categories** sourced from DummyJSON and bundled locally in `app/src/main/assets/seed_products.json`.

**Consequences:**  
- Fast database initialization and sub-second initial seeding.
- Provides ample data diversity to demonstrate 2-column grids, horizontal carousels, category filtering, search queries, cart mutations, and wishlist items.
- Perfectly fits mobile memory budgets.

---

### ADR-006: Demo Authentication & DataStore Session Management (No Plaintext Passwords)

**Status:** Proposed – Pending Owner Approval  
**Context:**  
The application needs to showcase authentication screens (Onboarding, Login, Registration, and User Profile) without requiring a remote identity provider. Storing passwords in plaintext (even for a demo) violates secure Android development practices. Furthermore, user identity should not be hardcoded to "Alex Morgan".

**Decision:**  
Implement **Demonstration Authentication** with secure session preferences:
1. **DataStore Preferences:** Active session state is stored in Jetpack Preferences DataStore (`isLoggedIn: Boolean`, `userEmail: String`, `displayName: String`, `tier: String`).
2. **No Plaintext Passwords:** Passwords are evaluated strictly in memory during form validation and are never persisted in SQLite or DataStore.
3. **Generic Identity:** The user profile displays user-entered credentials from registration, or defaults to a generic `"Demo Shopper"` (`demo@shopsmart.local`) in guest mode.
4. **Sign Out:** Clears the DataStore session and resets the navigation backstack to the Login screen.

**Consequences:**  
- Adheres to security best practices by eliminating plaintext password storage.
- Fully demonstrable authentication flow that works 100% offline.
- No third-party auth SDKs or external server dependencies.

---

### ADR-007: Simulated Checkout & Local Order History Archival

**Status:** Proposed – Pending Owner Approval  
**Context:**  
Live payment gateway SDKs require live merchant accounts, PCI compliance, and payment backend webhooks. Placed demo orders must be verifiable by the user.

**Decision:**  
1. **Simulated Checkout Flow:** Checkout guides the user through Shipping → Payment → Review, with payment explicitly labeled as `"Demo Payment • Test Mode"`.
2. **Local Order Archival:** Clicking "Place Demo Order" clears the cart and inserts an `OrderEntity` into local Room storage with a generated order number (e.g., `#SM-849204-DB`).
3. **Order History Screen (In Scope):** Order History is formally included in scope as a lightweight list screen accessible from Profile and Order Confirmation, allowing users to inspect archived simulated orders.

**Consequences:**  
- Demonstrates realistic e-commerce transactional progression without external payment dependencies.
- Placed orders are permanently archived in SQLite and visible in Profile and Order History.

---

### ADR-008: Read-Only Developer Diagnostics & Application-Level Network Bypass

**Status:** Proposed – Pending Owner Approval  
**Context:**  
The Stitch mockups included a Developer Diagnostics screen with a raw SQL query logcat terminal (`LOGCAT_FLOW_STREAM`) and claimed to show live network connectivity. Allowing arbitrary SQL input in UI risks crashes and architectural instability.

**Decision:**  
Implement Developer Diagnostics as a **Read-Only, Safe Architectural Dashboard**:
1. **Application-Level Network Bypass:** The "Simulate Offline Mode" toggle is an application-level OkHttp/Repository bypass interceptor. It does **not** alter device radios; it instructs the repository to ignore remote network calls and serve exclusively from Room.
2. **Safe Reset with Confirmation:** Tapping "Reset Demo Data" triggers an `AlertDialog` requiring user confirmation before resetting Room tables to the bundled JSON snapshot.
3. **Read-Only Telemetry:** Displays schema version, SQLite WAL mode, allocated heap, and entity count badges (`UserEntity`, `ProductEntity`, `CartEntity`, `OrderEntity`).
4. **Excluded:** Raw SQL query terminal and live logcat stream.

**Consequences:**  
- Safe, crash-proof diagnostic tool that provides transparent architectural validation for testers and reviewers.

---

### ADR-009: Bottom Navigation Bar Visibility on Primary vs. Secondary Destinations

**Status:** Proposed – Pending Owner Approval  
**Context:**  
In the Stitch exports, the bottom navigation bar appeared on secondary stack screens (such as Product Details), creating dual sticky footers that competed with the "Add to Cart" action bar.

**Decision:**  
Enforce strict separation between **Primary Tab Destinations** and **Secondary Stack Destinations**:
- **Primary Destinations (Show BottomBar):**
  1. Home (`HomeScreen`)
  2. Categories (`CategoriesScreen`)
  3. Wishlist (`WishlistScreen`)
  4. Cart (`CartScreen`)
  5. Profile (`ProfileScreen`)
- **Secondary Destinations (Hide BottomBar):**
  1. Product Listing (`ProductListingScreen`)
  2. Product Details (`ProductDetailsScreen`)
  3. Product Search (`SearchScreen`)
  4. Checkout (`CheckoutScreen`)
  5. Order Confirmation (`OrderConfirmationScreen`)
  6. Order History (`OrderHistoryScreen`)
  7. Settings (`SettingsScreen`)
  8. Developer Diagnostics (`DeveloperDiagnosticsScreen`)
  9. Auth Screens (`OnboardingScreen`, `LoginScreen`, `RegistrationScreen`)

**Consequences:**  
- Conforms to Android Material Design 3 navigation guidelines.
- Maximizes screen real estate for deep browsing and transaction workflows.
- Eliminates dual bottom bar touch target collisions.

---

### ADR-010: Scope Exclusions & Feature Deferrals (Voice Search, Barcode, SQL Terminal)

**Status:** Proposed – Pending Owner Approval  
**Context:**  
Pragmatic software delivery requires deferring secondary hardware integrations and excluding non-functional or high-risk features.

**Decision:**  
1. **Voice Search & Barcode Scanning (Deferred):** The microphone and camera icons in the search bar are removed/disabled to prevent exposing non-functional controls.
2. **SQL Terminal (Excluded):** Replaced with safe, read-only entity inspection cards.
3. **Auto-Sync & High-Res Image Switches (Deferred):** Removed from Settings to ensure all exposed settings are 100% functional (Theme Mode, Cache Info, Clear Cache, App Version, Diagnostics).
4. **Help & Support Module (Deferred):** Excluded from the initial release to focus on the 12 core e-commerce flows.

**Consequences:**  
- Eliminates `CameraX`, `ML Kit`, and speech recognition dependencies.
- Zero runtime camera or audio permission handling overhead.
- Protects codebase simplicity and build performance.

---

### ADR-011: Dependency Compatibility & Tooling Strategy (Kotlin 2.2.10 & AGP 9.4.1)

**Status:** Proposed – Pending Owner Approval  
**Context:**  
The project is configured with modern tooling:
- Gradle Wrapper: `9.6.0` (`gradle/wrapper/gradle-wrapper.properties`)
- AGP: `9.4.1` (`gradle/libs.versions.toml`)
- Kotlin: `2.2.10` (`gradle/libs.versions.toml`)
- Compose BOM: `2026.02.01` (`gradle/libs.versions.toml`)
- Target / Compile SDK: `37` (`app/build.gradle.kts`)
- Min SDK: `24` (`app/build.gradle.kts`)
- Java Target: `JavaVersion.VERSION_11`

Dependencies for Hilt, KSP, Room, Retrofit, and Coil must be verified for compatibility with Kotlin 2.2.10 and AGP 9.4.1.

**Decision:**  
Specify the following verified, aligned dependency versions:
- **KSP Plugin:** `com.google.devtools.ksp:2.2.10-1.0.29` (strictly aligned with Kotlin 2.2.10).
- **Dagger Hilt:** `com.google.dagger:hilt-android:2.55` and `hilt-compiler:2.55` with `androidx.hilt:hilt-navigation-compose:1.2.0`.
- **Room Database:** `androidx.room:room-runtime:2.6.1` and `room-ktx:2.6.1` with `room-compiler:2.6.1` via KSP.
- **Retrofit & Networking:** `com.squareup.retrofit2:retrofit:2.11.0`, `converter-gson:2.11.0`, `okhttp3:logging-interceptor:4.12.0`.
- **Coil Compose:** `io.coil-kt:coil-compose:2.7.0`.
- **Navigation Compose:** `androidx.navigation:navigation-compose:2.8.5`.
- **DataStore:** `androidx.datastore:datastore-preferences:1.1.2`.
- **Material Icons Extended:** `androidx.compose.material:material-icons-extended:1.7.6`.

*Strict Constraint Enforcement:* No Gradle files or dependencies were modified during this task.

**Consequences:**  
- Clean, conflict-free dependency resolution.
- Uses KSP exclusively (no obsolete `kapt`).
- Maintains strict alignment with the existing project configuration.

---
*End of Architectural Decision Records.*
