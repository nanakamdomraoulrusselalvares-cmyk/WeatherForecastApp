package com.yangiv.weatherforecast.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yangiv.weatherforecast.data.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "weather_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val IS_CELSIUS = booleanPreferencesKey("is_celsius")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            isCelsius = prefs[IS_CELSIUS] != false,
            notificationsEnabled = prefs[NOTIFICATIONS_ENABLED] != false,
            darkModeEnabled = prefs[DARK_MODE_ENABLED] == true,
            language = prefs[LANGUAGE] ?: "English"
        )
    }

    suspend fun setTemperatureUnit(isCelsius: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[IS_CELSIUS] = isCelsius
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { prefs ->
            prefs[LANGUAGE] = language
        }
    }
}
