package com.pecouples.app.widget

import com.pecouples.app.data.local.entity.Bus
import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.data.settings.AppSettings
import com.pecouples.app.domain.BusStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WidgetDataTest {

    private val settings = AppSettings(
        semesterStart = LocalDate.of(2026, 9, 1),
        walkingTimeMinutes = 10
    )

    // Tuesday, 8 December 2026, week 15 (odd).
    private val now = LocalDateTime.of(2026, 12, 8, 10, 50)

    @Test
    fun `visible lessons start with the current one`() {
        val subjects = listOf(
            subject(id = 1, pair = 1, start = "09:00", end = "10:30"),
            subject(id = 2, pair = 2, start = "10:45", end = "12:15"),
            subject(id = 3, pair = 3, start = "13:00", end = "14:30"),
            subject(id = 4, pair = 4, start = "14:45", end = "16:15")
        )

        val data = buildWidgetData(subjects, buses = emptyList(), settings = settings, now = now)

        assertEquals(listOf(2L, 3L, 4L), data.lessons.map { it.id })
        assertEquals(2L, data.currentSubjectId)
        assertEquals(4, data.totalLessons)
        assertEquals(15, data.weekNumber)
        assertFalse(data.isEvenWeek)
        assertEquals(BusStatus.NoBuses, data.busStatus)
        assertEquals("#4CAF50", data.highlightColor)
    }

    @Test
    fun `lessons are filtered by week parity and day`() {
        val subjects = listOf(
            subject(id = 1, start = "09:00", end = "10:30", even = false, odd = true),
            subject(id = 2, start = "10:45", end = "12:15", even = true, odd = false),
            subject(id = 3, start = "13:00", end = "14:30", day = 3)
        )

        val data = buildWidgetData(subjects, buses = emptyList(), settings = settings, now = now)

        assertEquals(listOf(1L), data.lessons.map { it.id })
        assertEquals(1, data.totalLessons)
        assertEquals(null, data.currentSubjectId)
    }

    @Test
    fun `no lessons on a day without schedule`() {
        val evening = LocalDateTime.of(2026, 12, 13, 12, 0) // Sunday
        val data = buildWidgetData(emptyList(), emptyList(), settings, evening)

        assertTrue(data.lessons.isEmpty())
        assertEquals(null, data.currentSubjectId)
        assertEquals(0, data.totalLessons)
    }

    @Test
    fun `bus status uses walking time from settings`() {
        val morning = LocalDateTime.of(2026, 12, 8, 8, 0)
        val buses = listOf(
            Bus(id = 1, departureTime = "08:00"),
            Bus(id = 2, departureTime = "08:25")
        )
        val data = buildWidgetData(
            subjects = emptyList(),
            buses = buses,
            settings = settings,
            now = morning
        )

        assertEquals(BusStatus.LeaveSoon(15), data.busStatus)
    }

    @Test
    fun `widget shows only lessons of the selected subgroup`() {
        val subjects = listOf(
            subject(id = 1, start = "08:00-08:45", end = "08:50-09:35", subgroup = 0),
            subject(id = 2, start = "09:00-09:45", end = "09:50-10:35", pair = 2, subgroup = 1),
            subject(id = 3, start = "11:00-11:45", end = "11:50-12:35", pair = 3, subgroup = 2)
        )

        val data = buildWidgetData(
            subjects = subjects,
            buses = emptyList(),
            settings = settings.copy(subgroup = 1),
            now = now
        )

        assertEquals(listOf(1L, 2L), data.lessons.map { it.id })
    }

    @Test
    fun `widget applies date override`() {
        val subjects = listOf(subject(id = 1, start = "09:00-09:45", end = "09:50-10:35"))
        val overrides = listOf(
            ScheduleOverride(
                id = 10,
                dateString = "2026-12-08",
                pairNumber = 1,
                subjectName = "История",
                room = "9",
                lesson1Time = "09:00-09:45",
                lesson2Time = "09:50-10:35",
                isCanceled = false
            )
        )

        val data = buildWidgetData(
            subjects = subjects,
            overrides = overrides,
            buses = emptyList(),
            settings = settings,
            now = now
        )

        assertEquals(listOf("История"), data.lessons.map { it.name })
        assertEquals(listOf("9"), data.lessons.map { it.room })
    }

    @Test
    fun `widget hides canceled lesson`() {
        val subjects = listOf(subject(id = 1, start = "09:00-09:45", end = "09:50-10:35"))
        val overrides = listOf(
            ScheduleOverride(
                id = 10,
                dateString = "2026-12-08",
                pairNumber = 1,
                subjectName = "История",
                room = "9",
                lesson1Time = "09:00-09:45",
                lesson2Time = "09:50-10:35",
                isCanceled = true
            )
        )

        val data = buildWidgetData(
            subjects = subjects,
            overrides = overrides,
            buses = emptyList(),
            settings = settings,
            now = now
        )

        assertTrue(data.lessons.isEmpty())
        assertEquals(0, data.totalLessons)
    }

    private fun subject(
        id: Long,
        start: String,
        end: String,
        pair: Int = 1,
        day: Int = 2,
        even: Boolean = false,
        odd: Boolean = true,
        subgroup: Int = 0
    ) = Subject(
        id = id,
        name = "Subject $id",
        dayOfWeek = day,
        pairNumber = pair,
        lesson1Time = start,
        lesson2Time = end,
        room = "10$id",
        isEvenWeek = even,
        isOddWeek = odd,
        subgroup = subgroup
    )
}
