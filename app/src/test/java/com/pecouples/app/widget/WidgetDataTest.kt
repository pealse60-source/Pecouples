package com.pecouples.app.widget

import com.pecouples.app.data.local.entity.Bus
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
            subject(id = 1, start = "09:00", end = "10:30"),
            subject(id = 2, start = "10:45", end = "12:15"),
            subject(id = 3, start = "13:00", end = "14:30"),
            subject(id = 4, start = "14:45", end = "16:15")
        )

        val data = buildWidgetData(subjects, buses = emptyList(), settings = settings, now = now)

        assertEquals(listOf(2L, 3L, 4L), data.lessons.map { it.id })
        assertEquals(2L, data.currentSubjectId)
        assertEquals(4, data.totalLessons)
        assertEquals(15, data.weekNumber)
        assertFalse(data.isEvenWeek)
        assertEquals(BusStatus.NoBuses, data.busStatus)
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

    private fun subject(
        id: Long,
        start: String,
        end: String,
        day: Int = 2,
        even: Boolean = false,
        odd: Boolean = true
    ) = Subject(
        id = id,
        name = "Subject $id",
        dayOfWeek = day,
        startTime = start,
        endTime = end,
        room = "10$id",
        teacher = "Teacher",
        isEvenWeek = even,
        isOddWeek = odd
    )
}
