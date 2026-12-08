package com.pecouples.app.domain

import com.pecouples.app.data.local.entity.Bus
import java.time.LocalTime

/**
 * What the widget should tell the user about the next bus.
 */
sealed interface BusStatus {
    /** The user needs to leave within the next [minutesUntilLeave] minutes. */
    data class LeaveSoon(val minutesUntilLeave: Int) : BusStatus

    /** The next reachable bus departs at [departureTime]. */
    data class Upcoming(val departureTime: LocalTime) : BusStatus

    /** No buses have been added in settings yet. */
    data object NoBuses : BusStatus

    /** All of today's buses have already left (or cannot be reached). */
    data object NoneToday : BusStatus
}

/**
 * Pure bus calculations for the home screen widget.
 *
 * The user leaves [walkingTimeMinutes] before the bus departs. A bus is only
 * considered reachable when the user can get to the stop by its departure
 * time.
 */
object BusScheduleLogic {

    /**
     * When leaving in at most this many minutes, the widget shows a countdown
     * ("Выйти через N мин") instead of the departure time.
     */
    const val LEAVE_SOON_THRESHOLD_MINUTES = 30

    fun status(
        buses: List<Bus>,
        walkingTimeMinutes: Int,
        now: LocalTime
    ): BusStatus {
        if (buses.isEmpty()) return BusStatus.NoBuses

        val nowMinute = now.hour * 60 + now.minute
        val readyMinute = nowMinute + walkingTimeMinutes.coerceAtLeast(0)

        val nextMinute = buses.asSequence()
            .mapNotNull { bus -> ScheduleLogic.parseTime(bus.departureTime) }
            .map { it.hour * 60 + it.minute }
            .filter { it >= readyMinute }
            .minOrNull()
            ?: return BusStatus.NoneToday

        val minutesUntilLeave = nextMinute - readyMinute
        return if (minutesUntilLeave <= LEAVE_SOON_THRESHOLD_MINUTES) {
            BusStatus.LeaveSoon(minutesUntilLeave)
        } else {
            BusStatus.Upcoming(
                LocalTime.of((nextMinute / 60) % 24, nextMinute % 60)
            )
        }
    }
}
