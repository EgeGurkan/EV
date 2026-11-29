package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    companion object {
        val THEME_MODE = intPreferencesKey("theme_mode") // 1: Light, 2: Dark, 3: OLED
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled") // Not used anymore but kept
        val REFRESH_ON_STARTUP = booleanPreferencesKey("refresh_on_startup")
        val REFRESH_INTERVAL = intPreferencesKey("refresh_interval") // 0: None, 5, 15, 30, 60
    }

    val themeModeFlow: Flow<Int> = dataStore.data
        .map { preferences ->
            preferences[THEME_MODE] ?: 1 // Default to 1 (Light mode)
        }

    val notificationsEnabledFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[NOTIFICATIONS_ENABLED] ?: false
        }
        
    val refreshOnStartupFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[REFRESH_ON_STARTUP] ?: true
        }
        
    val refreshIntervalFlow: Flow<Int> = dataStore.data
        .map { preferences ->
            preferences[REFRESH_INTERVAL] ?: 15 // Default to 15
        }

    suspend fun setThemeMode(mode: Int) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = enabled
        }
    }
    
    suspend fun setRefreshOnStartup(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[REFRESH_ON_STARTUP] = enabled
        }
    }
    
    suspend fun setRefreshInterval(interval: Int) {
        dataStore.edit { preferences ->
            preferences[REFRESH_INTERVAL] = interval
        }
    }
}
