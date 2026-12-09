package com.pecouples.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.LocalDate

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pecouples_settings"
)

/**
 * Persistent global settings backed by DataStore Preferences.
 */
class SettingsRepository(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val settings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences -> preferences.toAppSettings() }
        .distinctUntilChanged()

    suspend fun setSemesterStart(date: LocalDate) {
        dataStore.edit { preferences ->
            preferences[KEY_SEMESTER_START] = date.toEpochDay()
        }
    }

    suspend fun setWalkingTimeMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(0, MAX_WALKING_TIME_MINUTES)
        dataStore.edit { preferences ->
            preferences[KEY_WALKING_TIME_MINUTES] = safeMinutes
        }
    }

    suspend fun setSubgroup(subgroup: Int) {
        val safeSubgroup = subgroup.coerceIn(MIN_SUBGROUP, MAX_SUBGROUP)
        dataStore.edit { preferences ->
            preferences[KEY_SUBGROUP] = safeSubgroup
        }
    }

    suspend fun setHighlightColor(hex: String) {
        val safeHex = normalizeHighlightColor(hex) ?: return
        dataStore.edit { preferences ->
            preferences[KEY_HIGHLIGHT_COLOR] = safeHex
        }
    }

    private fun Preferences.toAppSettings(): AppSettings {
        val semesterStart = this[KEY_SEMESTER_START]
            ?.let { epochDay -> runCatching { LocalDate.ofEpochDay(epochDay) }.getOrNull() }
            ?: DEFAULT_SEMESTER_START
        val walkingTimeMinutes = (this[KEY_WALKING_TIME_MINUTES] ?: DEFAULT_WALKING_TIME_MINUTES)
            .coerceIn(0, MAX_WALKING_TIME_MINUTES)
        val subgroup = (this[KEY_SUBGROUP] ?: DEFAULT_SUBGROUP)
            .coerceIn(MIN_SUBGROUP, MAX_SUBGROUP)
        val highlightColor = normalizeHighlightColor(this[KEY_HIGHLIGHT_COLOR])
            ?: DEFAULT_HIGHLIGHT_COLOR

        return AppSettings(
            semesterStart = semesterStart,
            walkingTimeMinutes = walkingTimeMinutes,
            subgroup = subgroup,
            highlightColor = highlightColor
        )
    }

    companion object {
        private val KEY_SEMESTER_START = longPreferencesKey("semester_start_epoch_day")
        private val KEY_WALKING_TIME_MINUTES = intPreferencesKey("walking_time_minutes")
        private val KEY_SUBGROUP = intPreferencesKey("subgroup")
        private val KEY_HIGHLIGHT_COLOR = stringPreferencesKey("highlight_color")

        /** Fallback date for the current autumn semester. */
        val DEFAULT_SEMESTER_START: LocalDate = LocalDate.of(2026, 9, 1)
        const val DEFAULT_WALKING_TIME_MINUTES = 10
        const val MAX_WALKING_TIME_MINUTES = 999
        const val DEFAULT_SUBGROUP = 1
        const val MIN_SUBGROUP = 1
        const val MAX_SUBGROUP = 2
        const val DEFAULT_HIGHLIGHT_COLOR = "#4CAF50"

        private val HIGHLIGHT_COLOR_PATTERN = Regex("^#[0-9A-Fa-f]{6}$")

        /**
         * Returns an uppercase "#RRGGBB" string or null when [hex] is not a
         * valid color.
         */
        fun normalizeHighlightColor(hex: String?): String? {
            val value = hex?.trim() ?: return null
            return if (HIGHLIGHT_COLOR_PATTERN.matches(value)) value.uppercase() else null
        }
    }
}
