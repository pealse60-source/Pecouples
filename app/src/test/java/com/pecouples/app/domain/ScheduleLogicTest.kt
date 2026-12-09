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
    fun `first week is odd and second week is even`() {
        assertFalse(ScheduleLogic.isEvenWeek(semesterStart, semesterStart))
        assertTrue(ScheduleLogic.isEvenWeek(semesterStart, semesterStart.plusWeeks(1)))
    }

    @Test
    fun `subjects are filtered by day and parity`() {
        val oddTuesday = subject(id = 1, pair = 1, start = "09:00", even = false, odd = true)
        val evenTuesday = subject(id = 2, pair = 2, start = "10:00", even = true, odd = false)
        val oddWednesday = subject(id = 3, pair = 1, start = "09:00", day = 3, even = false, odd = true)
        val everyWeekTuesday = subject(id = 4, pair = 2, start = "11:00", even = true, odd = true)

        val result = ScheduleLogic.subjectsForDate(
            subjects = listOf(oddTuesday, evenTuesday, oddWednesday, everyWeekTuesday),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1L, 4L), result.map { it.id })
    }

    @Test
    fun `subjects are ordered by pair number`() {
        val third = subject(id = 1, pair = 3, start = "12:05")
        val first = subject(id = 2, pair = 1, start = "08:00")
        val second = subject(id = 3, pair = 2, start = "09:45")

        val result = ScheduleLogic.subjectsForDate(
            subjects = listOf(third, first, second),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(2L, 3L, 1L), result.map { it.id })
    }

    @Test
    fun `subjects are filtered by subgroup`() {
        val common = subject(id = 1, pair = 1, subgroup = 0)
        val first = subject(id = 2, pair = 2, subgroup = 1)
        val second = subject(id = 3, pair = 3, subgroup = 2)

        val forFirst = ScheduleLogic.subjectsForDate(
            subjects = listOf(common, first, second),
            date = tuesday,
            evenWeek = false,
            subgroup = 1
        )
        assertEquals(listOf(1L, 2L), forFirst.map { it.id })

        val forSecond = ScheduleLogic.subjectsForDate(
            subjects = listOf(common, first, second),
            date = tuesday,
            evenWeek = false,
            subgroup = 2
        )
        assertEquals(listOf(1L, 3L), forSecond.map { it.id })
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

    @Test
    fun `ongoing subject covers the break between both lessons`() {
        val subject = subject(
            id = 1,
            start = "08:35-09:20",
            end = "09:25-10:10"
        )

        assertTrue(ScheduleLogic.isOngoing(subject, LocalTime.of(9, 22)))
        assertFalse(ScheduleLogic.isOngoing(subject, LocalTime.of(10, 10)))
    }

    @Test
    fun `ongoing subject parses both lesson time ranges`() {
        val subject = Subject(
            id = 1,
            name = "Subject",
            dayOfWeek = 2,
            pairNumber = 1,
            lesson1Time = "08:00-08:45",
            lesson2Time = "08:50-09:35",
            room = "101",
            isEvenWeek = false,
            isOddWeek = false
        )

        assertFalse(ScheduleLogic.isOngoing(subject, LocalTime.of(7, 59)))
        assertTrue(ScheduleLogic.isOngoing(subject, LocalTime.of(8, 0)))
        assertTrue(ScheduleLogic.isOngoing(subject, LocalTime.of(9, 34)))
        assertFalse(ScheduleLogic.isOngoing(subject, LocalTime.of(9, 35)))
    }

    private fun subject(
        id: Long,
        pair: Int = 1,
        day: Int = 2,
        start: String = "09:00",
        end: String = "10:30",
        even: Boolean = false,
        odd: Boolean = false,
        subgroup: Int = 0
    ) = Subject(
        id = id,
        name = "Subject $id",
        dayOfWeek = day,
        pairNumber = pair,
        lesson1Time = start,
        lesson2Time = end,
        room = "101",
        isEvenWeek = even,
        isOddWeek = odd,
        subgroup = subgroup
    )
}
