package com.zajfert.pomodoro.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.zajfert.pomodoro.data.PomodoroSettings
import com.zajfert.pomodoro.data.database.Task
import com.zajfert.pomodoro.domain.model.PomodoroState
import com.zajfert.pomodoro.ui.MainViewModel
import com.zajfert.pomodoro.ui.theme.PomodoroTheme

@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel = hiltViewModel(),
    mainViewModel: MainViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToTasks: () -> Unit
) {
    val formattedTime by viewModel.formattedTime.collectAsState()
    val timerRunning by viewModel.timerRunning.collectAsState()
    val pomodoroState by viewModel.pomodoroState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val activeTask by mainViewModel.activeTask.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val context = LocalContext.current
    val window = (context as? Activity)?.window

    DisposableEffect(settings.keepScreenOn, timerRunning) {
        if (settings.keepScreenOn && timerRunning) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(settings.dimScreen, timerRunning) {
        if (settings.dimScreen && timerRunning) {
            val params = window?.attributes
            params?.screenBrightness = 0f
            window?.attributes = params
        }
        onDispose {
            val params = window?.attributes
            params?.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window?.attributes = params
        }
    }

    Scaffold { paddingValues ->
        PomodoroContent(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            settings = settings,
            formattedTime = formattedTime,
            timerRunning = timerRunning,
            pomodoroState = pomodoroState,
            progress = progress,
            activeTask = activeTask,
            onStartPause = viewModel::onStartPause,
            onReset = viewModel::onReset,
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToTasks = onNavigateToTasks
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroContent(
    formattedTime: String,
    settings: PomodoroSettings,
    timerRunning: Boolean,
    pomodoroState: PomodoroState,
    progress: Float,
    activeTask: Task?,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTasks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        // Top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateToSettings) {
                Icon(imageVector = Icons.Outlined.Settings, contentDescription = "Settings")
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = pomodoroState.name.replace('_', ' ').uppercase(), style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = activeTask?.description ?: "", style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                )
            )
            Spacer(modifier = Modifier.height(26.dp))

            Timer(progress, formattedTime)

            Spacer(modifier = Modifier.height(26.dp))
            Row {
                ButtonMMD(
                    onClick = onStartPause,
                    shape = RectangleShape,
                    modifier = Modifier.defaultMinSize(minWidth = 120.dp, minHeight = 42.dp)
                ) {
                    Text((if (timerRunning) "Pause" else "Start").uppercase(), fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedButtonMMD(
                    onClick = onReset,
                    shape = RectangleShape,
                    modifier = Modifier.defaultMinSize(minWidth = 120.dp, minHeight = 42.dp)
                ) {
                    Text("Reset".uppercase(), fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
            OutlinedButtonMMD(
                onClick = onNavigateToTasks,
                shape = RectangleShape,
                modifier = Modifier.defaultMinSize(minWidth = 160.dp, minHeight = 42.dp)
            ) {
                Text("Tasks".uppercase(), fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(21.dp))
            Text(
                "${settings.workDuration/60} min work · ${settings.shortBreakDuration/60} min break",
                style = TextStyle(fontSize = 14.sp),
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun Timer(progress: Float, formattedTime: String) {
    val trackColor = MaterialTheme.colorScheme.background
    val progressColor = MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .scale(scaleX = -1f, scaleY = 1f)
        ) {
            val strokeWidthPx = 8.dp.toPx()
            // Track
            drawCircle(
                color = trackColor,
                style = Stroke(width = strokeWidthPx)
            )
            // Progress
            drawArc(
                color = progressColor,
                startAngle = 270f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = formattedTime, style = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroScreenPreview() {
    PomodoroTheme {
        PomodoroContent(
            "25:00",
            PomodoroSettings(
                workDuration = 25,
                shortBreakDuration = 5,
                longBreakDuration = 25,
                keepScreenOn = false,
                dimScreen = false
            ),
            false,
            PomodoroState.WORK,
            1f,
            null,
            {},
            {},
            {},
            {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroScreenPreviewWithTask() {
    val task = Task(description = "My awesome task", pomodoros = 3)
    PomodoroTheme {
        PomodoroContent(
            "12:34",
            PomodoroSettings(
                workDuration = 25,
                shortBreakDuration = 5,
                longBreakDuration = 25,
                keepScreenOn = true,
                dimScreen = true,
            ),
            true,
            PomodoroState.WORK,
            0.5f,
            task,
            {},
            {},
            {},
            {},
        )
    }
}
