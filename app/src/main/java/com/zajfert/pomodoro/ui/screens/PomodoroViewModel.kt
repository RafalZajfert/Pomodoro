package com.zajfert.pomodoro.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zajfert.pomodoro.data.PomodoroSettings
import com.zajfert.pomodoro.data.SettingsRepository
import com.zajfert.pomodoro.domain.usecase.FormatTimeUseCase
import com.zajfert.pomodoro.domain.usecase.PomodoroTimerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    private val pomodoroTimerUseCase: PomodoroTimerUseCase,
    private val formatTimeUseCase: FormatTimeUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings = settingsRepository.settingsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            PomodoroSettings(25 * 60L, 5 * 60L, 15 * 60L, false, false)
        )

    val formattedTime = pomodoroTimerUseCase.time
        .map { formatTimeUseCase(it) }
        .stateIn(viewModelScope, SharingStarted.Lazily, formatTimeUseCase(pomodoroTimerUseCase.time.value))

    val timerRunning = pomodoroTimerUseCase.running
        .stateIn(viewModelScope, SharingStarted.Lazily, pomodoroTimerUseCase.running.value)

    val pomodoroState = pomodoroTimerUseCase.pomodoroState
        .stateIn(viewModelScope, SharingStarted.Lazily, pomodoroTimerUseCase.pomodoroState.value)

    val progress = combine(pomodoroTimerUseCase.time, pomodoroTimerUseCase.duration) { time, duration ->
        if (duration == 0L) 0f else time.toFloat() / duration.toFloat()
    }.stateIn(viewModelScope, SharingStarted.Lazily, 1f)


    fun onStartPause() {
        pomodoroTimerUseCase.startPause()
    }

    fun onReset() {
        pomodoroTimerUseCase.reset()
    }

}
