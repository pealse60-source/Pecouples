package com.pecouples.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A schedule change for one concrete date.
 *
 * [dateString] is an ISO date in "YYYY-MM-DD" format, e.g. "2026-12-08".
 * There is at most one override per date and pair number (enforced by the
 * unique index), so saving the same pair again replaces the previous change.
 *
 * When [isCanceled] is true the pair is hidden for that date. Otherwise the
 * override replaces the subject name, room and both lesson time ranges of the
 * matching standard pair.
 */
@Entity(
    tableName = "schedule_overrides",
    indices = [Index(value = ["dateString", "pairNumber"], unique = true)]
)
data class ScheduleOverride(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateString: String,
    val pairNumber: Int,
    val subjectName: String,
    val room: String,
    val lesson1Time: String,
    val lesson2Time: String,
    val isCanceled: Boolean
)
