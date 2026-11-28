# ShopSmart Android – Run 2 Review & Final Corrections

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android E-Commerce Application)  
**Package Namespace:** `com.rgi.shopsmart`

---

## 1. Executive Summary

This review document captures the final architectural corrections required following the owner's evaluation of Run 2. It tracks every owner correction, identifies the original issue or misconception, specifies the revised architectural decision, and establishes the precise implementation guidelines for subsequent phases.

Per strict project constraints, **no application source files or Gradle build files have been modified**. All architecture, requirements, and design system documents have been updated to reflect these corrections and set to `Proposed – Pending Owner Approval`.

---

## 2. Itemized Owner Corrections & Revised Decisions

### Correction 1: DummyJSON Category Mapping & Retrieval Strategy

- **Original Issue:**  
  The Run 2 proposal assumed that a single `GET /products?limit=30` request to DummyJSON would return a balanced 4–5 products across all 6 ShopSmart categories. In reality, DummyJSON returns products sequentially by ID (items 1–30 are almost exclusively beauty, fragrances, and groceries). Furthermore, category slugs were assumed rather than verified against the live API, and there was no provision for a fresh app install operating completely offline.
- **Revised Decision:**  
  1. **API Slug Verification:** Every category slug was verified against DummyJSON's official category endpoints (`https://dummyjson.com/products/category-list` and `https://dummyjson.com/products/categories`):
     - `smartphones` (Smartphones)
     - `laptops` (Electronics & Laptops)
     - `mens-watches` (Wearables & Watches)
     - `mens-shirts` (Fashion & Apparel)
     - `furniture` (Home & Living)
     - `beauty` (Beauty & Personal Care)
  2. **Category-Specific Retrieval:** Remote fetching will query each specific category endpoint (`GET /products/category/{slug}?limit=5`) to curate exactly 4–5 products per category (total 24–30 products).
  3. **Bundled Offline Seed Snapshot:** A pre-packaged JSON snapshot (`app/src/main/assets/seed_products.json`) containing exactly 24–30 curated products will be bundled with the APK. On fresh installation, the local database initializer seeds Room from this JSON snapshot, guaranteeing complete offline browsing without any network access.

---

### Correction 2: Authentication & Session Management

- **Original Issue:**  
  The proposal left ambiguity regarding password storage (risking plaintext storage in SQLite) and assumed "Alex Morgan" was a mandatory hardcoded identity.
- **Revised Decision:**  
  1. **DataStore for Session Preferences:** Session state is managed using Jetpack Preferences DataStore (`isLoggedIn: Boolean`, `userEmail: String`, `displayName: String`, `membershipTier: String`).
  2. **No Plaintext Passwords:** Passwords are never persisted in plaintext in SQLite or DataStore. Because this is a local demonstration flow, authentication evaluates input in memory during form submission and stores only session flags and profile tokens.
  3. **Generic User Profile:** The identity "Alex Morgan" is not mandatory. The profile displays user-entered credentials from registration, or defaults to a generic `"Demo Shopper"` (`demo@shopsmart.local`) in guest mode.

---

### Correction 3: Search Scope & Feature Deferrals

- **Original Issue:**  
  Stitch mockups included voice search (microphone icon) and barcode/QR scanner icons in the search bar. Including non-functional or half-implemented hardware features creates user confusion.
- **Revised Decision:**  
  1. **Strictly In-Scope Search:**
     - Query filtering across product **title**, **brand**, and **category** fields.
     - Local Room-based SQL query (`LIKE` matching on indexed columns).
     - Recent search query chips (saved in DataStore/Room).
     - "Clear Search History" action.
     - Empty search state (no results) and error states.
  2. **Explicitly Deferred Features:** Voice search (speech recognition intent) and barcode/QR scanning (CameraX / ML Kit) are deferred. The search bar UI will not expose non-functional microphone or scanner buttons.

---

### Correction 4: Streamlined & Functional Settings

- **Original Issue:**  
  The Stitch Settings mockup contained non-functional speculative switches (e.g., auto-sync toggles, high-resolution image download toggles) and a nonsensical "256-bit SSL" badge in the app bar.
- **Revised Decision:**  
  The Settings screen will retain **strictly functional controls**:
  1. **Theme Mode:** System Default / Light / Dark (persisted in DataStore, dynamically updating `ShopSmartTheme`).
  2. **Cache Information:** Displaying local catalogue item count and estimated database allocation.
  3. **Clear Cached Data:** A functional button protected by a confirmation dialog that flushes cached product entities and resets the catalogue.
  4. **App Version:** Displaying app and database version metadata.
  5. **Developer Diagnostics Link:** Navigation row to open the diagnostics dashboard.
  6. **Deferred:** Auto-sync toggles and high-res image download switches are removed from the UI.

---

### Correction 5: Developer Diagnostics Refinement

- **Original Issue:**  
  The mockup claimed "Wi-Fi Connected / 0ms ping" and showed a raw SQL query logcat terminal (`LOGCAT_FLOW_STREAM`), implying live device network manipulation and arbitrary query execution.
- **Revised Decision:**  
  1. **Application-Level Network Bypass:** The "Simulate Offline Mode" toggle is explicitly an application-level OkHttp/Repository bypass interceptor. It does **not** disable the device's actual Wi-Fi or cellular radio; it instructs the repository to ignore remote network calls and serve exclusively from Room.
  2. **Confirmation Required on Data Reset:** Tapping "Reset Demo Data" triggers an `AlertDialog` requiring user confirmation before resetting Room tables to the bundled JSON snapshot.
  3. **Read-Only Telemetry:** Diagnostics is strictly read-only (displaying schema version, SQLite WAL mode, and entity count badges for `UserEntity`, `ProductEntity`, `CartEntity`, and `OrderEntity`). The raw SQL terminal and logcat stream are completely excluded.

---

### Correction 6: Functional Scope Clarification (Order History & Help/Support)

- **Original Issue:**  
  Scope boundaries for Order History, Help & Support, and simulated checkout payments were undefined.
- **Revised Decision:**  
  1. **Order History (IN SCOPE):** A lightweight screen/sheet accessible from Profile and Order Confirmation that queries `OrderEntity` from Room, allowing users to inspect archived simulated orders.
  2. **Help & Support (DEFERRED):** Excluded from the initial release (or represented by a static dialog) to prevent unapproved scope creep.
  3. **Simulated Payment:** Checkout and Order Confirmation will explicitly label payment as `"Demo Payment • Test Mode"` (e.g., simulated Google Pay test card) with clear disclaimers that no monetary transaction occurs.

---

### Correction 7: Dependency Validation & Tooling Verification

- **Original Issue:**  
  Need to recheck exact Gradle wrapper, AGP, Kotlin, KSP, Room, and Compose versions against the current workspace and document compatibility evidence.
- **Revised Decision:**  
  The current workspace configuration was thoroughly verified:
  - **Gradle Wrapper:** `gradle-9.6.0-bin.zip` (verified in `gradle/wrapper/gradle-wrapper.properties`)
  - **AGP:** `9.4.1` (verified in `gradle/libs.versions.toml`)
  - **Kotlin:** `2.2.10` (verified in `gradle/libs.versions.toml`)
  - **Compose BOM:** `2026.02.01` (verified in `gradle/libs.versions.toml`)
  - **Compile / Target SDK:** `37` (verified in `app/build.gradle.kts`)
  - **Min SDK:** `24` (Android 7.0 Nougat)
  - **Java Target:** `JavaVersion.VERSION_11`

  *Compatibility Analysis & Target Library Baseline:*
  - **KSP:** `com.google.devtools.ksp` version `2.2.10-1.0.29` (strictly aligned with Kotlin 2.2.10).
  - **Dagger Hilt:** `com.google.dagger:hilt-android:2.55` with `androidx.hilt:hilt-navigation-compose:1.2.0`.
  - **Room Database:** `androidx.room:room-runtime:2.6.1` and `room-ktx:2.6.1` with `room-compiler:2.6.1` processed via KSP.
  - **Retrofit & OkHttp:** `com.squareup.retrofit2:retrofit:2.11.0`, `converter-gson:2.11.0`, `okhttp3:logging-interceptor:4.12.0`.
  - **Coil:** `io.coil-kt:coil-compose:2.7.0`.
  - **Navigation Compose:** `androidx.navigation:navigation-compose:2.8.5`.
  - **DataStore:** `androidx.datastore:datastore-preferences:1.1.2`.
  - **Material Icons Extended:** `androidx.compose.material:material-icons-extended:1.7.6`.

  *Strict Constraint Enforcement:* No Gradle files or dependencies were modified during this task.

---

### Correction 8: Document Status Update

- **Original Issue:**  
  Documents were labeled "Approved & Finalized Baseline" prior to formal owner sign-off.
- **Revised Decision:**  
  All architecture and requirements documents have been updated to status:  
  **`Proposed – Pending Owner Approval`**.

---

## 3. Explicit Category Mapping Table

| # | ShopSmart Category Display Name | Verified DummyJSON Category Slug | Verification Endpoint | Target Curated Items |
|---|---|---|---|---|
| 1 | **Electronics & Laptops** | `laptops` | `https://dummyjson.com/products/category/laptops` | 4–5 items |
| 2 | **Smartphones** | `smartphones` | `https://dummyjson.com/products/category/smartphones` | 4–5 items |
| 3 | **Wearables & Watches** | `mens-watches` | `https://dummyjson.com/products/category/mens-watches` | 4–5 items |
| 4 | **Fashion & Apparel** | `mens-shirts` | `https://dummyjson.com/products/category/mens-shirts` | 4–5 items |
| 5 | **Home & Living** | `furniture` | `https://dummyjson.com/products/category/furniture` | 4–5 items |
| 6 | **Beauty & Personal Care** | `beauty` | `https://dummyjson.com/products/category/beauty` | 4–5 items |
| **Total** | **6 Canonical Categories** | **6 Verified Slugs** | **Category-Specific Retrieval** | **24–30 Seed Items** |

---

## 4. Unresolved Technical Questions for Owner Confirmation

1. **Seed Data Snapshot Bundling:** Confirm that `seed_products.json` should be stored under `app/src/main/assets/seed_products.json` and parsed via `Gson` during database creation callback (`RoomDatabase.Callback.onCreate()`).
2. **Order History Presentation:** Confirm whether Order History should be a dedicated full-screen destination (`ScreenRoute.OrderHistory`) or a modal bottom sheet launched from Profile. (Recommendation: Dedicated full-screen destination without bottom bar).

---
*End of Run 2 Review and Corrections Document.*
