# ShopSmart Android – Comprehensive Navigation Plan (Refined)

**Document Status:** Proposed – Pending Owner Approval  
**Author:** Senior Android Architect & Technical Lead  
**Date:** November 16, 2026  
**Target Application:** ShopSmart (Native Android Jetpack Compose)  
**Package Namespace:** `com.rgi.shopsmart.navigation`

---

## 1. Overview & Navigation Architecture

ShopSmart implements a robust, type-safe navigation system built on **Jetpack Navigation Compose**. The architecture coordinates top-level tabbed navigation, nested feature subgraphs, and modal/stack destinations.

### Key Architectural Tenets
1. **Type-Safe Route Contracts:** All destinations and route arguments are modeled using Kotlin `@Serializable` objects/classes or sealed class hierarchies.
2. **Top-Level Tab Preservation:** The 5 top-level destinations (Home, Categories, Wishlist, Cart, Profile) preserve their backstack state when switching tabs using `popUpTo(navController.graph.findStartDestination().id) { saveState = true }` and `restoreState = true`.
3. **Dynamic BottomBar Visibility:** The Bottom Navigation Bar is displayed **exclusively on the 5 primary root tab screens**. Pushing any secondary destination (Product Listing, Product Details, Search, Checkout, Order Confirmation, Order History, Settings, Developer Diagnostics, or Auth) hides the bottom bar.
4. **Single-Activity Architecture:** The entire UI runs within `MainActivity`, swapping Compose destinations inside a centralized `ShopSmartNavHost`.

---

## 2. Global Navigation Hierarchy

```
                            ┌─────────────────────────────────┐
                            │        ShopSmartApp /           │
                            │       MainActivity Root         │
                            └────────────────┬────────────────┘
                                             │
                                     RootNavHost
                                             │
                    ┌────────────────────────┴────────────────────────┐
                    │                                                 │
            ┌───────▼────────┐                                ┌───────▼────────┐
            │  AuthNavGraph  │                                │  MainNavGraph  │
            │ (BottomBar NO) │                                │(5 Primary Tabs)│
            └───────┬────────┘                                └───────┬────────┘
                    │                                                 │
      ┌─────────────┼─────────────┐               ┌───────────────────┼───────────────────┐
      │             │             │               │                   │                   │
┌─────▼──────┐┌─────▼──────┐┌─────▼───────┐ ┌─────▼──────┐     ┌──────▼──────┐     ┌──────▼──────┐
│ Onboarding ││   Login    ││Registration │ │  Home Tab  │ ... │  Cart Tab   │ ... │ Profile Tab │
└────────────┘└────────────┘└─────────────┘ └─────┬──────┘     └──────┬──────┘     └──────┬──────┘
                                                  │                   │                   │
                                   ┌──────────────┴──────────────┐    │                   │
                                   │  SECONDARY STACK DESTINATIONS │    │                   │
                                   │   (BottomBar Hidden / Null) │    │                   │
                                   └──────────────┬──────────────┘    │                   │
                                                  │                   │                   │
                    ┌─────────────────────────────┼───────────────────┼───────────────────┘
                    │                             │                   │
             ┌──────▼──────┐               ┌──────▼──────┐     ┌──────▼──────┐
             │   Product   │               │  Checkout   │     │  Settings   │
             │   Listing   │               └──────┬──────┘     └──────┬──────┘
             └──────┬──────┘                      │                   │
                    │                      ┌──────▼──────┐     ┌──────▼──────┐
             ┌──────▼──────┐               │    Order    │     │  Developer  │
             │   Product   │               │Confirmation │     │ Diagnostics │
             │   Details   │               └──────┬──────┘     └─────────────┘
             └─────────────┘                      │
                    │                      ┌──────▼──────┐
             ┌──────▼──────┐               │    Order    │
             │   Product   │               │   History   │
             │   Search    │               └─────────────┘
             └─────────────┘
```

---

## 3. Destination Contracts & Route Schema

```kotlin
package com.rgi.shopsmart.navigation

import kotlinx.serialization.Serializable

/**
 * Primary top-level destinations hosting the 5 tabs of the Bottom Navigation Bar.
 */
enum class TopLevelDestination(
    val route: String,
    val selectedIcon: String,
    val unselectedIcon: String,
    val label: String
) {
    HOME("home_route", "home", "home", "Home"),
    CATEGORIES("categories_route", "category", "category", "Categories"),
    WISHLIST("wishlist_route", "favorite", "favorite_border", "Wishlist"),
    CART("cart_route", "shopping_cart", "shopping_cart", "Cart"),
    PROFILE("profile_route", "account_circle", "account_circle", "Profile")
}

/**
 * Type-safe route definitions for all primary and secondary screens.
 */
sealed interface ScreenRoute {
    // -------------------------------------------------------------
    // Pre-Auth & Auth Graph (BottomBar Hidden)
    // -------------------------------------------------------------
    @Serializable data object Onboarding : ScreenRoute
    @Serializable data object Login : ScreenRoute
    @Serializable data object Registration : ScreenRoute

    // -------------------------------------------------------------
    // Primary Tab Destinations (BottomBar Visible)
    // -------------------------------------------------------------
    @Serializable data object Home : ScreenRoute
    @Serializable data object Categories : ScreenRoute
    @Serializable data object Wishlist : ScreenRoute
    @Serializable data object Cart : ScreenRoute
    @Serializable data object Profile : ScreenRoute

    // -------------------------------------------------------------
    // Secondary Stack Destinations (BottomBar Hidden)
    // -------------------------------------------------------------
    @Serializable data class ProductListing(
        val categoryId: Long? = null,
        val categoryName: String? = null,
        val query: String? = null
    ) : ScreenRoute

    @Serializable data class ProductDetails(
        val productId: Long
    ) : ScreenRoute

    @Serializable data class Search(
        val initialQuery: String? = null
    ) : ScreenRoute

    @Serializable data object Checkout : ScreenRoute

    @Serializable data class OrderConfirmation(
        val orderId: String
    ) : ScreenRoute

    @Serializable data object OrderHistory : ScreenRoute

    @Serializable data object Settings : ScreenRoute

    @Serializable data object DeveloperDiagnostics : ScreenRoute
}
```

---

## 4. Primary vs. Secondary Destinations Matrix

| Destination | Classification | BottomBar Visible? | Top App Bar Type | Back Navigation Behavior |
|---|---|---|---|---|
| `HomeScreen` | **Primary Tab** | **Yes** | `ShopSmartMainTopAppBar` (Logo + Sync + Search + Profile) | System Back (Exit application) |
| `CategoriesScreen` | **Primary Tab** | **Yes** | `ShopSmartMainTopAppBar` (Title + Search + Profile) | Switches to Home Tab |
| `WishlistScreen` | **Primary Tab** | **Yes** | `ShopSmartMainTopAppBar` (Title + Sort + Profile) | Switches to Home Tab |
| `CartScreen` | **Primary Tab** | **Yes** | `ShopSmartMainTopAppBar` (Title + Clear All) | Switches to Home Tab |
| `ProfileScreen` | **Primary Tab** | **Yes** | `ShopSmartMainTopAppBar` (Title + Settings Gear) | Switches to Home Tab |
| `ProductListingScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title + Share + Filter) | Pops back to originating tab |
| `ProductDetailsScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title + Share) | Pops back to originating screen |
| `SearchScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Search Input) | Pops back to originating screen |
| `CheckoutScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title) | Pops back to Cart |
| `OrderConfirmationScreen` | **Secondary Stack** | **No** | Minimal Header / Checkmark | Pops backstack to Home root |
| `OrderHistoryScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title) | Pops back to originating screen |
| `SettingsScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title) | Pops back to Profile |
| `DeveloperDiagnosticsScreen` | **Secondary Stack** | **No** | `ShopSmartDetailTopAppBar` (Back + Title + Share) | Pops back to originating screen |
| `OnboardingScreen` | **Pre-Auth** | **No** | Minimal TopBar (Skip action on right) | System Back (Exit application) |
| `LoginScreen` | **Auth** | **No** | Minimal TopBar (Back arrow + Offline pill) | System Back (Exit application) |
| `RegistrationScreen` | **Auth** | **No** | `ShopSmartDetailTopAppBar` (Back arrow + Title) | Pops back to Login |

---

## 5. Detailed User Journeys & State Transitions

### 5.1 Onboarding & Authentication Flow

```mermaid
flowchart TD
    AppLaunch([App Launch]) --> CheckSession{Has Completed Onboarding?}
    CheckSession -- No --> OnboardingScreen["OnboardingScreen<br/>(3-step pager)"]
    CheckSession -- Yes --> CheckAuth{Is User Logged In?}

    CheckAuth -- Yes --> HomeScreen["HomeScreen<br/>(Home Tab)"]
    CheckAuth -- No / Guest Expired --> LoginScreen["LoginScreen<br/>(Welcome Back)"]

    OnboardingScreen -- "Continue (End of Pager)" --> LoginScreen
    OnboardingScreen -- "Skip Button" --> LoginScreen
    OnboardingScreen -- "Sign In Link" --> LoginScreen

    LoginScreen -- "Sign In CTA" --> HomeScreen
    LoginScreen -- "Continue as Guest" --> HomeScreen
    LoginScreen -- "Create Account Link" --> RegistrationScreen["RegistrationScreen<br/>(Create Account)"]

    RegistrationScreen -- "Create Account CTA" --> HomeScreen
    RegistrationScreen -- "Back Arrow" --> LoginScreen
    RegistrationScreen -- "Already Have Account" --> LoginScreen
```

---

### 5.2 Catalogue Discovery & Search Flow

```mermaid
flowchart TD
    HomeScreen["HomeScreen<br/>(Primary Tab 1)"] -->|Tap Search Bar| SearchScreen["SearchScreen<br/>(Secondary - BottomBar Hidden)"]
    HomeScreen -->|Tap Category Chip| ProductListingScreen["ProductListingScreen<br/>(Secondary - BottomBar Hidden)"]
    HomeScreen -->|Tap 'View All'| CategoriesScreen["CategoriesScreen<br/>(Primary Tab 2)"]
    HomeScreen -->|Tap Product Card| ProductDetailsScreen["ProductDetailsScreen<br/>(Secondary - BottomBar Hidden)"]
    HomeScreen -->|Tap Offline Banner| DeveloperDiagnosticsScreen["DeveloperDiagnosticsScreen<br/>(Secondary - BottomBar Hidden)"]

    CategoriesScreen -->|Tap Category Card| ProductListingScreen
    CategoriesScreen -->|Tap Search Bar| SearchScreen

    SearchScreen -->|Tap Result Card| ProductDetailsScreen
    SearchScreen -->|Tap Recent Chip| ProductListingScreen
    SearchScreen -->|Back Arrow| PopReturn([Return to Origin])

    ProductListingScreen -->|Tap Product Card| ProductDetailsScreen
    ProductListingScreen -->|Back Arrow| PopReturn

    ProductDetailsScreen -->|Back Arrow| PopReturn
    ProductDetailsScreen -->|Tap 'Add to Cart'| ProductDetailsScreen
```

---

### 5.3 Transactional Flow (Wishlist, Cart, Checkout, Confirmation, Order History)

```mermaid
flowchart TD
    ProductDetailsScreen["ProductDetailsScreen"] -->|Tap Wishlist Heart| ProductDetailsScreen
    ProductDetailsScreen -->|Tap 'Add to Cart'| CartBadgeUpdate([Cart Badge + 1])

    WishlistScreen["WishlistScreen<br/>(Primary Tab 3)"] -->|Tap 'Move to Cart'| CartBadgeUpdate
    WishlistScreen -->|Tap 'Add All to Cart'| CartScreen["CartScreen<br/>(Primary Tab 4)"]

    CartScreen -->|Tap 'Proceed to Checkout'| CheckoutScreen["CheckoutScreen<br/>(Secondary - BottomBar Hidden)"]
    CheckoutScreen -->|Back Arrow| CartScreen
    CheckoutScreen -->|Tap 'Place Demo Order'| OrderConfirmationScreen["OrderConfirmationScreen<br/>(Secondary - BottomBar Hidden)"]

    OrderConfirmationScreen -->|'Continue Shopping'| HomeScreen["HomeScreen<br/>(Pops backstack to Home)"]
    OrderConfirmationScreen -->|'Back to Home'| HomeScreen
    OrderConfirmationScreen -->|'View Order History'| OrderHistoryScreen["OrderHistoryScreen<br/>(Secondary - BottomBar Hidden)"]
    OrderHistoryScreen -->|Back Arrow| ProfileScreen["ProfileScreen<br/>(Primary Tab 5)"]
```

---

### 5.4 Profile, Settings & Developer Diagnostics Flow

```mermaid
flowchart TD
    ProfileScreen["ProfileScreen<br/>(Primary Tab 5)"] -->|Tap 'Order History'| OrderHistoryScreen["OrderHistoryScreen<br/>(Secondary - BottomBar Hidden)"]
    ProfileScreen -->|Tap 'App Settings'| SettingsScreen["SettingsScreen<br/>(Secondary - BottomBar Hidden)"]
    ProfileScreen -->|Tap 'Offline Catalogs'| DeveloperDiagnosticsScreen["DeveloperDiagnosticsScreen<br/>(Secondary - BottomBar Hidden)"]
    ProfileScreen -->|Tap 'Sign Out'| LoginScreen["LoginScreen<br/>(Clear Session)"]

    SettingsScreen -->|Tap 'Developer Diagnostics'| DeveloperDiagnosticsScreen
    SettingsScreen -->|Back Arrow| ProfileScreen

    DeveloperDiagnosticsScreen -->|Back Arrow| PopReturn([Return to Origin])
```

---

## 6. Bottom Navigation Bar Visibility Logic

```kotlin
/**
 * Evaluates whether the bottom navigation bar should be visible based on destination.
 */
@Composable
fun shouldShowBottomBar(currentDestinationRoute: String?): Boolean {
    return when (currentDestinationRoute) {
        TopLevelDestination.HOME.route,
        TopLevelDestination.CATEGORIES.route,
        TopLevelDestination.WISHLIST.route,
        TopLevelDestination.CART.route,
        TopLevelDestination.PROFILE.route -> true
        else -> false // All secondary and auth destinations hide the bottom bar
    }
}
```

---

## 7. Deep Linking Schema

| Deep Link Pattern | Target Destination | Query / Path Parameters |
|---|---|---|
| `shopsmart://product/{productId}` | `ProductDetailsScreen` | `productId` (Long) |
| `shopsmart://category/{categoryId}` | `ProductListingScreen` | `categoryId` (Long) |
| `shopsmart://search?q={query}` | `SearchScreen` | `query` (String) |
| `shopsmart://cart` | `CartScreen` | None (Opens Cart tab) |
| `shopsmart://order/{orderId}` | `OrderConfirmationScreen` | `orderId` (String) |
| `shopsmart://orders` | `OrderHistoryScreen` | None (Opens Order History) |
| `shopsmart://diagnostics` | `DeveloperDiagnosticsScreen` | None |

---
*End of Refined Navigation Plan.*
