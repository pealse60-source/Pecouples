package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.Bus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class BusScheduleLogicTest {

    @Test
    fun `no buses yields no buses state`() {
        assertEquals(
            BusStatus.NoBuses,
            BusScheduleLogic.status(emptyList(), walkingTimeMinutes = 10, now = LocalTime.of(8, 0))
        )
    }

    @Test
    fun `nearest reachable bus is selected`() {
        val buses = listOf(bus("09:00"), bus("08:20"), bus("08:00"))

        assertEquals(
            BusStatus.LeaveSoon(5),
            BusScheduleLogic.status(buses, walkingTimeMinutes = 15, now = LocalTime.of(8, 0))
        )
    }

    @Test
    fun `bus that cannot be reached on foot is skipped`() {
        val buses = listOf(bus("08:00"), bus("08:10"), bus("08:30"))

        assertEquals(
            BusStatus.LeaveSoon(15),
            BusScheduleLogic.status(buses, walkingTimeMinutes = 15, now = LocalTime.of(8, 0))
        )
    }

    @Test
    fun `far bus shows departure time instead of countdown`() {
        val buses = listOf(bus("09:15"))

        assertEquals(
            BusStatus.Upcoming(LocalTime.of(9, 15)),
            BusScheduleLogic.status(buses, walkingTimeMinutes = 10, now = LocalTime.of(8, 0))
        )
    }

    @Test
    fun `leave soon threshold is inclusive`() {
        assertEquals(
            BusStatus.LeaveSoon(30),
            BusScheduleLogic.status(
                listOf(bus("08:40")),
                walkingTimeMinutes = 10,
                now = LocalTime.of(8, 0)
            )
        )
        assertEquals(
            BusStatus.Upcoming(LocalTime.of(8, 41)),
            BusScheduleLogic.status(
                listOf(bus("08:41")),
                walkingTimeMinutes = 10,
                now = LocalTime.of(8, 0)
            )
        )
    }

    @Test
    fun `all buses already left`() {
        val buses = listOf(bus("07:00"), bus("07:30"))

        assertEquals(
            BusStatus.NoneToday,
            BusScheduleLogic.status(buses, walkingTimeMinutes = 10, now = LocalTime.of(8, 0))
        )
    }

    @Test
    fun `bus departing exactly at arrival time is reachable`() {
        assertEquals(
            BusStatus.LeaveSoon(0),
            BusScheduleLogic.status(
                listOf(bus("08:15")),
                walkingTimeMinutes = 15,
                now = LocalTime.of(8, 0)
            )
        )
    }

    @Test
    fun `walking time changes the chosen bus`() {
        val buses = listOf(bus("08:10"), bus("08:30"))

        assertEquals(
            BusStatus.LeaveSoon(5),
            BusScheduleLogic.status(buses, walkingTimeMinutes = 5, now = LocalTime.of(8, 0))
        )
        assertEquals(
            BusStatus.LeaveSoon(15),
            BusScheduleLogic.status(buses, walkingTimeMinutes = 15, now = LocalTime.of(8, 0))
        )
    }

    private fun bus(time: String) = Bus(id = 0, departureTime = time)
}
