package com.rgi.shopsmart.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class UserSession(
    val isLoggedIn: Boolean = false,
    val email: String = "shopper@shopsmart.demo",
    val displayName: String = "Demo Shopper",
    val tier: String = "Silver Member",
    val isGuest: Boolean = false
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_USER_TIER = stringPreferencesKey("user_tier")
        private val KEY_IS_GUEST = booleanPreferencesKey("is_guest")
        private val KEY_ENCRYPTED_ACCESS_TOKEN = stringPreferencesKey("encrypted_access_token")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_RECENT_SEARCHES = stringSetPreferencesKey("recent_searches")
    }

    val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    val userSession: Flow<UserSession> = dataStore.data.map { preferences ->
        UserSession(
            isLoggedIn = preferences[KEY_IS_LOGGED_IN] ?: false,
            email = preferences[KEY_USER_EMAIL] ?: "shopper@shopsmart.demo",
            displayName = preferences[KEY_DISPLAY_NAME] ?: "Demo Shopper",
            tier = preferences[KEY_USER_TIER] ?: "Silver Member",
            isGuest = preferences[KEY_IS_GUEST] ?: false
        )
    }

    suspend fun saveSession(
        email: String,
        displayName: String,
        isGuest: Boolean = false,
        accessToken: String? = null
    ) {
        val encryptedToken = accessToken?.let(SessionTokenCipher::encrypt)
        dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences[KEY_USER_EMAIL] = email
            preferences[KEY_DISPLAY_NAME] = displayName
            preferences[KEY_USER_TIER] = if (isGuest) "Guest Shopper" else "Silver Member"
            preferences[KEY_IS_GUEST] = isGuest
            if (encryptedToken == null) preferences.remove(KEY_ENCRYPTED_ACCESS_TOKEN)
            else preferences[KEY_ENCRYPTED_ACCESS_TOKEN] = encryptedToken
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences[KEY_USER_EMAIL] = "shopper@shopsmart.demo"
            preferences[KEY_DISPLAY_NAME] = "Demo Shopper"
            preferences[KEY_USER_TIER] = "Silver Member"
            preferences[KEY_IS_GUEST] = false
            preferences.remove(KEY_ENCRYPTED_ACCESS_TOKEN)
        }
    }

    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        val modeStr = preferences[KEY_THEME_MODE] ?: ThemeMode.SYSTEM.name
        try {
            ThemeMode.valueOf(modeStr)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.name
        }
    }

    val recentSearches: Flow<List<String>> = dataStore.data.map { preferences ->
        preferences[KEY_RECENT_SEARCHES]?.toList() ?: emptyList()
    }

    suspend fun addRecentSearch(query: String) {
        if (query.isBlank()) return
        dataStore.edit { preferences ->
            val current = preferences[KEY_RECENT_SEARCHES]?.toMutableSet() ?: mutableSetOf()
            current.remove(query.trim())
            val updated = (listOf(query.trim()) + current).take(8).toSet()
            preferences[KEY_RECENT_SEARCHES] = updated
        }
    }

    suspend fun clearRecentSearches() {
        dataStore.edit { preferences ->
            preferences.remove(KEY_RECENT_SEARCHES)
        }
    }
}
