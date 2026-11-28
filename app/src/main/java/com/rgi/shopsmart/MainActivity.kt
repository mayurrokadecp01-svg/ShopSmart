package com.rgi.shopsmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.rgi.shopsmart.core.data.seed.SeedDataLoader
import com.rgi.shopsmart.core.datastore.ThemeMode
import com.rgi.shopsmart.core.datastore.UserPreferencesRepository
import com.rgi.shopsmart.core.designsystem.theme.ShopSmartTheme
import com.rgi.shopsmart.core.navigation.Destinations
import com.rgi.shopsmart.core.navigation.ShopSmartAppNavHost
import com.rgi.shopsmart.domain.repository.CartRepository
import com.rgi.shopsmart.domain.repository.OrderRepository
import com.rgi.shopsmart.domain.repository.WishlistRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var cartRepository: CartRepository

    @Inject
    lateinit var wishlistRepository: WishlistRepository

    @Inject
    lateinit var orderRepository: OrderRepository

    @Inject
    lateinit var seedDataLoader: SeedDataLoader

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            seedDataLoader.seedIfNeeded()
        }

        // Determine start destination
        val startDestination = runBlocking {
            val isOnboardingDone = userPreferencesRepository.isOnboardingCompleted.first()
            val session = userPreferencesRepository.userSession.first()
            when {
                !isOnboardingDone -> Destinations.ONBOARDING
                !session.isLoggedIn -> Destinations.LOGIN
                else -> Destinations.HOME
            }
        }

        setContent {
            val themeMode by userPreferencesRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            ShopSmartTheme(darkTheme = isDark) {
                val navController = rememberNavController()
                ShopSmartAppNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    cartRepository = cartRepository,
                    wishlistRepository = wishlistRepository,
                    orderRepository = orderRepository
                )
            }
        }
    }
}
