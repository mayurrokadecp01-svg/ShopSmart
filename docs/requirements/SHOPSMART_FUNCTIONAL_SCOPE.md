# ShopSmart Android – Functional Scope & Requirements (Refined)

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android E-Commerce Application)  
**Package Namespace:** `com.rgi.shopsmart`

---

## 1. Executive Summary & Product Scope

ShopSmart is a native Android e-commerce demonstration application engineered using modern Android development practices: **Jetpack Compose**, **Material Design 3**, **MVVM with Clean Architecture**, **Hilt Dependency Injection**, **Offline-First Room database architecture**, **Retrofit** with the **DummyJSON API**, and **Coil** for image loading.

The application delivers an authentic retail experience optimized for mobile devices, balancing realistic transactional workflows with pragmatic demonstration boundaries.

---

## 2. Explicit DummyJSON Category Mapping & Sizing

To ensure balanced category representation and robust offline capability, the application standardizes on **6 canonical categories** mapped directly to verified DummyJSON slugs:

```
┌───────────────────────────────┬──────────────────────────────┬───────────────┐
│ ShopSmart Category Display    │ Verified DummyJSON Slug      │ Target Items  │
├───────────────────────────────┼──────────────────────────────┼───────────────┤
│ 1. Electronics & Laptops      │ laptops                      │ 4–5 products  │
│ 2. Smartphones                │ smartphones                  │ 4–5 products  │
│ 3. Wearables & Watches        │ mens-watches                 │ 4–5 products  │
│ 4. Fashion & Apparel          │ mens-shirts                  │ 4–5 products  │
│ 5. Home & Living              │ furniture                    │ 4–5 products  │
│ 6. Beauty & Personal Care     │ beauty                       │ 4–5 products  │
├───────────────────────────────┴──────────────────────────────┼───────────────┤
│ Total Curated Seed Products                                  │ 24–30 items   │
└──────────────────────────────────────────────────────────────┴───────────────┘
```

### Retrieval & Seeding Mechanics
1. **Category-Specific Retrieval:** The repository does **not** rely on a naive single `limit=30` query (which returns predominantly beauty and fragrances). Instead, it queries category-specific endpoints (`GET /products/category/{slug}?limit=5`) to ensure equal representation.
2. **Bundled Offline Seed Snapshot:** A curated JSON snapshot (`app/src/main/assets/seed_products.json`) containing 24–30 items is bundled directly in the APK. On a fresh installation, Room is seeded from this file so the application is 100% operational in airplane mode.

---

## 3. Approved Functional Scope (Modules Breakdown)

```
┌────────────────────────────────────────────────────────────────────────┐
│                        APPROVED FUNCTIONAL MODULES                     │
├───────────────────┬───────────────────┬────────────────────────────────┤
│ 1. Onboarding     │ 2. Demo Auth      │ 3. Home & Catalogue            │
├───────────────────┼───────────────────┼────────────────────────────────┤
│ 4. Categories     │ 5. Product Search │ 6. Product Details             │
├───────────────────┼───────────────────┼────────────────────────────────┤
│ 7. Wishlist       │ 8. Shopping Cart  │ 9. Simulated Checkout          │
├───────────────────┼───────────────────┼────────────────────────────────┤
│ 10. Order Confirm │ 11. Order History │ 12. Profile & Settings         │
├───────────────────┴───────────────────┴────────────────────────────────┤
│ 13. Developer Diagnostics (Read-Only & Safe)                           │
└────────────────────────────────────────────────────────────────────────┘
```

### Module 1: Onboarding
- 3-step horizontal feature pager (Curated Picks, Fast Local Cart, Instant Saved Items).
- Animated dot pager indicator.
- "Continue" CTA advancing through pages; "Skip" action and "Sign In" link.
- Completion state persisted in Jetpack DataStore so it only appears on first launch.

### Module 2: Demonstration Authentication
- **Local Demonstration Flow:** Not connected to a real identity backend.
- **Login:** Email/username and password inputs, show/hide password toggle, "Remember session" checkbox, "Sign In" CTA, and "Continue as Guest".
- **Registration:** First/Last Name, Email, Username, Password with a 3-bar strength indicator (8+ chars, 1 number, 1 symbol), Confirm Password, and Terms checkbox.
- **Session & Security:**
  - Active session persisted via **DataStore Preferences** (`isLoggedIn: Boolean`, `userEmail: String`, `displayName: String`, `tier: String`).
  - **No Plaintext Passwords:** Passwords are evaluated strictly in memory during form submission and are never stored in SQLite or DataStore.
  - User identity is **generic** (defaults to `"Demo Shopper"` or the user-entered name, not hardcoded to Alex Morgan).

### Module 3: Home & Product Catalogue
- Branded Top App Bar with store title, offline sync status pill ("Synced" / "Cached"), search trigger, and profile avatar.
- Greeting row with location pill ("Deliver to Demo Shopper").
- Hero promotional banner ("Spring Tech Drop") with countdown badge and "Shop Now" CTA.
- Horizontal category chip rail filtering by the 6 canonical categories.
- Featured products 2-column grid displaying product cards with image, discount tag, rating, title, price, and "+ Add" button.
- Best sellers section with urgency stock tags.
- Offline status banner communicating local Room database readiness.

### Module 4: Categories & Product Listing
- **Categories Screen (Tab 2):** 2-column card grid displaying the 6 canonical categories with thumbnail imagery, product count, and cache tag.
- **Product Listing Screen (Secondary Stack):** Pushed when tapping a category card or "View All". Displays category title, item count, sort dropdown, and 2-column product grid.

### Module 5: Product Search (Strictly Defined Scope)
- Dedicated search screen with auto-focus.
- **In-Scope Search Capabilities:**
  - Multi-field matching across **product title**, **brand**, and **category** against local Room database.
  - Recent search query chips with "Clear Search History" action.
  - Filter chips ("Under $300", "4★ & up") refining query results.
  - Empty search state (suggesting query adjustments) and error states.
- **Explicitly Deferred:** Voice search (mic button removed/disabled) and barcode scanning (camera button removed/disabled).

### Module 6: Product Details
- Image carousel (via Coil) with dot pager and interactive chip.
- Brand, category, title, star rating row (`★ 4.8 (1.2k)`), "Available offline" pill.
- Pricing card: discounted price, strikethrough original price, savings badge.
- Stock availability ("In Stock • Ships immediately").
- Expandable specifications accordion ("Product Overview & Specifications").
- Sticky bottom action bar: quantity counter (`- 1 +`), wishlist favorite toggle, and primary "Add to Cart • $XX.XX" CTA.

### Module 7: Wishlist
- Accessible via Tab 3 on the main bottom navigation bar.
- Saved items list rendered as horizontal cards observing Room `wishlist_items` via `Flow`.
- Individual item removal (heart toggle) and "Move to Cart" button.
- Sticky bottom bar: "Wishlist Subtotal $XXX.XX" with "Add All to Cart" CTA.
- Empty state with "Explore Products" CTA when no items are saved.

### Module 8: Shopping Cart
- Accessible via Tab 4 on the main bottom navigation bar with real-time badge count.
- List of cart items observing Room `cart_items` via `Flow` with quantity adjustment (`- 1 +`) and trash delete button.
- Promotional voucher entry field (`"SPRING25"`) with validation and applied discount banner.
- Order summary: Subtotal, Discount, Delivery Fee (FREE), Estimated Tax, Total.
- Sticky bottom checkout bar displaying total payable and "Proceed to Checkout ->" CTA.
- "Clear All" action in top app bar; empty cart state when no items exist.

### Module 9: Simulated Checkout
- Secondary stack destination (hides main bottom navigation).
- Clear demo banner: `"Demo checkout – no real payment will be processed"`.
- 3-step checkout stepper: Shipping (Done) → Payment (Active) → Review (Pending).
- Pre-filled Delivery Address card with "Edit" trigger.
- Contact Information card with "Edit" trigger.
- Collapsible items summary accordion previewing cart line items.
- Simulated payment explicitly tagged: `"Demo Payment • Test Mode"` (e.g. Test Google Pay / Test Card).
- Sticky bottom CTA: `"Place Demo Order ->"`.

### Module 10: Order Confirmation
- Success visual confirmation (green checkmark hero circle, `"Order Confirmed!"`).
- Generated Order ID pill (e.g., `"#SM-849204-DB"`) with copy button.
- Local database confirmation card verifying order archival in Room.
- Estimated delivery timeline and tracking stepper (Placed → Processed → Shipped → Delivered).
- Itemized order recap with simulated payment badge.
- Action buttons:
  - `"Continue Shopping"`: Pops backstack to Home root.
  - `"View Order in Local DB / Receipt"`: Opens Order History / Receipt view.
  - `"Back to Home"`: Pops to Home.

### Module 11: Order History (In Scope)
- Accessible from Profile navigation and Order Confirmation.
- Lists past simulated orders retrieved from Room `OrderEntity`.
- Shows order ID, placement timestamp, item count, total paid, and simulated fulfillment status.
- Empty state for new users ("No orders placed yet").

### Module 12: Shopper Profile & Functional Settings
- **Shopper Profile (Tab 5):**
  - Profile card with avatar, generic display name ("Demo Shopper"), email, and tier badge.
  - Stat tiles: Orders Count, Saved Items, Total Spent.
  - Navigation rows: Order History, App Settings, Developer Diagnostics.
  - "Sign Out" button resetting DataStore session and returning to Login.
- **Settings Screen (Functional Only):**
  - **Theme Mode:** System Default / Light / Dark (persisted in DataStore).
  - **Cache Information:** Cached product entity count and estimated local storage usage.
  - **Clear Cached Data:** Button triggering a confirmation dialog before clearing cached product data.
  - **App Version:** Displaying app and database version metadata.
  - **Developer Diagnostics:** Direct navigation link.
  - *(Deferred: Auto-sync and high-res image download toggles are excluded).*

### Module 13: Developer Diagnostics (Read-Only & Safe)
- Accessible via Settings or Home offline banner.
- **Application-Level Offline Simulation:** A toggle activating an OkHttp/Repository bypass interceptor. It does **not** claim to alter device radios (Wi-Fi/cellular), but forces the repository to serve exclusively from Room.
- **Safe Reset with Confirmation:** "Reset Demo Data" button requires explicit confirmation in an `AlertDialog` before restoring tables from `seed_products.json`.
- **Read-Only Telemetry Dashboard:** Displays schema version, SQLite WAL mode, allocated heap, and real-time live Room entity count badges (`UserEntity`, `ProductEntity`, `CartEntity`, `OrderEntity`).
- *(Excluded: Raw SQL query terminal and live logcat stream).*

---

## 4. Scope Restrictions & Excluded / Deferred Features

| Feature / Element | Status | Reason & Architectural Rationale |
|---|---|---|
| **Voice Search** | **Deferred** | Requires Android SpeechRecognizer intent or audio permissions; deferred to maintain focus on core local search. |
| **Barcode / QR Code Scanning** | **Deferred** | CameraX integration, barcode ML Kit dependencies, and camera permissions deferred. |
| **SQL Terminal / Raw Query Tool** | **Excluded** | Security, syntax error, and crash risk. Replaced with safe, read-only entity inspection cards. |
| **Complex Distributed Sync & Conflict Resolution** | **Excluded** | Room serves the UI; Retrofit refreshes Room; network errors trigger friendly local fallback banners. No distributed two-way reconciliation. |
| **Help & Support Module** | **Deferred** | Excluded from the initial release to focus on the 12 primary e-commerce flows. |
| **Auto-Sync & High-Res Image Toggles** | **Deferred** | Removed from Settings to avoid non-functional or misleading UI controls. |
| **Real Backend Authentication (OAuth / JWT)** | **Excluded** | Local demonstration session managed via DataStore. |
| **Real Payment Gateway Integration** | **Excluded** | Checkout is fully simulated locally and tagged as demo. |

---
*End of Functional Scope Document.*
