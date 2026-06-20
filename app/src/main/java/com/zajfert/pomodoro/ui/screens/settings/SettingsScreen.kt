package com.zajfert.pomodoro.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD
import com.zajfert.pomodoro.data.PomodoroSettings
import com.zajfert.pomodoro.ui.theme.PomodoroTheme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = {
            TopAppBarMMD(
                title = {
                    Text("Settings", style = MaterialTheme.typography.headlineSmall)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        SettingsContent(
            modifier = Modifier
                .fillMaxSize()
                .background(color = MaterialTheme.colorScheme.background)
                .padding(paddingValues),
            settings = settings,
            onWorkDurationChange = { viewModel.onWorkDurationChange(it.toLongOrNull() ?: 0) },
            onShortBreakDurationChange = { viewModel.onShortBreakDurationChange(it.toLongOrNull() ?: 0) },
            onLongBreakDurationChange = { viewModel.onLongBreakDurationChange(it.toLongOrNull() ?: 0) },
            onKeepScreenOnChange = { viewModel.onKeepScreenOnChange(it) },
            onDimScreenChange = { viewModel.onDimScreenChange(it) }
        )
    }
}

@Composable
fun SettingsContent(
    settings: PomodoroSettings?,
    onWorkDurationChange: (String) -> Unit,
    onShortBreakDurationChange: (String) -> Unit,
    onLongBreakDurationChange: (String) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onDimScreenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (settings == null) return
    Column(
        modifier = modifier
            .imePadding()
            .padding(horizontal = 16.dp)
            .verticalScroll(state = rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        DurationInput(
            label = "Work duration (minutes)",
            value = (settings.workDuration / 60).toString(),
            onValueChange = onWorkDurationChange
        )
        Spacer(modifier = Modifier.height(16.dp))
        DurationInput(
            label = "Short break duration (minutes)",
            value = (settings.shortBreakDuration / 60).toString(),
            onValueChange = onShortBreakDurationChange
        )
        Spacer(modifier = Modifier.height(16.dp))
        DurationInput(
            label = "Long break duration (minutes)",
            value = (settings.longBreakDuration / 60).toString(),
            onValueChange = onLongBreakDurationChange
        )
        Spacer(modifier = Modifier.height(24.dp))
        SettingSwitch(
            label = "Keep screen on",
            checked = settings.keepScreenOn,
            onCheckedChange = onKeepScreenOnChange
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingSwitch(
            label = "Dim screen when running",
            checked = settings.dimScreen,
            onCheckedChange = onDimScreenChange
        )

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .width(280.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        SwitchMMD(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun DurationInput(label: String, value: String, onValueChange: (String) -> Unit) {
    var textValue by remember(value) { mutableStateOf(value) }

    LaunchedEffect(textValue) {
        if (textValue != value) {
            delay(500.milliseconds) // Debounce 500ms
            onValueChange(textValue)
        }
    }

    Column(horizontalAlignment = Alignment.Start) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = textValue,
            onValueChange = {
                textValue = it
            },
            shape = RectangleShape,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(280.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    PomodoroTheme {
        SettingsContent(
            settings = PomodoroSettings(25 * 60, 5 * 60, 15 * 60, false, false),
            onWorkDurationChange = {},
            onShortBreakDurationChange = {},
            onLongBreakDurationChange = {},
            onKeepScreenOnChange = {},
            onDimScreenChange = {}
        )
    }
}
