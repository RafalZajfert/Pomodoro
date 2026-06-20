package com.zajfert.pomodoro.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zajfert.pomodoro.data.PomodoroSettings
import com.zajfert.pomodoro.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings = settingsRepository.settingsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            null
        )

    fun onWorkDurationChange(durationMinutes: Long) {
        if (durationMinutes <= 0) return
        viewModelScope.launch {
            settingsRepository.updateWorkDuration(10)//durationMinutes.coerceAtMost(60) * 60)
        }
    }

    fun onShortBreakDurationChange(durationMinutes: Long) {
        if (durationMinutes <= 0) return
        viewModelScope.launch {
            settingsRepository.updateShortBreakDuration(durationMinutes.coerceAtMost(60) * 60)
        }
    }

    fun onLongBreakDurationChange(durationMinutes: Long) {
        if (durationMinutes <= 0) return
        viewModelScope.launch {
            settingsRepository.updateLongBreakDuration(durationMinutes.coerceAtMost(60) * 60)
        }
    }

    fun onKeepScreenOnChange(keepScreenOn: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateKeepScreenOn(keepScreenOn)
        }
    }

    fun onDimScreenChange(dimScreen: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateDimScreen(dimScreen)
        }
    }
}
