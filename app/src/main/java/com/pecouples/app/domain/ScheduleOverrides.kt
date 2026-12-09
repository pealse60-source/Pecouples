package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.local.entity.Subject
import java.time.LocalDate
import java.time.LocalTime

/**
 * A pair as displayed on the overrides screen.
 *
 * [isModified] is true when the day has a replacement for the standard pair;
 * [isCanceled] is true when the pair is hidden for that date.
 */
data class DayLesson(
    val pairNumber: Int,
    val name: String,
    val room: String,
    val lesson1Time: String,
    val lesson2Time: String,
    val isCanceled: Boolean,
    val isModified: Boolean
)

/**
 * Applies date-specific [ScheduleOverride] records on top of the standard
 * weekly schedule.
 *
 * Overrides are scoped to a single date (stored as "YYYY-MM-DD") and a pair
 * number. A replacement row takes over the standard pair with the same
 * number; a canceled row removes it. Overrides that do not match a standard
 * pair are still shown, so a lesson can be moved to a free slot for one day.
 */
object ScheduleOverrides {

    /** ISO date key used by [ScheduleOverride.dateString]. */
    fun dateKey(date: LocalDate): String = date.toString()

    fun forDate(
        overrides: List<ScheduleOverride>,
        date: LocalDate
    ): List<ScheduleOverride> {
        val key = dateKey(date)
        return overrides.filter { it.dateString == key }
    }

    /**
     * Returns the effective schedule for [date]: the standard pairs filtered by
     * day and week parity, with matching overrides applied and canceled pairs
     * removed.
     */
    fun effectiveSubjects(
        subjects: List<Subject>,
        overrides: List<ScheduleOverride>,
        date: LocalDate,
        evenWeek: Boolean,
        subgroup: Int = 0
    ): List<Subject> {
        val base = ScheduleLogic.subjectsForDate(subjects, date, evenWeek, subgroup)
        val dayOverrides = forDate(overrides, date)
        if (dayOverrides.isEmpty()) return base

        val overridesByPair = dayOverrides.associateBy { it.pairNumber }
        val basePairs = base.mapTo(HashSet()) { it.pairNumber }
        val result = ArrayList<Subject>(base.size + dayOverrides.size)

        base.forEach { subject ->
            val override = overridesByPair[subject.pairNumber]
            when {
                override == null -> result += subject
                override.isCanceled -> Unit
                else -> result += override.toSubject(
                    id = subject.id,
                    dayOfWeek = date.dayOfWeek.value
                )
            }
        }

        dayOverrides
            .filter { it.pairNumber !in basePairs && !it.isCanceled }
            .forEach { override ->
                result += override.toSubject(
                    id = -override.id,
                    dayOfWeek = date.dayOfWeek.value
                )
            }

        return result.sortedWith(
            compareBy(
                { it.pairNumber },
                { ScheduleLogic.lessonStartTime(it) ?: LocalTime.MAX }
            )
        )
    }

    /**
     * Builds the list used by the overrides screen. Standard pairs are always
     * listed (including canceled ones) so the user can restore them, and
     * overrides for free slots are appended.
     */
    fun dayLessons(
        subjects: List<Subject>,
        overrides: List<ScheduleOverride>,
        date: LocalDate,
        evenWeek: Boolean,
        subgroup: Int = 0
    ): List<DayLesson> {
        val base = ScheduleLogic.subjectsForDate(subjects, date, evenWeek, subgroup)
        val overridesByPair = forDate(overrides, date).associateBy { it.pairNumber }
        val basePairs = base.mapTo(HashSet()) { it.pairNumber }
        val result = ArrayList<DayLesson>(base.size + overridesByPair.size)

        base.forEach { subject ->
            val override = overridesByPair[subject.pairNumber]
            result += DayLesson(
                pairNumber = subject.pairNumber,
                name = override?.subjectName ?: subject.name,
                room = override?.room ?: subject.room,
                lesson1Time = override?.lesson1Time ?: subject.lesson1Time,
                lesson2Time = override?.lesson2Time ?: subject.lesson2Time,
                isCanceled = override?.isCanceled == true,
                isModified = override != null && !override.isCanceled
            )
        }

        overridesByPair.values
            .filter { it.pairNumber !in basePairs }
            .forEach { override ->
                result += DayLesson(
                    pairNumber = override.pairNumber,
                    name = override.subjectName,
                    room = override.room,
                    lesson1Time = override.lesson1Time,
                    lesson2Time = override.lesson2Time,
                    isCanceled = override.isCanceled,
                    isModified = !override.isCanceled
                )
            }

        return result.sortedWith(
            compareBy(
                { it.pairNumber },
                { parseStart(it.lesson1Time) ?: LocalTime.MAX }
            )
        )
    }

    private fun ScheduleOverride.toSubject(id: Long, dayOfWeek: Int) = Subject(
        id = id,
        name = subjectName,
        dayOfWeek = dayOfWeek,
        pairNumber = pairNumber,
        lesson1Time = lesson1Time,
        lesson2Time = lesson2Time,
        room = room,
        isEvenWeek = true,
        isOddWeek = true
    )

    private fun parseStart(range: String): LocalTime? =
        ScheduleLogic.parseTime(range.substringBefore("-"))
}
