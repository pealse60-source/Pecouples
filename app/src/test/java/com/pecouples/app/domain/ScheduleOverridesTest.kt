package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.local.entity.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ScheduleOverridesTest {

    // 8 December 2026 is a Tuesday, week 15 (odd).
    private val tuesday = LocalDate.of(2026, 12, 8)

    private val standard = listOf(
        subject(id = 1, pair = 1, name = "Математика", room = "18"),
        subject(id = 2, pair = 2, name = "Биология", room = "16"),
        subject(id = 3, pair = 3, name = "Информатика", room = "5")
    )

    @Test
    fun `replacement overrides subject room and time`() {
        val override = override(
            pair = 2,
            name = "История",
            room = "9",
            first = "10:00-10:45",
            second = "10:50-11:35"
        )

        val result = ScheduleOverrides.effectiveSubjects(
            subjects = standard,
            overrides = listOf(override),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1L, 2L, 3L), result.map { it.id })
        val replaced = result.single { it.pairNumber == 2 }
        assertEquals("История", replaced.name)
        assertEquals("9", replaced.room)
        assertEquals("10:00-10:45", replaced.lesson1Time)
        assertEquals("10:50-11:35", replaced.lesson2Time)
    }

    @Test
    fun `canceled pair is removed from the day`() {
        val canceled = override(pair = 2, isCanceled = true)

        val result = ScheduleOverrides.effectiveSubjects(
            subjects = standard,
            overrides = listOf(canceled),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1L, 3L), result.map { it.id })
    }

    @Test
    fun `overrides only affect their own date`() {
        val otherDay = override(pair = 1, name = "История", date = LocalDate.of(2026, 12, 9))

        val result = ScheduleOverrides.effectiveSubjects(
            subjects = standard,
            overrides = listOf(otherDay),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1L, 2L, 3L), result.map { it.id })
        assertEquals("Математика", result.first().name)
    }

    @Test
    fun `override for a free slot is added to the day`() {
        val extra = override(pair = 4, name = "История", room = "9")

        val result = ScheduleOverrides.effectiveSubjects(
            subjects = standard,
            overrides = listOf(extra),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1, 2, 3, 4), result.map { it.pairNumber })
        assertEquals("История", result.last().name)
        assertTrue(result.last().id < 0)
    }

    @Test
    fun `day lessons keep canceled pairs so they can be restored`() {
        val canceled = override(pair = 2, isCanceled = true)
        val replaced = override(pair = 1, name = "История", room = "9")

        val result = ScheduleOverrides.dayLessons(
            subjects = standard,
            overrides = listOf(canceled, replaced),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(3, result.size)
        val pairOne = result.single { it.pairNumber == 1 }
        assertTrue(pairOne.isModified)
        assertFalse(pairOne.isCanceled)
        assertEquals("История", pairOne.name)

        val pairTwo = result.single { it.pairNumber == 2 }
        assertTrue(pairTwo.isCanceled)
        assertFalse(pairTwo.isModified)
    }

    @Test
    fun `day lessons include overrides for free slots`() {
        val extra = override(pair = 4, name = "История", room = "9")

        val result = ScheduleOverrides.dayLessons(
            subjects = standard,
            overrides = listOf(extra),
            date = tuesday,
            evenWeek = false
        )

        assertEquals(listOf(1, 2, 3, 4), result.map { it.pairNumber })
        assertTrue(result.last().isModified)
    }

    private fun override(
        pair: Int,
        name: String = "Замена",
        room: String = "1",
        first: String = "08:00-08:45",
        second: String = "08:50-09:35",
        isCanceled: Boolean = false,
        date: LocalDate = tuesday
    ) = ScheduleOverride(
        id = (pair + 100).toLong(),
        dateString = date.toString(),
        pairNumber = pair,
        subjectName = name,
        room = room,
        lesson1Time = first,
        lesson2Time = second,
        isCanceled = isCanceled
    )

    private fun subject(
        id: Long,
        pair: Int,
        name: String,
        room: String,
        first: String = "08:00-08:45",
        second: String = "08:50-09:35"
    ) = Subject(
        id = id,
        name = name,
        dayOfWeek = 2,
        pairNumber = pair,
        lesson1Time = first,
        lesson2Time = second,
        room = room,
        isEvenWeek = false,
        isOddWeek = true
    )
}
