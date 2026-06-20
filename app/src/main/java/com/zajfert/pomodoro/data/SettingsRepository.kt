package com.zajfert.pomodoro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val workDuration = longPreferencesKey("work_duration")
        val shortBreakDuration = longPreferencesKey("short_break_duration")
        val longBreakDuration = longPreferencesKey("long_break_duration")
        val keepScreenOn = booleanPreferencesKey("keep_screen_on")
        val dimScreen = booleanPreferencesKey("dim_screen")
    }

    val settingsFlow = context.dataStore.data.map { preferences ->
        PomodoroSettings(
            workDuration = preferences[Keys.workDuration] ?: (25 * 60L),
            shortBreakDuration = preferences[Keys.shortBreakDuration] ?: (5 * 60L),
            longBreakDuration = preferences[Keys.longBreakDuration] ?: (15 * 60L),
            keepScreenOn = preferences[Keys.keepScreenOn] ?: true,
            dimScreen = preferences[Keys.dimScreen] ?: true
        )
    }

    suspend fun updateWorkDuration(durationSeconds: Long) {
        context.dataStore.edit { settings ->
            settings[Keys.workDuration] = durationSeconds
        }
    }

    suspend fun updateShortBreakDuration(durationSeconds: Long) {
        context.dataStore.edit { settings ->
            settings[Keys.shortBreakDuration] = durationSeconds
        }
    }

    suspend fun updateLongBreakDuration(durationSeconds: Long) {
        context.dataStore.edit { settings ->
            settings[Keys.longBreakDuration] = durationSeconds
        }
    }

    suspend fun updateKeepScreenOn(keepScreenOn: Boolean) {
        context.dataStore.edit { settings ->
            settings[Keys.keepScreenOn] = keepScreenOn
        }
    }

    suspend fun updateDimScreen(dimScreen: Boolean) {
        context.dataStore.edit { settings ->
            settings[Keys.dimScreen] = dimScreen
        }
    }
}

data class PomodoroSettings(
    val workDuration: Long,
    val shortBreakDuration: Long,
    val longBreakDuration: Long,
    val keepScreenOn: Boolean,
    val dimScreen: Boolean
)
