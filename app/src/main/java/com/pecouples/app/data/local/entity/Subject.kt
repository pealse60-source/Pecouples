package com.pecouples.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single subject (lesson) in the schedule.
 *
 * Times are stored as "HH:mm" strings, e.g. "08:30".
 * [isEvenWeek] and [isOddWeek] mark whether the subject occurs in the
 * corresponding academic week.
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val startTime: String,
    val endTime: String,
    val room: String,
    val teacher: String,
    val isEvenWeek: Boolean,
    val isOddWeek: Boolean
)
