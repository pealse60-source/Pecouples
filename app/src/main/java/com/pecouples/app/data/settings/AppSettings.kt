package com.pecouples.app.data.settings

import java.time.LocalDate

/**
 * Global app settings persisted with DataStore.
 */
data class AppSettings(
    val semesterStart: LocalDate,
    val walkingTimeMinutes: Int
)
