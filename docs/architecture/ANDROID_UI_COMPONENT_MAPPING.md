# ShopSmart Android – UI Component & Design System Mapping (Refined)

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android Jetpack Compose)  
**Package Namespace:** `com.rgi.shopsmart.core.designsystem`

---

## 1. Overview & Material Design 3 Philosophy

ShopSmart's user interface is built on **Material Design 3 (M3)** using native **Jetpack Compose**. The design system projects modern retail reliability, high transactional efficiency, and explicit status communication for offline caching.

Key design principles:
- **Tonal Elevation:** Surfaces convey elevation through tonal surface color shifts (`SurfaceContainer` tiers) rather than heavy drop shadows, particularly in Dark theme.
- **Expressive Corner Radii:** Geometric hierarchy ranging from crisp 4dp indicators to full pill shapes (`RoundedCornerShape(50)` / 9999dp) for interactive CTAs, chips, and search bars.
- **Dynamic & Semantic Color Roles:** Strict token separation across Primary, Secondary, Tertiary, Surface, and Error roles, including semantic Success and Offline state treatments.
- **Accessible Touch Targets:** Minimum interactive touch target of 48dp on all clickable elements.

---

## 2. Canonical Design Tokens Master

The following design tokens represent the authoritative single source of truth extracted from `shopsmart_native_m3_canonical/DESIGN.md` and `shopsmart_native_m3/DESIGN.md`.

### 2.1 Color Tokens & Material 3 Scheme

#### Light Theme Color Scheme (Canonical)
| Token Name | Hex Code | Material 3 Semantic Role & Usage |
|---|---|---|
| `primary` | `#6750A4` | Dominant CTA fill ("Add to Cart", "Checkout", active tab indicator) |
| `onPrimary` | `#FFFFFF` | Text/icons on primary containers and buttons |
| `primaryContainer` | `#EADDFF` | Lower-contrast fills for active toggles, quantity controls, promo cards |
| `onPrimaryContainer` | `#21005D` | Content on primary containers |
| `primaryFixed` | `#E9DDFF` | Fixed light lavender fill regardless of dark/light theme |
| `onPrimaryFixed` | `#22005D` | Fixed dark purple content on `primaryFixed` |
| `secondary` | `#006A60` | Complementary deep teal (Search filters, verified badges, stock indicator) |
| `onSecondary` | `#FFFFFF` | Content on secondary |
| `secondaryContainer` | `#9EF2E5` | Teal container fill (Offline indicator badge, verified purchase chip) |
| `onSecondaryContainer` | `#00201C` | Content on secondary container |
| `tertiary` | `#7D5260` | Warm accent (Wishlist bookmarks, discount pills, sale alerts) |
| `onTertiary` | `#FFFFFF` | Content on tertiary |
| `tertiaryContainer` | `#FFD8E4` | Soft pink/mauve container for discount badges ("25% OFF") |
| `onTertiaryContainer` | `#31111D` | Content on tertiary container |
| `error` | `#B3261E` | High-visibility destructive / error states |
| `onError` | `#FFFFFF` | Content on error |
| `errorContainer` | `#F9DEDC` | Light pink error background |
| `onErrorContainer` | `#410E0B` | Content on error container |
| `background` | `#FFFBFE` | Base application canvas |
| `onBackground` | `#1D1B20` | Primary text and icons on base canvas |
| `surface` | `#FFFBFE` | Main card and app bar surface |
| `onSurface` | `#1D1B20` | Standard high-contrast text |
| `surfaceVariant` | `#E7E0EC` | Subtle card dividers, input borders, disabled containers |
| `onSurfaceVariant` | `#49454F` | Medium-emphasis secondary text, helper text, inactive icons |
| `outline` | `#79747E` | Input borders, card strokes |
| `outlineVariant` | `#CAC4D0` | Subtle hairline dividers |
| `surfaceContainerLowest` | `#FFFFFF` | Highest-contrast elevated white cards |
| `surfaceContainerLow` | `#F7F2FA` | Secondary card fills, stepper background |
| `surfaceContainer` | `#F3EDF7` | Standard card container fill |
| `surfaceContainerHigh` | `#ECE6F0` | Search bar fill, elevated card surfaces |
| `surfaceContainerHighest` | `#E6E0E9` | Chip resting backgrounds, dividers |
| `success` | `#2E7D32` | Semantic green (In stock, sync completed, payment success) |
| `onSuccess` | `#FFFFFF` | Content on success |
| `successContainer` | `#C8E6C9` | Semantic green container fill |
| `onSuccessContainer` | `#1B5E20` | Content on success container |

#### Dark Theme Color Scheme
| Token Name | Hex Code | Material 3 Semantic Role & Usage |
|---|---|---|
| `primary` | `#D0BCFF` | Light lavender dominant action fill in dark mode |
| `onPrimary` | `#381E72` | High contrast dark text on primary |
| `primaryContainer` | `#4F378B` | Mid-tone container fill |
| `onPrimaryContainer` | `#EADDFF` | Light lavender text on container |
| `secondary` | `#82D5C8` | Light teal action color |
| `onSecondary` | `#003731` | High contrast content on secondary |
| `secondaryContainer` | `#005048` | Deep teal container fill |
| `onSecondaryContainer` | `#9EF2E5` | Light teal text on container |
| `tertiary` | `#EFB8C8` | Light mauve accent tone |
| `onTertiary` | `#492532` | High contrast content on tertiary |
| `tertiaryContainer` | `#633B48` | Deep mauve container fill |
| `onTertiaryContainer` | `#FFD8E4` | Content on tertiary container |
| `background` | `#141218` | Base dark canvas |
| `onBackground` | `#E6E1E5` | Primary text on dark canvas |
| `surface` | `#141218` | Base surface |
| `onSurface` | `#E6E1E5` | High-contrast text on dark surface |
| `surfaceVariant` | `#49454F` | Dark surface dividers and card borders |
| `onSurfaceVariant` | `#CAC4D0` | Medium-emphasis text on dark surface |
| `outline` | `#938F99` | Dark input borders |
| `outlineVariant` | `#49454F` | Dark hairline borders |
| `surfaceContainer` | `#211F26` | Elevated card container in dark mode |
| `surfaceContainerHigh` | `#2B2930` | Top app bars and search containers |

---

### 2.2 Typography Scale (Roboto Flex)

| Style Name | Font Size | Line Height | Font Weight | Letter Spacing | Usage in ShopSmart |
|---|---|---|---|---|---|
| `displayLarge` | `57.sp` | `64.sp` | `Normal (400)` | `-0.25.sp` | Marketing campaigns, splash banners |
| `displayMedium`| `45.sp` | `52.sp` | `Normal (400)` | `0.sp` | Empty state hero text |
| `displaySmall` | `36.sp` | `44.sp` | `Normal (400)` | `0.sp` | Onboarding display headings |
| `headlineLarge`| `32.sp` | `40.sp` | `Normal (400)` | `0.sp` | Screen title hero ("Categories", "Saved Items") |
| `headlineMedium`|`28.sp` | `36.sp` | `Normal (400)` | `0.sp` | Major card section headers ("Welcome Back") |
| `headlineSmall`| `24.sp` | `32.sp` | `Normal (400)` | `0.sp` | Product detail titles, Order confirmation title |
| `titleLarge`   | `22.sp` | `28.sp` | `Medium (500)` | `0.sp` | Top app bar titles ("Product Details", "Checkout") |
| `titleMedium`  | `16.sp` | `24.sp` | `Medium (500)` | `0.15.sp` | Product card titles, order summary item names |
| `titleSmall`   | `14.sp` | `20.sp` | `Medium (500)` | `0.1.sp` | Spec titles, sub-section headers |
| `bodyLarge`    | `16.sp` | `24.sp` | `Normal (400)` | `0.5.sp` | Long-form product descriptions, terms of service |
| `bodyMedium`   | `14.sp` | `20.sp` | `Normal (400)` | `0.25.sp` | Default body copy, address line items |
| `bodySmall`    | `12.sp` | `16.sp` | `Normal (400)` | `0.4.sp` | Review count captions, secondary dates |
| `labelLarge`   | `14.sp` | `20.sp` | `Medium (500)` | `0.1.sp` | Primary CTA button labels ("Add to Cart", "Sign In") |
| `labelMedium`  | `12.sp` | `16.sp` | `Medium (500)` | `0.5.sp` | Filter chips, bottom navigation labels |
| `labelSmall`   | `11.sp` | `16.sp` | `Medium (500)` | `0.5.sp` | Status badges, cart badge counters, discount tags |

---

### 2.3 Layout, Spacing & Shape Scale

```
Spacing Scale Token   Dimension     Native Usage
──────────────────────────────────────────────────────────────────────────
space-xs               4.dp         Icon-to-text gap in badges, mini padding
space-sm               8.dp         Chip padding, input vertical padding, icon gap
space-md              16.dp         Standard screen margins, card inner padding
space-lg              24.dp         Vertical spacing between catalog sections
space-xl              32.dp         Empty state spacing, hero section dividers
touch-target-min      48.dp         Minimum accessible tap boundary

Shape Token           Radius Value  Compose Shape Reference & Usage
──────────────────────────────────────────────────────────────────────────
Extra Small            4.dp         RoundedCornerShape(4.dp) (Small status tags)
Small                  8.dp         RoundedCornerShape(8.dp) (Mini thumbnails, badges)
Medium                12.dp         RoundedCornerShape(12.dp) (Outlined text fields, secondary cards)
Large                 16.dp         RoundedCornerShape(16.dp) (Elevated product cards, hero promo card)
Extra Large           28.dp         RoundedCornerShape(28.dp) (Modal bottom sheets, dialogs)
Full                9999.dp / 50%   CircleShape / RoundedCornerShape(percent = 50) (Buttons, Chips, SearchBar)
```

---

## 3. Atomic Reusable Compose Components

The reusable components are located in `core/designsystem/component`:

```
core/designsystem/component/
├── appbar/
│   ├── ShopSmartMainTopAppBar.kt      // Primary tabs (Logo, sync status pill, search, profile)
│   └── ShopSmartDetailTopAppBar.kt    // Secondary stack screens (Back arrow, title, actions)
├── button/
│   ├── ShopSmartPrimaryButton.kt      // M3 filled pill button (Primary)
│   ├── ShopSmartTonalButton.kt        // M3 tonal pill button (PrimaryContainer)
│   ├── ShopSmartOutlinedButton.kt     // M3 outlined pill button
│   └── ShopSmartQuantityCounter.kt    // (- 1 +) quantity selector
├── card/
│   ├── ProductGridCard.kt             // 2-column catalog card with Coil image & + Add button
│   ├── ProductListCard.kt             // Horizontal row card for Wishlist, Cart & Search
│   ├── CategoryGridCard.kt            // 2-column category card for 6 canonical categories
│   ├── PromoHeroCard.kt               // Marketing banner with countdown and CTA
│   └── StatTileCard.kt                // Profile stat card (Orders, Saved, Spent)
├── chip/
│   ├── ShopSmartFilterChip.kt         // Filter chip (Selected/Unselected states)
│   └── ShopSmartAssistChip.kt         // Quick filter dismiss chip
├── input/
│   ├── ShopSmartSearchBar.kt          // Pill search bar (search icon, clear text, no voice/barcode)
│   ├── ShopSmartTextField.kt          // M3 Outlined text field with 12dp corners
│   └── PasswordStrengthMeter.kt       // 3-bar password strength indicator
├── navigation/
│   └── ShopSmartNavigationBar.kt      // 5-tab M3 bottom navigation bar with badges
├── badge/
│   ├── StockBadge.kt                  // "In Stock" / "Low Stock" badge
│   ├── DiscountBadge.kt               // "25% OFF" tertiary badge
│   ├── OfflineSyncBadge.kt            // "Synced" / "Cached • 14m ago" pill
│   └── OfflineBannerCard.kt           // Local Room database status & offline warning
├── stepper/
│   ├── CheckoutStepper.kt             // 3-step stepper (Shipping -> Payment -> Review)
│   └── DeliveryTrackingStepper.kt     // 4-step delivery tracker
├── diagnostics/
│   ├── DiagnosticMetricCard.kt        // Read-only persistence and memory metric card
│   └── ReadOnlyEntityInspector.kt     // Read-only SQLite entity counts (User, Product, Cart, Order)
└── state/
    ├── EmptyStateView.kt              // Reusable empty state (Cart, Wishlist, Search, Order History)
    ├── ErrorStateView.kt              // Network error state with retry action
    └── ShimmerGridPlaceholder.kt      // Skeleton loading for 2-column catalog grid
```

---

## 4. Screen-by-Screen Component Breakdown (Refined for Final Corrections)

### 4.1 Primary Bottom Navigation Destinations (BottomBar Visible)

#### Screen 1: Home (`HomeScreen`)
- **Top Bar:** `ShopSmartMainTopAppBar` (Title: "ShopSmart M3", Subtitle: "Official Store", Sync Status: "Synced", Search button, Profile button).
- **Greeting Row:** User greeting ("Hello, Demo Shopper! 👋") with delivery location pill ("Deliver to Demo Shopper").
- **Search:** `ShopSmartSearchBar` (Read-only click target opening `SearchScreen`).
- **Hero Promo:** `PromoHeroCard` ("Spring Tech Drop", "Exclusive Deal", "Ends in 12h", "Shop Now ->" CTA).
- **Category Chips:** Horizontal scrolling rail of `ShopSmartFilterChip` for the 6 canonical categories with "View All" link.
- **Featured Products:** 2-column `LazyVerticalGrid` of `ProductGridCard` items populated from Room database.
- **Best Sellers:** Urgency section with flame icon, progress bar ("Only 4 left"), and "+ Add" button.
- **Offline Banner:** `OfflineBannerCard` ("Local Room DB Active", "Full catalog available for instant offline queue").
- **Bottom Bar:** `ShopSmartNavigationBar` (Home active).

#### Screen 2: Categories (`CategoriesScreen`)
- **Top Bar:** `ShopSmartMainTopAppBar` (Title: "Categories", Subtitle: "ShopSmart M3").
- **Header:** Title "Categories", subtitle "Browse curated collections stored locally on your device".
- **Category Grid:** 2-column grid of `CategoryGridCard` items for the **6 canonical categories**:
  1. *Electronics & Laptops* (`laptops`)
  2. *Smartphones* (`smartphones`)
  3. *Wearables & Watches* (`mens-watches`)
  4. *Fashion & Apparel* (`mens-shirts`)
  5. *Home & Living* (`furniture`)
  6. *Beauty & Personal Care* (`beauty`)
- **Bottom Bar:** `ShopSmartNavigationBar` (Categories active).

#### Screen 3: Wishlist (`WishlistScreen`)
- **Top Bar:** `ShopSmartMainTopAppBar` (Title: "Saved Items", Subtitle: "Local Room DB").
- **Wishlist List:** `LazyColumn` of `ProductListCard` items observing Room `wishlist_items` via `Flow`. Each item has thumbnail, title, price, heart toggle, and "Move to Cart" button.
- **Sticky Footer:** "WISHLIST SUBTOTAL $XXX.XX" with `ShopSmartPrimaryButton` ("Add All to Cart").
- **Empty State:** `EmptyStateView` shown if wishlist is empty ("No saved items yet. Browse catalog").
- **Bottom Bar:** `ShopSmartNavigationBar` (Wishlist active with red dot).

#### Screen 4: Shopping Cart (`CartScreen`)
- **Top Bar:** `ShopSmartMainTopAppBar` (Title: "Shopping Cart", Action: "Clear All").
- **Cart List:** `LazyColumn` of `ProductListCard` items observing Room `cart_items` via `Flow` with quantity adjustment (`- 1 +`) and trash delete button.
- **Voucher Row:** Promo code text field ("SPRING25") with "Apply" button and green applied discount badge.
- **Order Summary:** Container card with Subtotal, Promotional Discount, Delivery Fee (FREE), Estimated Tax, and Final Total.
- **Sticky Checkout Bar:** Left: "Total $XXX.XX"; Right: `ShopSmartPrimaryButton` ("Proceed to Checkout ->").
- **Empty State:** `EmptyStateView` shown if cart is empty ("Your cart is empty. Start shopping").
- **Bottom Bar:** `ShopSmartNavigationBar` (Cart active with count badge).

#### Screen 5: Shopper Profile (`ProfileScreen`)
- **Top Bar:** `ShopSmartMainTopAppBar` (Title: "Profile", Subtitle: "Offline-ready").
- **User Card:** Avatar with edit badge, generic display name ("Demo Shopper"), handle ("@demo_shopper"), email ("demo@shopsmart.local"), and tier badge ("Gold Member").
- **Stat Tiles:** 3-column `StatTileCard` row: Orders Count, Saved Items, Total Spent.
- **Navigation Groups:**
  - Shopping & Transactions: "Order History", "App Settings".
  - Device & App Engine: "Offline Catalogs (Cached MBs)", "Developer Diagnostics".
- **Sign Out:** Soft-red `ShopSmartOutlinedButton` ("Sign Out").
- **Bottom Bar:** `ShopSmartNavigationBar` (Profile active).

---

### 4.2 Secondary Stack Destinations (BottomBar Hidden: `bottomBar = null`)

#### Screen 6: Product Listing (`ProductListingScreen`)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Category Title, Share, Filter).
- **Controls:** Category search bar with grid/list toggle, filter chips ("Under $300", "4★ & up").
- **Grid:** 2-column grid of `ProductGridCard` items filtered by category.
- **Bottom Bar:** **Hidden**.

#### Screen 7: Product Details (`ProductDetailsScreen`)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Product Details", Subtitle: "ShopSmart", Share button).
- **Showcase:** Image carousel (Coil) with dot pager, discount badge, and interactive chip.
- **Metadata:** Brand, category, title, star rating row (`★ 4.8 (1.2k)`), "Available offline" pill.
- **Pricing:** Card with discounted price, strikethrough original price, and savings badge.
- **Specs Accordion:** Expandable specifications container ("Driver Unit", "Bluetooth", "Battery Life").
- **Sticky Bottom Action Bar:** Quantity counter (`- 1 +`), favorite heart toggle, and `ShopSmartPrimaryButton` ("Add to Cart • $XX.XX").
- **Bottom Bar:** **Hidden** (prevents dual-bar collision).

#### Screen 8: Product Search (`SearchScreen`)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Search Catalog").
- **Search Input:** `ShopSmartSearchBar` with auto-focus, clear query button. *(Voice search and barcode scanning deferred; buttons removed/disabled)*.
- **Recent Searches:** Horizontal rail of recent query chips with "Clear History" button.
- **Results:** 2-column grid of `ProductGridCard` items matching title, brand, or category from Room.
- **Empty State:** `EmptyStateView` suggesting broader query keywords.
- **Bottom Bar:** **Hidden**.

#### Screen 9: Simulated Checkout (`CheckoutScreen`)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Checkout").
- **Demo Banner:** Info banner ("Demo checkout – no real payment will be processed").
- **Stepper:** `CheckoutStepper` (Shipping [Completed] -> Payment [Active] -> Review [Pending]).
- **Address Card:** Delivery address summary with "Edit" trigger.
- **Contact Card:** Contact email/phone summary with "Edit" trigger.
- **Items Preview:** Collapsible accordion previewing the cart line items.
- **Payment Method:** Tagged as `"Demo Payment • Test Mode"` (e.g. Test Google Pay).
- **Cost Summary:** Subtotal, Delivery Charges (FREE), Estimated Tax, and bold Total.
- **Sticky CTA:** Full-width `ShopSmartPrimaryButton` ("Place Demo Order ->").
- **Bottom Bar:** **Hidden**.

#### Screen 10: Order Confirmation (`OrderConfirmationScreen`)
- **Header:** Green checkmark hero circle, "Order Confirmed!" title, and confirmation message.
- **Order ID Pill:** Tonal badge (e.g., `# #SM-849204-DB`) with copy-to-clipboard button.
- **Room Sync Card:** Status card confirming order committed to local SQLite storage.
- **Delivery Tracker:** `DeliveryTrackingStepper` (Placed -> Processed -> Shipped -> Delivered).
- **Payment Tag:** `"Demo Payment • Test Mode"`.
- **Actions:**
  - Primary: `ShopSmartPrimaryButton` ("Continue Shopping", storefront icon) -> pops to Home.
  - Tonal: `ShopSmartTonalButton` ("View Order History / Receipt") -> opens `OrderHistoryScreen`.
  - Text: `TextButton` ("Back to Home").
- **Bottom Bar:** **Hidden**.

#### Screen 11: Order History (`OrderHistoryScreen` — In Scope)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Order History").
- **Order List:** `LazyColumn` of past simulated orders retrieved from Room `OrderEntity`.
- **Order Item Card:** Order ID, placement date, item count, total paid, and simulated tracking status.
- **Empty State:** `EmptyStateView` when no orders have been placed.
- **Bottom Bar:** **Hidden**.

#### Screen 12: Settings (`SettingsScreen` — Functional Only)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Settings", Subtitle: "Preferences & App Controls").
- **Appearance:** Theme mode segmented button (System / Light / Dark) persisted in DataStore.
- **Cache Management:** Local cache info (item count, allocated MBs) and "Clear Cached Data" button with confirmation `AlertDialog`.
- **About:** App version and database version metadata.
- **Developer Diagnostics:** Navigation row linking to `DeveloperDiagnosticsScreen`.
- *(Auto-sync and high-res image download switches are excluded)*.
- **Bottom Bar:** **Hidden**.

#### Screen 13: Developer Diagnostics (`DeveloperDiagnosticsScreen` — Read-Only & Safe)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Developer Diagnostics", Share icon).
- **Debug Banner:** Pink/red warning banner ("INTERNAL DEBUG BUILD ONLY").
- **Telemetry Section:**
  - `DiagnosticMetricCard`: Schema version (Room v2.6.1, WAL mode, integrity check passed).
  - Memory metric: Catalog entities count, heap allocation progress bar.
- **Safe Simulation Controls:**
  - "Simulate Offline Mode" switch: Toggles application-level network bypass interceptor.
  - "Sync Now" button: Triggers category-specific fetch from DummyJSON.
  - "Reset Demo Data" button: Protected by confirmation `AlertDialog` before restoring tables from `seed_products.json`.
- **Entity Inspector:** `ReadOnlyEntityInspector` showing real-time live Room table counts:
  - `UserEntity`: 1 Active Session
  - `ProductEntity`: 24–30 Cached Items
  - `CartEntity`: Active Cart Items
  - `OrderEntity`: Archived Invoices
- *(SQL query logcat terminal is excluded)*.
- **Bottom Bar:** **Hidden**.

---

### 4.3 Pre-Auth & Auth Screens (BottomBar Hidden)

#### Screen 14: Onboarding (`OnboardingScreen`)
- **Top Bar:** Minimal top bar with "Skip" action on right (back, share, profile stripped).
- **Pager:** 3-step feature card showcase with animated dot pager.
- **CTA:** `ShopSmartPrimaryButton` ("Continue ->") and "Already have an account? Sign In" link.
- **Bottom Bar:** **Hidden**.

#### Screen 15: Login (`LoginScreen`)
- **Top Bar:** Back arrow, "Room DB Offline Ready" status pill.
- **Form:** Email/username field, password field with visibility toggle, "Remember session" checkbox, "Forgot Password?" link.
- **Security:** Evaluates input in memory; saves session to DataStore. No plaintext password storage.
- **Buttons:** `ShopSmartPrimaryButton` ("Sign In ->") and `ShopSmartTonalButton` ("Continue as Guest").
- **Bottom Bar:** **Hidden**.

#### Screen 16: Registration (`RegistrationScreen`)
- **Top Bar:** `ShopSmartDetailTopAppBar` (Back arrow, Title: "Create Account").
- **Form:** First/Last Name, Email, Username, Password with `PasswordStrengthMeter` (8+ chars, 1 number, 1 symbol), Confirm Password, and Terms checkbox.
- **Security:** Evaluates input in memory; saves session to DataStore. No plaintext password storage.
- **CTA:** `ShopSmartPrimaryButton` ("Create Account ->") and "Already have an account? Sign In" link.
- **Bottom Bar:** **Hidden**.

---
*End of Refined UI Component Mapping.*
