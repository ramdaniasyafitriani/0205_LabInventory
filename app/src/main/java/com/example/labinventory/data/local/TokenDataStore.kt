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
