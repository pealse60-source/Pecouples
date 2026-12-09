package com.pecouples.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pecouples.app.PecouplesApp
import com.pecouples.app.data.local.dao.ScheduleOverrideDao
import com.pecouples.app.data.local.dao.SubjectDao
import com.pecouples.app.data.local.entity.Subject
import com.pecouples.app.data.settings.SettingsRepository
import com.pecouples.app.domain.ScheduleLogic
import com.pecouples.app.domain.ScheduleOverrides
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZonedDateTime

data class MainUiState(
    val date: LocalDate = LocalDate.now(),
    val weekNumber: Int = 1,
    val isEvenWeek: Boolean = false,
    val semesterStart: LocalDate = SettingsRepository.DEFAULT_SEMESTER_START,
    val subjects: List<Subject> = emptyList(),
    val currentSubjectId: Long? = null,
    val highlightColor: String = SettingsRepository.DEFAULT_HIGHLIGHT_COLOR
)

class MainViewModel(
    private val subjectDao: SubjectDao,
    private val overrideDao: ScheduleOverrideDao,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    /**
     * Emits immediately and then every 30 seconds, so the "current subject"
     * highlight and the date/week update without reopening the screen.
     */
    private val timeTicker = flow {
        while (true) {
            emit(ZonedDateTime.now())
            delay(TICK_INTERVAL_MS)
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        subjectDao.observeAll(),
        overrideDao.observeAll(),
        settingsRepository.settings,
        timeTicker
    ) { subjects, overrides, settings, now ->
        val date = now.toLocalDate()
        val semesterStart = settings.semesterStart
        val evenWeek = ScheduleLogic.isEvenWeek(semesterStart, date)
        val todaySubjects = ScheduleOverrides.effectiveSubjects(
            subjects = subjects,
            overrides = overrides,
            date = date,
            evenWeek = evenWeek,
            subgroup = settings.subgroup
        )
        val currentSubject = todaySubjects.firstOrNull {
            ScheduleLogic.isOngoing(it, now.toLocalTime())
        }

        MainUiState(
            date = date,
            weekNumber = ScheduleLogic.weekNumber(semesterStart, date),
            isEvenWeek = evenWeek,
            semesterStart = semesterStart,
            subjects = todaySubjects,
            currentSubjectId = currentSubject?.id,
            highlightColor = settings.highlightColor
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = MainUiState(semesterStart = SettingsRepository.DEFAULT_SEMESTER_START)
    )

    companion object {
        private const val TICK_INTERVAL_MS = 30_000L
        private const val STOP_TIMEOUT_MS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PecouplesApp
                MainViewModel(
                    subjectDao = application.database.subjectDao(),
                    overrideDao = application.database.scheduleOverrideDao(),
                    settingsRepository = application.settingsRepository
                )
            }
        }
    }
}
