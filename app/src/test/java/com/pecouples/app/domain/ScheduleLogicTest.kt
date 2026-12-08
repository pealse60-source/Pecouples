package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ScheduleLogicTest {

    private val semesterStart = LocalDate.of(2026, 9, 1)

    // 8 December 2026 is a Tuesday, week 15 (odd).
    private val tuesday = LocalDate.of(2026, 12, 8)

    @Test
    fun `week number counts from semester start`() {
        assertEquals(1, ScheduleLogic.weekNumber(semesterStart, semesterStart))
        assertEquals(1, ScheduleLogic.weekNumber(semesterStart, LocalDate.of(2026, 9, 7)))
        assertEquals(2, ScheduleLogic.weekNumber(semesterStart, LocalDate.of(2026, 9, 8)))
        assertEquals(15, ScheduleLogic.weekNumber(semesterStart, tuesday))
    }

    @Test
    fun `odd and even weeks are detected`() {
        assertFalse(ScheduleLogic.isEvenWeek(semesterStart, tuesday))
        assertTrue(ScheduleLogic.isEvenWeek(semesterStart, tuesday.plusWeeks(1)))
    }

    @Test
    fun `subjects are filtered by day and parity`() {
        val oddTuesday = subject(id = 1, day = 2, start = "09:00", even = false, odd = true)
        val evenTuesday = subject(id = 2, day = 2, start = "10:00", even = true, odd = false)
        val oddWednesday = subject(id = 3, day = 3, start = "09:00", even = false, odd = true)
        val everyWeekTuesday = subject(id = 4, day = 2, start = "11:00", even = true, odd = true)

        val result = ScheduleLogic.subjectsForDate(
            subjects = listOf(oddTuesday, evenTuesday, oddWednesday, everyWeekTuesday),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1L, 4L), result.map { it.id })
    }

    @Test
    fun `subject without week flags is shown every week`() {
        val unmarked = subject(id = 1, even = false, odd = false)

        assertTrue(ScheduleLogic.isActiveInWeek(unmarked, evenWeek = true))
        assertTrue(ScheduleLogic.isActiveInWeek(unmarked, evenWeek = false))
    }

    @Test
    fun `ongoing subject uses inclusive start and exclusive end`() {
        val subject = subject(id = 1, start = "10:45", end = "12:15")

        assertFalse(ScheduleLogic.isOngoing(subject, LocalTime.of(10, 44)))
        assertTrue(ScheduleLogic.isOngoing(subject, LocalTime.of(10, 45)))
        assertTrue(ScheduleLogic.isOngoing(subject, LocalTime.of(12, 14)))
        assertFalse(ScheduleLogic.isOngoing(subject, LocalTime.of(12, 15)))
    }

    private fun subject(
        id: Long,
        day: Int = 2,
        start: String = "09:00",
        end: String = "10:30",
        even: Boolean = false,
        odd: Boolean = false
    ) = Subject(
        id = id,
        name = "Subject $id",
        dayOfWeek = day,
        startTime = start,
        endTime = end,
        room = "101",
        teacher = "Teacher",
        isEvenWeek = even,
        isOddWeek = odd
    )
}
