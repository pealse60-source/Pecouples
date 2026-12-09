package com.pecouples.app.data.settings

import java.time.LocalDate

/**
 * Global app settings persisted with DataStore.
 *
 * [subgroup] is the student's group (1 or 2) and is used to filter lessons
 * that are taught only to one group. [highlightColor] is a "#RRGGBB" string
 * used to highlight the current lesson in the app and the widget.
 */
data class AppSettings(
    val semesterStart: LocalDate,
    val walkingTimeMinutes: Int,
    val subgroup: Int = SettingsRepository.DEFAULT_SUBGROUP,
    val highlightColor: String = SettingsRepository.DEFAULT_HIGHLIGHT_COLOR
)
