package com.pecouples.app.data.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultScheduleTest {

    private val subjects = DefaultSchedule.subjects

    @Test
    fun `contains every lesson from the timetable`() {
        assertEquals(22, subjects.size)
    }

    @Test
    fun `every lesson stores two time ranges`() {
        assertTrue(subjects.all { it.lesson1Time.contains("-") && it.lesson2Time.contains("-") })
    }

    @Test
    fun `regular lessons are active every week`() {
        val alternatingSlots = setOf(4 to 1, 5 to 3, 6 to 2)
        val regular = subjects.filterNot { (it.dayOfWeek to it.pairNumber) in alternatingSlots }

        assertTrue(regular.all { it.isEvenWeek && it.isOddWeek })
    }

    @Test
    fun `alternating lessons have separate odd and even records`() {
        val thursdayFirst = subjects.filter { it.dayOfWeek == 4 && it.pairNumber == 1 }

        assertEquals(2, thursdayFirst.size)
        assertEquals(1, thursdayFirst.count { it.isOddWeek && !it.isEvenWeek })
        assertEquals(1, thursdayFirst.count { it.isEvenWeek && !it.isOddWeek })
        assertEquals("Информатика", thursdayFirst.single { it.isOddWeek }.name)
        assertEquals("Математика", thursdayFirst.single { it.isEvenWeek }.name)
    }

    @Test
    fun `friday and saturday have both week variants`() {
        assertAlternating(day = 5, pair = 3)
        assertAlternating(day = 6, pair = 2)
    }

    private fun assertAlternating(day: Int, pair: Int) {
        val records = subjects.filter { it.dayOfWeek == day && it.pairNumber == pair }

        assertEquals(2, records.size)
        assertTrue(records.any { it.isOddWeek && !it.isEvenWeek })
        assertTrue(records.any { it.isEvenWeek && !it.isOddWeek })
    }
}
