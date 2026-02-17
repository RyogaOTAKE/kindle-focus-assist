package com.ryogaotake.kindlefocusassist

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "reading_guard")

class SettingsRepository(private val context: Context) {

    data class AppState(
        val readingMode: Boolean,
        val lastSeenKindleAt: Long,
        val detourUntil: Long,
        val detourPackage: String?,
        val lastPromptAt: Long,
        val promptedOnceInSession: Boolean,
        val blockedPackages: Set<String>,
        val promptFrequency: PromptFrequency,
        val lastForegroundPackage: String?
    )

    private object Keys {
        val READING_MODE = booleanPreferencesKey("reading_mode")
        val LAST_SEEN_KINDLE_AT = longPreferencesKey("last_seen_kindle_at")
        val DETOUR_UNTIL = longPreferencesKey("detour_until")
        val DETOUR_PACKAGE = stringPreferencesKey("detour_package")
        val LAST_PROMPT_AT = longPreferencesKey("last_prompt_at")
        val PROMPTED_ONCE_IN_SESSION = booleanPreferencesKey("prompted_once_in_session")
        val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
        val PROMPT_FREQUENCY = stringPreferencesKey("prompt_frequency")
        val LAST_FOREGROUND_PACKAGE = stringPreferencesKey("last_foreground_package")
    }

    val stateFlow: Flow<AppState> = context.dataStore.data.map { prefs ->
        AppState(
            readingMode = prefs[Keys.READING_MODE] ?: false,
            lastSeenKindleAt = prefs[Keys.LAST_SEEN_KINDLE_AT] ?: 0L,
            detourUntil = prefs[Keys.DETOUR_UNTIL] ?: 0L,
            detourPackage = prefs[Keys.DETOUR_PACKAGE],
            lastPromptAt = prefs[Keys.LAST_PROMPT_AT] ?: 0L,
            promptedOnceInSession = prefs[Keys.PROMPTED_ONCE_IN_SESSION] ?: false,
            blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: emptySet(),
            promptFrequency = PromptFrequency.fromString(prefs[Keys.PROMPT_FREQUENCY]),
            lastForegroundPackage = prefs[Keys.LAST_FOREGROUND_PACKAGE]
        )
    }

    suspend fun updateReadingMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.READING_MODE] = enabled }
    }

    suspend fun updateLastSeenKindleAt(timeMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_SEEN_KINDLE_AT] = timeMillis }
    }

    suspend fun setDetour(untilMillis: Long, packageName: String?) {
        context.dataStore.edit {
            it[Keys.DETOUR_UNTIL] = untilMillis
            if (packageName != null) {
                it[Keys.DETOUR_PACKAGE] = packageName
            } else {
                it.remove(Keys.DETOUR_PACKAGE)
            }
        }
    }

    suspend fun clearDetour() {
        context.dataStore.edit {
            it[Keys.DETOUR_UNTIL] = 0L
            it.remove(Keys.DETOUR_PACKAGE)
        }
    }

    suspend fun updateLastPromptAt(timeMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_PROMPT_AT] = timeMillis }
    }

    suspend fun updatePromptedOnceInSession(prompted: Boolean) {
        context.dataStore.edit { it[Keys.PROMPTED_ONCE_IN_SESSION] = prompted }
    }

    suspend fun setBlockedPackages(packages: Set<String>) {
        context.dataStore.edit { it[Keys.BLOCKED_PACKAGES] = packages }
    }

    suspend fun removeBlockedPackage(packageName: String) {
        context.dataStore.edit {
            val current = it[Keys.BLOCKED_PACKAGES] ?: emptySet()
            it[Keys.BLOCKED_PACKAGES] = current - packageName
        }
    }

    suspend fun setPromptFrequency(frequency: PromptFrequency) {
        context.dataStore.edit { it[Keys.PROMPT_FREQUENCY] = frequency.name }
    }

    suspend fun updateLastForegroundPackage(packageName: String) {
        context.dataStore.edit { it[Keys.LAST_FOREGROUND_PACKAGE] = packageName }
    }
}
