package com.pecouples.app.data.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

/**
 * Small persistent settings store. For now it only keeps the semester start
 * date, which is used to calculate the current academic week.
 */
class SettingsRepository(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _semesterStart = MutableStateFlow(readSemesterStart())
    val semesterStart: StateFlow<LocalDate> = _semesterStart.asStateFlow()

    fun setSemesterStart(date: LocalDate) {
        preferences.edit()
            .putLong(KEY_SEMESTER_START, date.toEpochDay())
            .apply()
        _semesterStart.value = date
    }

    private fun readSemesterStart(): LocalDate {
        val epochDay = preferences.getLong(KEY_SEMESTER_START, DEFAULT_SEMESTER_START.toEpochDay())
        return runCatching { LocalDate.ofEpochDay(epochDay) }
            .getOrDefault(DEFAULT_SEMESTER_START)
    }

    companion object {
        private const val PREFS_NAME = "pecouples_settings"
        private const val KEY_SEMESTER_START = "semester_start_epoch_day"

        /**
         * Fallback date for the current autumn semester. It can be changed
         * from the settings dialog on the main screen.
         */
        val DEFAULT_SEMESTER_START: LocalDate = LocalDate.of(2026, 9, 1)
    }
}
