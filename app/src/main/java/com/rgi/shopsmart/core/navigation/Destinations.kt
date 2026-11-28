package com.rgi.shopsmart.core.navigation

object Destinations {
    // Top-level destinations (bottom navigation visible)
    const val HOME = "home_route"
    const val CATEGORIES = "categories_route"
    const val WISHLIST = "wishlist_route"
    const val CART = "cart_route"
    const val PROFILE = "profile_route"

    // Auth & Onboarding destinations
    const val ONBOARDING = "onboarding_route"
    const val LOGIN = "login_route"
    const val REGISTRATION = "registration_route"

    // Catalogue & Detail destinations
    const val PRODUCT_LISTING = "product_listing_route/{categoryName}/{categorySlug}"
    fun productListing(categoryName: String, categorySlug: String): String =
        "product_listing_route/$categoryName/$categorySlug"

    const val PRODUCT_DETAILS = "product_details_route/{productId}"
    fun productDetails(productId: Int): String =
        "product_details_route/$productId"

    const val SEARCH = "search_route"

    // Checkout & Orders destinations
    const val CHECKOUT = "checkout_route"
    const val ORDER_CONFIRMATION = "order_confirmation_route/{orderId}"
    fun orderConfirmation(orderId: String): String =
        "order_confirmation_route/$orderId"

    const val ORDER_HISTORY = "order_history_route"

    // Settings & Diagnostics destinations
    const val SETTINGS = "settings_route"
    const val DEVELOPER_DIAGNOSTICS = "diagnostics_route"

    val TOP_LEVEL_ROUTES = setOf(HOME, CATEGORIES, WISHLIST, CART, PROFILE)

    fun isTopLevelRoute(route: String?): Boolean {
        return route in TOP_LEVEL_ROUTES
    }
}
