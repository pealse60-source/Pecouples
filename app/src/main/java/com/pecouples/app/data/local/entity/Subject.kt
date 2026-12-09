package com.pecouples.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single subject (lesson) in the schedule.
 *
 * [dayOfWeek] uses the ISO-8601 numbering: 1 = Monday, ..., 7 = Sunday.
 * [pairNumber] is the lesson number inside the day, starting at 1.
 * [lesson1Time] and [lesson2Time] are ranges stored as "HH:mm-HH:mm",
 * e.g. "08:00-08:45" and "08:50-09:35".
 * [isEvenWeek] and [isOddWeek] mark whether the subject occurs in the
 * corresponding academic week. Both flags set means "every week".
 * [subgroup] is 0 for lessons taught to everyone, 1 for the first group and
 * 2 for the second group.
 */
@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "1")
    val dayOfWeek: Int,
    @ColumnInfo(defaultValue = "1")
    val pairNumber: Int,
    val lesson1Time: String,
    val lesson2Time: String,
    val room: String,
    val isEvenWeek: Boolean,
    val isOddWeek: Boolean,
    @ColumnInfo(defaultValue = "0")
    val subgroup: Int = 0
)
