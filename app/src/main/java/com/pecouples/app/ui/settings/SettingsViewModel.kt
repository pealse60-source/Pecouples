package com.pecouples.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pecouples.app.PecouplesApp
import com.pecouples.app.data.local.dao.BusDao
import com.pecouples.app.data.local.dao.SubjectDao
import com.pecouples.app.data.local.entity.Bus
import com.pecouples.app.data.schedule.DefaultSchedule
import com.pecouples.app.data.settings.SettingsRepository
import com.pecouples.app.widget.WidgetUpdateScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class SettingsUiState(
    val semesterStart: LocalDate = SettingsRepository.DEFAULT_SEMESTER_START,
    val walkingTimeMinutes: Int = SettingsRepository.DEFAULT_WALKING_TIME_MINUTES,
    val subgroup: Int = SettingsRepository.DEFAULT_SUBGROUP,
    val highlightColor: String = SettingsRepository.DEFAULT_HIGHLIGHT_COLOR,
    val buses: List<Bus> = emptyList(),
    val isLoading: Boolean = true
)

class SettingsViewModel(
    private val application: PecouplesApp,
    private val settingsRepository: SettingsRepository,
    private val busDao: BusDao,
    private val subjectDao: SubjectDao
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        busDao.observeAll()
    ) { settings, buses ->
        SettingsUiState(
            semesterStart = settings.semesterStart,
            walkingTimeMinutes = settings.walkingTimeMinutes,
            subgroup = settings.subgroup,
            highlightColor = settings.highlightColor,
            buses = buses,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = SettingsUiState()
    )

    fun setSemesterStart(date: LocalDate) {
        viewModelScope.launch {
            settingsRepository.setSemesterStart(date)
            refreshWidgets()
        }
    }

    fun setWalkingTimeMinutes(minutes: Int) {
        if (minutes < 0) return
        viewModelScope.launch {
            settingsRepository.setWalkingTimeMinutes(minutes)
            refreshWidgets()
        }
    }

    fun setSubgroup(subgroup: Int) {
        if (subgroup !in SettingsRepository.MIN_SUBGROUP..SettingsRepository.MAX_SUBGROUP) {
            return
        }
        viewModelScope.launch {
            settingsRepository.setSubgroup(subgroup)
            refreshWidgets()
        }
    }

    fun setHighlightColor(hex: String) {
        if (SettingsRepository.normalizeHighlightColor(hex) == null) return
        viewModelScope.launch {
            settingsRepository.setHighlightColor(hex)
            refreshWidgets()
        }
    }

    fun addBus(hour: Int, minute: Int) {
        viewModelScope.launch {
            val departureTime = LocalTime.of(hour, minute).format(BusTimeFormatter)
            if (busDao.getByTime(departureTime) == null) {
                busDao.insert(Bus(departureTime = departureTime))
                refreshWidgets()
            }
        }
    }

    fun deleteBus(bus: Bus) {
        viewModelScope.launch {
            busDao.delete(bus)
            refreshWidgets()
        }
    }

    fun loadDefaultSchedule() {
        viewModelScope.launch {
            subjectDao.replaceAll(DefaultSchedule.subjects)
            refreshWidgets()
        }
    }

    private suspend fun refreshWidgets() {
        try {
            WidgetUpdateScheduler.updateNow(application)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // Widget refresh is best-effort and must not break settings.
        }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L
        private val BusTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PecouplesApp
                SettingsViewModel(
                    application = application,
                    settingsRepository = application.settingsRepository,
                    busDao = application.database.busDao(),
                    subjectDao = application.database.subjectDao()
                )
            }
        }
    }
}
