package com.pecouples.app.ui.overrides

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pecouples.app.PecouplesApp
import com.pecouples.app.data.local.dao.ScheduleOverrideDao
import com.pecouples.app.data.local.dao.SubjectDao
import com.pecouples.app.data.local.entity.ScheduleOverride
import com.pecouples.app.data.settings.SettingsRepository
import com.pecouples.app.domain.DayLesson
import com.pecouples.app.domain.ScheduleLogic
import com.pecouples.app.domain.ScheduleOverrides
import com.pecouples.app.widget.WidgetUpdateScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class OverridesUiState(
    val date: LocalDate = LocalDate.now(),
    val weekNumber: Int = 1,
    val isEvenWeek: Boolean = false,
    val lessons: List<DayLesson> = emptyList(),
    val isLoading: Boolean = true
)

class OverridesViewModel(
    private val application: PecouplesApp,
    private val settingsRepository: SettingsRepository,
    private val subjectDao: SubjectDao,
    private val overrideDao: ScheduleOverrideDao
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<OverridesUiState> = combine(
        subjectDao.observeAll(),
        overrideDao.observeAll(),
        settingsRepository.settings,
        selectedDate
    ) { subjects, overrides, settings, date ->
        val evenWeek = ScheduleLogic.isEvenWeek(settings.semesterStart, date)
        OverridesUiState(
            date = date,
            weekNumber = ScheduleLogic.weekNumber(settings.semesterStart, date),
            isEvenWeek = evenWeek,
            lessons = ScheduleOverrides.dayLessons(
                subjects = subjects,
                overrides = overrides,
                date = date,
                evenWeek = evenWeek,
                subgroup = settings.subgroup
            ),
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = OverridesUiState()
    )

    fun setDate(date: LocalDate) {
        selectedDate.value = date
    }

    /** Saves a replacement for [pairNumber] on the selected date. */
    fun saveOverride(
        pairNumber: Int,
        subjectName: String,
        room: String,
        lesson1Time: String,
        lesson2Time: String
    ) {
        val name = subjectName.trim()
        val first = lesson1Time.trim()
        val second = lesson2Time.trim()
        if (name.isEmpty() || !isValidRange(first) || !isValidRange(second)) return

        viewModelScope.launch {
            overrideDao.upsert(
                ScheduleOverride(
                    dateString = ScheduleOverrides.dateKey(selectedDate.value),
                    pairNumber = pairNumber,
                    subjectName = name,
                    room = room.trim(),
                    lesson1Time = first,
                    lesson2Time = second,
                    isCanceled = false
                )
            )
            refreshWidgets()
        }
    }

    /** Cancels [lesson] for the selected date. */
    fun cancelLesson(lesson: DayLesson) {
        viewModelScope.launch {
            overrideDao.upsert(
                ScheduleOverride(
                    dateString = ScheduleOverrides.dateKey(selectedDate.value),
                    pairNumber = lesson.pairNumber,
                    subjectName = lesson.name,
                    room = lesson.room,
                    lesson1Time = lesson.lesson1Time,
                    lesson2Time = lesson.lesson2Time,
                    isCanceled = true
                )
            )
            refreshWidgets()
        }
    }

    /** Removes the override, restoring the standard pair for the date. */
    fun resetLesson(lesson: DayLesson) {
        viewModelScope.launch {
            overrideDao.delete(
                ScheduleOverrides.dateKey(selectedDate.value),
                lesson.pairNumber
            )
            refreshWidgets()
        }
    }

    private suspend fun refreshWidgets() {
        try {
            WidgetUpdateScheduler.updateNow(application)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // Widget refresh is best-effort and must not break editing.
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        /** Accepts a "HH:mm-HH:mm" range with two parseable times. */
        fun isValidRange(value: String): Boolean {
            val parts = value.split("-")
            if (parts.size != 2) return false
            return ScheduleLogic.parseTime(parts[0]) != null &&
                ScheduleLogic.parseTime(parts[1]) != null
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PecouplesApp
                OverridesViewModel(
                    application = application,
                    settingsRepository = application.settingsRepository,
                    subjectDao = application.database.subjectDao(),
                    overrideDao = application.database.scheduleOverrideDao()
                )
            }
        }
    }
}
