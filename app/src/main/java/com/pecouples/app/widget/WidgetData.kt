package com.pecouples.app.widget

import com.pecouples.app.PecouplesApp
import com.pecouples.app.data.local.entity.Bus
import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.data.settings.AppSettings
import com.pecouples.app.domain.BusScheduleLogic
import com.pecouples.app.domain.BusStatus
import com.pecouples.app.domain.ScheduleLogic
import com.pecouples.app.domain.ScheduleOverrides
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime

/** Number of lessons the widget can show without becoming too tall. */
internal const val WIDGET_LESSONS_LIMIT = 3

/**
 * Immutable snapshot rendered by the widget.
 */
internal data class WidgetData(
    val lessons: List<Subject>,
    val currentSubjectId: Long?,
    val totalLessons: Int,
    val weekNumber: Int,
    val isEvenWeek: Boolean,
    val busStatus: BusStatus,
    val highlightColor: String
)

/**
 * Builds the widget snapshot from raw database data at the given [now].
 *
 * Only lessons for today and the current week parity are shown. If a lesson
 * is ongoing, the visible window starts with it so the highlight is always on
 * screen.
 */
internal fun buildWidgetData(
    subjects: List<Subject>,
    buses: List<Bus>,
    settings: AppSettings,
    now: LocalDateTime,
    overrides: List<ScheduleOverride> = emptyList()
): WidgetData {
    val date = now.toLocalDate()
    val evenWeek = ScheduleLogic.isEvenWeek(settings.semesterStart, date)
    val todaySubjects = ScheduleOverrides.effectiveSubjects(
        subjects = subjects,
        overrides = overrides,
        date = date,
        evenWeek = evenWeek,
        subgroup = settings.subgroup
    )
    val currentIndex = todaySubjects.indexOfFirst {
        ScheduleLogic.isOngoing(it, now.toLocalTime())
    }
    val windowStart = if (currentIndex >= 0) currentIndex else 0
    val visibleLessons = todaySubjects
        .drop(windowStart)
        .take(WIDGET_LESSONS_LIMIT)

    return WidgetData(
        lessons = visibleLessons,
        currentSubjectId = todaySubjects.getOrNull(currentIndex)?.id,
        totalLessons = todaySubjects.size,
        weekNumber = ScheduleLogic.weekNumber(settings.semesterStart, date),
        isEvenWeek = evenWeek,
        busStatus = BusScheduleLogic.status(
            buses = buses,
            walkingTimeMinutes = settings.walkingTimeMinutes,
            now = now.toLocalTime()
        ),
        highlightColor = settings.highlightColor
    )
}

/**
 * Emits a fresh widget snapshot whenever the schedule, date overrides, buses
 * or settings change.
 */
internal fun widgetDataFlow(app: PecouplesApp): Flow<WidgetData> = combine(
    app.database.subjectDao().observeAll(),
    app.database.scheduleOverrideDao().observeAll(),
    app.database.busDao().observeAll(),
    app.settingsRepository.settings
) { subjects, overrides, buses, settings ->
    buildWidgetData(
        subjects = subjects,
        overrides = overrides,
        buses = buses,
        settings = settings,
        now = LocalDateTime.now()
    )
}

/** One-shot load used before the widget composition starts observing flows. */
internal suspend fun loadWidgetData(app: PecouplesApp): WidgetData = buildWidgetData(
    subjects = app.database.subjectDao().getAll(),
    overrides = app.database.scheduleOverrideDao().getAll(),
    buses = app.database.busDao().getAll(),
    settings = app.settingsRepository.settings.first(),
    now = LocalDateTime.now()
)
