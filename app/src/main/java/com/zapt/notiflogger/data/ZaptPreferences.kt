package com.zapt.notiflogger.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "zapt_settings")

data class ZaptSettings(
    val loggingEnabled: Boolean = true,
    val ignoreOngoing: Boolean = true,
    val retentionDays: Int = 30, // 0 = keep forever
    val biometricLock: Boolean = false,
    val ignoredPackages: Set<String> = emptySet()
)

class ZaptPreferences(private val context: Context) {

    private object Keys {
        val LOGGING_ENABLED = booleanPreferencesKey("logging_enabled")
        val IGNORE_ONGOING = booleanPreferencesKey("ignore_ongoing")
        val RETENTION_DAYS = intPreferencesKey("retention_days")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val IGNORED_PACKAGES = stringSetPreferencesKey("ignored_packages")
    }

    val settingsFlow: Flow<ZaptSettings> = context.dataStore.data.map { prefs ->
        ZaptSettings(
            loggingEnabled = prefs[Keys.LOGGING_ENABLED] ?: true,
            ignoreOngoing = prefs[Keys.IGNORE_ONGOING] ?: true,
            retentionDays = prefs[Keys.RETENTION_DAYS] ?: 30,
            biometricLock = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            ignoredPackages = prefs[Keys.IGNORED_PACKAGES] ?: emptySet()
        )
    }

    suspend fun currentSettings(): ZaptSettings = settingsFlow.first()

    suspend fun setLoggingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOGGING_ENABLED] = enabled }
    }

    suspend fun setIgnoreOngoing(ignore: Boolean) {
        context.dataStore.edit { it[Keys.IGNORE_ONGOING] = ignore }
    }

    suspend fun setRetentionDays(days: Int) {
        context.dataStore.edit { it[Keys.RETENTION_DAYS] = days }
    }

    suspend fun setBiometricLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_LOCK] = enabled }
    }

    suspend fun toggleIgnoredPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.IGNORED_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.IGNORED_PACKAGES] = current
        }
    }
}
