package com.rgi.shopsmart.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.rgi.shopsmart.core.designsystem.component.BottomBarDestination
import com.rgi.shopsmart.core.designsystem.component.ShopSmartNavigationBar
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.OrderRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import com.rgi.shopsmart.feature.auth.LoginScreen
import com.rgi.shopsmart.feature.auth.RegistrationScreen
import com.rgi.shopsmart.feature.categories.CategoriesScreen
import com.rgi.shopsmart.feature.cart.CartScreen
import com.rgi.shopsmart.feature.wishlist.WishlistScreen
import com.rgi.shopsmart.feature.diagnostics.DeveloperDiagnosticsScreen
import com.rgi.shopsmart.feature.home.HomeScreen
import com.rgi.shopsmart.feature.onboarding.OnboardingScreen
import com.rgi.shopsmart.feature.orders.OrderConfirmationScreen
import com.rgi.shopsmart.feature.orders.OrderHistoryScreen
import com.rgi.shopsmart.feature.checkout.CheckoutScreen
import com.rgi.shopsmart.feature.product.ProductDetailsScreen
import com.rgi.shopsmart.feature.product.ProductListingScreen
import com.rgi.shopsmart.feature.profile.ProfileScreen
import com.rgi.shopsmart.feature.search.SearchScreen
import com.rgi.shopsmart.feature.settings.SettingsScreen

@Composable
fun ShopSmartAppNavHost(
    navController: NavHostController,
    startDestination: String,
    cartRepository: CartRepository,
    wishlistRepository: WishlistRepository,
    orderRepository: OrderRepository,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val cartCount by cartRepository.getCartItemCount().collectAsState(initial = 0)
    val wishlistCount by wishlistRepository.getWishlistItemCount().collectAsState(initial = 0)

    val shouldShowBottomBar = Destinations.isTopLevelRoute(currentRoute)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        // Each destination owns its own Scaffold and applies the status-bar inset.
        // Applying it here as well shifts destination app bars down a second time.
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        bottomBar = {
            if (shouldShowBottomBar) {
                ShopSmartNavigationBar(
                    currentRoute = currentRoute,
                    onNavigateToDestination = { destination ->
                        if (currentRoute != destination.route) {
                            navController.navigate(destination.route) {
                                popUpTo(Destinations.HOME) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    cartItemCount = cartCount,
                    wishlistItemCount = wishlistCount
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destinations.ONBOARDING) {
                OnboardingScreen(
                    onNavigateToLogin = {
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(Destinations.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Destinations.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Destinations.REGISTRATION)
                    }
                )
            }

            composable(Destinations.REGISTRATION) {
                RegistrationScreen(
                    onRegisterSuccess = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Destinations.HOME) {
                HomeScreen(
                    onNavigateToProduct = { productId ->
                        navController.navigate(Destinations.productDetails(productId))
                    },
                    onNavigateToCategory = { catName, catSlug ->
                        navController.navigate(Destinations.productListing(catName, catSlug))
                    },
                    onNavigateToSearch = {
                        navController.navigate(Destinations.SEARCH)
                    },
                    onNavigateToProfile = {
                        navController.navigate(Destinations.PROFILE)
                    }
                )
            }

            composable(Destinations.CATEGORIES) {
                CategoriesScreen(
                    onCategoryClick = { catName, catSlug ->
                        navController.navigate(Destinations.productListing(catName, catSlug))
                    }
                )
            }

            composable(Destinations.WISHLIST) {
                WishlistScreen(
                    onNavigateToProduct = { productId ->
                        navController.navigate(Destinations.productDetails(productId))
                    },
                    onNavigateToHome = {
                        navController.navigate(Destinations.HOME)
                    }
                )
            }

            composable(Destinations.CART) {
                CartScreen(
                    onNavigateToProduct = { productId ->
                        navController.navigate(Destinations.productDetails(productId))
                    },
                    onNavigateToHome = {
                        navController.navigate(Destinations.HOME)
                    },
                    onNavigateToCheckout = {
                        navController.navigate(Destinations.CHECKOUT)
                    }
                )
            }

            composable(Destinations.PROFILE) {
                ProfileScreen(
                    onNavigateToOrders = {
                        navController.navigate(Destinations.ORDER_HISTORY)
                    },
                    onNavigateToSettings = {
                        navController.navigate(Destinations.SETTINGS)
                    },
                    onNavigateToDiagnostics = {
                        navController.navigate(Destinations.DEVELOPER_DIAGNOSTICS)
                    },
                    onSignedOut = {
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Destinations.PRODUCT_LISTING,
                arguments = listOf(
                    navArgument("categoryName") { type = NavType.StringType },
                    navArgument("categorySlug") { type = NavType.StringType }
                )
            ) {
                ProductListingScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToProduct = { productId ->
                        navController.navigate(Destinations.productDetails(productId))
                    }
                )
            }

            composable(
                route = Destinations.PRODUCT_DETAILS,
                arguments = listOf(
                    navArgument("productId") { type = NavType.StringType }
                )
            ) {
                ProductDetailsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCart = { navController.navigate(Destinations.CART) }
                )
            }

            composable(Destinations.SEARCH) {
                SearchScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToProduct = { productId ->
                        navController.navigate(Destinations.productDetails(productId))
                    }
                )
            }

            composable(Destinations.CHECKOUT) {
                CheckoutScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOrderPlaced = { orderId ->
                        navController.navigate(Destinations.orderConfirmation(orderId)) {
                            popUpTo(Destinations.CART) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Destinations.ORDER_CONFIRMATION,
                arguments = listOf(
                    navArgument("orderId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderConfirmationScreen(
                    orderId = orderId,
                    onNavigateToHome = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.HOME) { inclusive = true }
                        }
                    },
                    onNavigateToOrderHistory = {
                        navController.navigate(Destinations.ORDER_HISTORY) {
                            popUpTo(Destinations.HOME)
                        }
                    },
                    orderRepository = orderRepository
                )
            }

            composable(Destinations.ORDER_HISTORY) {
                OrderHistoryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToHome = {
                        navController.navigate(Destinations.HOME)
                    }
                )
            }

            composable(Destinations.SETTINGS) {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDiagnostics = {
                        navController.navigate(Destinations.DEVELOPER_DIAGNOSTICS)
                    }
                )
            }

            composable(Destinations.DEVELOPER_DIAGNOSTICS) {
                DeveloperDiagnosticsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
