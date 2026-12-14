package com.example.labinventory.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lab_inventory_prefs")

data class UserSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: Int? = null,
    val name: String? = null,
    val nim: String? = null,
    val email: String? = null,
    val role: String? = null
) {
    val isLoggedIn: Boolean get() = !accessToken.isNullOrBlank()
    val isAdmin: Boolean get() = role.equals("Admin", ignoreCase = true)
}

class TokenDataStore(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_NIM = stringPreferencesKey("user_nim")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN],
            refreshToken = prefs[KEY_REFRESH_TOKEN],
            userId = prefs[KEY_USER_ID],
            name = prefs[KEY_USER_NAME],
            nim = prefs[KEY_USER_NIM],
            email = prefs[KEY_USER_EMAIL],
            role = prefs[KEY_USER_ROLE]
        )
    }

    suspend fun getAccessToken(): String? = context.dataStore.data.first()[KEY_ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? = context.dataStore.data.first()[KEY_REFRESH_TOKEN]

    suspend fun saveAuthSession(
        accessToken: String,
        refreshToken: String,
        userId: Int,
        name: String,
        nim: String?,
        email: String,
        role: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_NAME] = name
            if (nim != null) prefs[KEY_USER_NIM] = nim else prefs.remove(KEY_USER_NIM)
            prefs[KEY_USER_EMAIL] = email
            prefs[KEY_USER_ROLE] = role
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun updateUserProfile(name: String, nim: String?) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_NAME] = name
            if (nim != null) prefs[KEY_USER_NIM] = nim else prefs.remove(KEY_USER_NIM)
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}