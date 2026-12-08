package com.pecouples.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single subject (lesson) in the schedule.
 *
 * [dayOfWeek] uses the ISO-8601 numbering: 1 = Monday, ..., 7 = Sunday.
 * Times are stored as "HH:mm" strings, e.g. "08:30".
 * [isEvenWeek] and [isOddWeek] mark whether the subject occurs in the
 * corresponding academic week. Both flags set means "every week".
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "1")
    val dayOfWeek: Int,
    val startTime: String,
    val endTime: String,
    val room: String,
    val teacher: String,
    val isEvenWeek: Boolean,
    val isOddWeek: Boolean
)
