---
name: ShopSmart Native M3
colors:
  surface: '#fef7ff'
  surface-dim: '#ded8df'
  surface-bright: '#fef7ff'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f8f2f9'
  surface-container: '#f2ecf3'
  surface-container-high: '#ece6ed'
  surface-container-highest: '#e6e1e8'
  on-surface: '#1d1b20'
  on-surface-variant: '#494551'
  inverse-surface: '#322f35'
  inverse-on-surface: '#f5eff6'
  outline: '#7a7582'
  outline-variant: '#cbc4d2'
  surface-tint: '#6750a4'
  primary: '#4f378a'
  on-primary: '#ffffff'
  primary-container: '#6750a4'
  on-primary-container: '#e0d2ff'
  inverse-primary: '#cfbcff'
  secondary: '#016a60'
  on-secondary: '#ffffff'
  secondary-container: '#9ff2e4'
  on-secondary-container: '#117166'
  tertiary: '#633b48'
  on-tertiary: '#ffffff'
  tertiary-container: '#7d5260'
  on-tertiary-container: '#ffcbda'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#e9ddff'
  primary-fixed-dim: '#cfbcff'
  on-primary-fixed: '#22005d'
  on-primary-fixed-variant: '#4f378a'
  secondary-fixed: '#9ff2e4'
  secondary-fixed-dim: '#84d5c8'
  on-secondary-fixed: '#00201c'
  on-secondary-fixed-variant: '#005048'
  tertiary-fixed: '#ffd9e3'
  tertiary-fixed-dim: '#eeb8c8'
  on-tertiary-fixed: '#31111d'
  on-tertiary-fixed-variant: '#633b48'
  background: '#fef7ff'
  on-background: '#1d1b20'
  surface-variant: '#e6e1e8'
typography:
  display-lg:
    fontFamily: Roboto Flex
    fontSize: 57px
    fontWeight: '400'
    lineHeight: 64px
    letterSpacing: -0.25px
  display-md:
    fontFamily: Roboto Flex
    fontSize: 45px
    fontWeight: '400'
    lineHeight: 52px
    letterSpacing: 0px
  display-sm:
    fontFamily: Roboto Flex
    fontSize: 36px
    fontWeight: '400'
    lineHeight: 44px
    letterSpacing: 0px
  headline-lg:
    fontFamily: Roboto Flex
    fontSize: 32px
    fontWeight: '400'
    lineHeight: 40px
    letterSpacing: 0px
  headline-md:
    fontFamily: Roboto Flex
    fontSize: 28px
    fontWeight: '400'
    lineHeight: 36px
    letterSpacing: 0px
  headline-sm:
    fontFamily: Roboto Flex
    fontSize: 24px
    fontWeight: '400'
    lineHeight: 32px
    letterSpacing: 0px
  title-lg:
    fontFamily: Roboto Flex
    fontSize: 22px
    fontWeight: '500'
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: Roboto Flex
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
    letterSpacing: 0.15px
  title-sm:
    fontFamily: Roboto Flex
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.1px
  body-lg:
    fontFamily: Roboto Flex
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
    letterSpacing: 0.5px
  body-md:
    fontFamily: Roboto Flex
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
    letterSpacing: 0.25px
  body-sm:
    fontFamily: Roboto Flex
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
    letterSpacing: 0.4px
  label-lg:
    fontFamily: Roboto Flex
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: Roboto Flex
    fontSize: 12px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.5px
  label-sm:
    fontFamily: Roboto Flex
    fontSize: 11px
    fontWeight: '500'
    lineHeight: 16px
    letterSpacing: 0.5px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system delivers an authentic Material Design 3 e-commerce experience for Android, tailored specifically for Jetpack Compose architecture. The interface projects reliability, high utility, and seamless transactional fluidity. Designed for mobile shoppers seeking efficient discovery and frictionless checkout, the aesthetic aligns with pure Android design language: expressive tonal layering, tactile feedback, fluid dynamic hierarchy, and precise status communication (including robust offline shopping and connectivity states).

The style embraces modern Material 3 corporate/utility design: dynamic color containers, prominent typography scale, standard tactile corner treatments, and disciplined spatial rhythm.

## Colors

The palette establishes standard Material Design 3 token roles for both Light and Dark themes, supporting semantic state mapping across Jetpack Compose `MaterialTheme.colorScheme`.

### Color Roles & Semantics

- **Primary (`#6750A4` Light / `#D0BCFF` Dark):** The dominant action color across high-emphasis interaction targets such as checkout triggers, active navigation items, and branded hero badges.
- **Primary Container (`#EADDFF` Light / `#4F378B` Dark) & On Primary Container (`#21005D` Light):** Lower-contrast fills for active toggle states, quantity adjustments, and highlighted promotions.
- **Secondary (`#006A60` Light) & Container (`#9EF2E5` Light):** Complementary teal tone utilized for search filters, promotional chips, and verified-purchase indicators.
- **Tertiary (`#7D5260` Light):** Accent tone reserved for wishlist bookmarks, contextual flash sales, and discretionary retail alerts.
- **Background & Surface (`#FFFBFE` Light / `#141218` & `#211F26` Dark):** Base canvas and container planes for feeds and product detail cards.
- **Surface Variant (`#E7E0EC` Light / `#49454F` Dark) & Outline (`#79747E` Light / `#938F99` Dark):** Subtle boundaries, card dividers, disabled states, and text field enclosures.
- **Feedback:** Error (`#B3261E`), Success (`#2E7D32`), along with dynamic offline indicators rendered through Surface Variant and Outline pairings to denote local cache states.

## Typography

The type system implements the complete Material 3 type scale rendered using `Roboto Flex`. 

- **Display & Headline:** Used for featured seasonal campaign splash screens, collection headings, and product catalogue titles. On compact screens, display styles are reserved solely for empty states and onboarding banners.
- **Title:** Primary structural headings for product detail cards, cart summaries, modal headers, and app bar screens.
- **Body:** Product descriptions, transactional line items, legal terms, and seller review blocks.
- **Label:** Interactive components including buttons, category chips, navigation rail/bar indicators, price tags, and cart count badges.

## Layout & Spacing

The layout is grounded in the native Android 8dp baseline grid (`0.5rem`), transitioning to half-steps of 4dp (`0.25rem`) for compact badge alignments and internal icon-to-label spacing.

- **Mobile (Compact, &lt;600dp):** Fluid grid using 4 columns, 16dp margins (`margin`), and 16dp gutters (`gutter`). Catalog grids default to 2 columns of product cards.
- **Foldables & Tablets (Medium/Expanded, 600dp–840dp+):** Expands to 8 or 12 columns with 24dp margins and 16dp gutters, reflowing standard catalog cards into responsive adaptive grids alongside a persistent Navigation Rail.
- **Component Padding Scale:**
  - `space-xs` (4dp): Gap between status icons and text inside badges.
  - `space-sm` (8dp): Vertical padding inside input fields, chip element margins, and icon button tap targets.
  - `space-md` (16dp): Standard internal container padding for cards, bottom sheet panels, and list items.
  - `space-lg` (24dp): Vertical rhythm between catalog sections.
  - `space-xl` (32dp): Screen level dividers and empty-cart states.

## Elevation & Depth

Visual hierarchy adheres directly to Material 3 tonal elevation and physical shadow casting:

- **Level 0 (Flat):** 0dp elevation. Base application background (`#FFFBFE` / `#141218`) and outline cards.
- **Level 1 (Card Default / Inactive State):** 1dp elevation accompanied by a subtle ambient shadow (`rgba(0, 0, 0, 0.08)` with a 3dp blur and 1dp y-offset). Used for standard product tiles and search inputs.
- **Level 2 (Hovered / Scrolled Surface):** 3dp elevation. Applied to App Bars when a catalog list scrolls underneath, and elevated list items.
- **Level 3 (Floating Action & Drawers):** 6dp elevation. Applied to Floating Action Buttons (Cart FAB) and Navigation Drawers, cast with a warm shadow tint keyed to `#1D1B20`.
- **Level 4 & 5 (Dialogs & Pickers):** 8dp to 12dp elevation for checkout sheets, filter modal sheets, and system alerts.

In Dark Theme, elevation is communicated predominantly through lighter tonal surface overlays (`Surface Container` tiers) in alignment with native Compose `Surface` behaviors rather than hard drop shadows.

## Shapes

The design system incorporates M3 geometric hierarchy spanning soft structural rectangles to full circular pills:

- **Elevated Cards & Containers:** Standardized at 12dp (`rounded` / 0.75rem) to 20dp (`rounded-lg` / 1.25rem) corner radii to give catalog products a tactile, framed presence. Bottom sheets use 28dp top corners.
- **Interactive Pills:** Full pill rounding (`RoundedCornerShape(percent = 50)` / 9999px) is applied strictly to primary interactive elements: Action Buttons, Filter Chips, Assist Chips, and Floating Search Bars.
- **Input Fields:** Text fields adopt a 12dp top-corner radius for filled styles or a consistent 12dp all-around radius for outlined styles.
- **Badges & Counters:** Pill-shaped capsules for category counts, stock notifications, and discount flags.

## Components

### Buttons
- **Filled Button (Primary CTA):** Pill-shaped, Primary background with On Primary label. Minimum height 40dp (48dp touch target). Used for "Add to Cart" and "Proceed to Checkout".
- **Tonal Button:** Pill-shaped, Primary Container background with On Primary Container text. Used for secondary inline actions (e.g., "Save for Later").
- **Outlined Button:** Pill-shaped, 1dp Outline border, transparent background. Used for category navigation and secondary dismiss actions.

### Chips & Filters
- **Filter & Assist Chips:** 32dp height, fully rounded pill. Unselected: transparent with Outline border and On Surface Variant text. Selected: Secondary Container background with Secondary text and checkmark icon (`space-xs` gap).

### Product Cards
- **Elevated Card:** 16dp rounded corner radius, Surface Container Low background, Level 1 tonal elevation. Contains 1:1 aspect ratio product image, Title Medium headline, dynamic price label, and pill-shaped tertiary tag.
- **Outlined Card:** 12dp corner radius, Surface background, 1dp Outline Variant stroke. Used for secondary recommendations and cross-sells.

### Input Fields
- **M3 Outlined TextField:** 12dp rounded corners, Outline color resting border, Primary color active border (2dp). Error state shifts border to Error (`#B3261E`) with body-sm supporting text.

### Selection Controls
- **Checkbox & Radio:** 20dp dimensions with a 48dp accessible touch target. Active state filled with Primary, check/dot in On Primary.

### Offline Badge & Connectivity State
- **Offline Indicator Banner:** Surface Variant fill with On Surface Variant typography, paired with a small 16dp Cloud-Off icon and an Outline border.
- **Product Cache Pill:** Body-sm badge styled in Secondary Container with Secondary text reading "Cached Price", signaling network unavailability without disabling local checkout queueing.