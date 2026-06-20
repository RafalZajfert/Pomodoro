package com.zajfert.pomodoro.domain.usecase

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import com.zajfert.pomodoro.R
import com.zajfert.pomodoro.data.ActiveTaskRepository
import com.zajfert.pomodoro.data.PomodoroSettings
import com.zajfert.pomodoro.data.SettingsRepository
import com.zajfert.pomodoro.data.database.TaskDao
import com.zajfert.pomodoro.domain.model.PomodoroState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class PomodoroTimerUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val activeTaskRepository: ActiveTaskRepository,
    private val taskDao: TaskDao
) {

    private val _time = MutableStateFlow(0L)
    val time: StateFlow<Long> = _time.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running.asStateFlow()

    private val _pomodoroState = MutableStateFlow(PomodoroState.WORK)
    val pomodoroState: StateFlow<PomodoroState> = _pomodoroState.asStateFlow()

    private var timerJob: Job? = null
    private var workCycleCount = 0
    private var currentSettings: PomodoroSettings? = null
    private val useCaseScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        useCaseScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                currentSettings = settings
                Log.d("PomodoroTimerUseCase", "Settings changed: $settings")
                if (!running.value) {
                    resetTimerValues()
                }
            }
        }
    }

    private fun resetTimerValues() {
        val newDuration = getDurationForState(pomodoroState.value)
        _duration.value = newDuration
        _time.value = newDuration
    }

    fun startPause() {
        if (running.value) {
            pause()
        } else {
            start()
        }
    }

    private fun start() {
        timerJob?.cancel()
        _running.value = true
        timerJob = useCaseScope.launch {
            if (_time.value <= 0) {
                resetTimerValues()
            }
            while (_time.value > 0) {
                delay(1000.milliseconds)
                _time.value--
            }
            moveToNextState()
        }
    }

    private fun pause() {
        timerJob?.cancel()
        _running.value = false
    }

    fun reset() {
        pause()
        _pomodoroState.value = PomodoroState.WORK
        workCycleCount = 0
        resetTimerValues()
    }

    private fun moveToNextState() {
        useCaseScope.launch {
            if (_pomodoroState.value == PomodoroState.WORK) {
                val activeTaskId = activeTaskRepository.activeTaskIdFlow.first()
                if (activeTaskId != null) {
                    taskDao.incrementCompletedPomodoros(activeTaskId)
                    val task = taskDao.getTaskById(activeTaskId)
                    if (task != null && task.completedPomodoros >= task.pomodoros) {
                        taskDao.updateTask(task.copy(isDone = true))
                        activeTaskRepository.setActiveTaskId(null)
                        playNotificationSound()
                        reset()
                        return@launch
                    }
                }
            }
            continueToNextState()
        }
    }

    private fun continueToNextState() {
        val nextState = when (_pomodoroState.value) {
            PomodoroState.WORK -> {
                workCycleCount++
                if (workCycleCount % 4 == 0) PomodoroState.LONG_BREAK else PomodoroState.SHORT_BREAK
            }
            PomodoroState.SHORT_BREAK, PomodoroState.LONG_BREAK -> PomodoroState.WORK
        }
        _pomodoroState.value = nextState
        playNotificationSound()
        resetTimerValues()
        start()
    }

    private fun playNotificationSound() {
        val mediaPlayer = MediaPlayer.create(context, R.raw.notification)
        mediaPlayer.setOnCompletionListener { it.release() }
        mediaPlayer.start()
    }

    private fun getDurationForState(state: PomodoroState): Long {
        val settings = currentSettings
        if (settings == null) {
            return when (state) {
                PomodoroState.WORK -> 25 * 60L
                PomodoroState.SHORT_BREAK -> 5 * 60L
                PomodoroState.LONG_BREAK -> 15 * 60L
            }
        }
        return when (state) {
            PomodoroState.WORK -> settings.workDuration
            PomodoroState.SHORT_BREAK -> settings.shortBreakDuration
            PomodoroState.LONG_BREAK -> settings.longBreakDuration
        }
    }
}
