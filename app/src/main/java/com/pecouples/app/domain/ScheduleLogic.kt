package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.Subject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Pure schedule calculations, kept free of Android dependencies so they can
 * be unit tested easily.
 */
object ScheduleLogic {

    private val TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm")

    /**
     * Returns the 1-based academic week number. The week containing
     * [semesterStart] is week 1. Dates before the semester are treated as
     * week 1 as well.
     */
    fun weekNumber(semesterStart: LocalDate, date: LocalDate): Int {
        val daysSinceStart = ChronoUnit.DAYS.between(semesterStart, date)
        val week = Math.floorDiv(daysSinceStart, DAYS_PER_WEEK).toInt() + 1
        return week.coerceAtLeast(1)
    }

    fun isEvenWeek(semesterStart: LocalDate, date: LocalDate): Boolean =
        weekNumber(semesterStart, date) % 2 == 0

    /**
     * A subject is shown when its week flags match the current week. A subject
     * marked for both weeks (or for neither, as a fallback) is always shown.
     */
    fun isActiveInWeek(subject: Subject, evenWeek: Boolean): Boolean = when {
        subject.isEvenWeek && subject.isOddWeek -> true
        subject.isEvenWeek -> evenWeek
        subject.isOddWeek -> !evenWeek
        else -> true
    }

    /**
     * A lesson is shown when it is common (subgroup 0) or when it belongs to
     * the selected subgroup.
     */
    fun isActiveForSubgroup(subject: Subject, subgroup: Int): Boolean =
        subject.subgroup == 0 || subject.subgroup == subgroup

    fun subjectsForDate(
        subjects: List<Subject>,
        date: LocalDate,
        evenWeek: Boolean,
        subgroup: Int = 0
    ): List<Subject> =
        subjects.asSequence()
            .filter { it.dayOfWeek == date.dayOfWeek.value }
            .filter { isActiveInWeek(it, evenWeek) }
            .filter { isActiveForSubgroup(it, subgroup) }
            .sortedWith(
                compareBy(
                    { it.pairNumber },
                    { lessonStartTime(it) ?: LocalTime.MAX }
                )
            )
            .toList()

    /**
     * Returns true when [time] is inside the subject's time range. The end
     * time is exclusive, so a lesson stops being "current" exactly when it
     * ends.
     */
    fun isOngoing(subject: Subject, time: LocalTime): Boolean {
        val start = lessonStartTime(subject) ?: return false
        val end = lessonEndTime(subject) ?: return false
        return !time.isBefore(start) && time.isBefore(end)
    }

    /** Extracts the start time from "HH:mm-HH:mm". */
    fun lessonStartTime(subject: Subject): LocalTime? =
        parseTime(subject.lesson1Time.substringBefore("-"))

    /** Extracts the end time from "HH:mm-HH:mm". */
    fun lessonEndTime(subject: Subject): LocalTime? =
        parseTime(subject.lesson2Time.substringAfterLast("-"))

    fun parseTime(value: String): LocalTime? =
        runCatching { LocalTime.parse(value.trim(), TIME_FORMATTER) }.getOrNull()

    private const val DAYS_PER_WEEK = 7L
}
