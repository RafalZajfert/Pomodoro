package com.zajfert.pomodoro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.activeTaskDataStore: DataStore<Preferences> by preferencesDataStore(name = "active_task")

@Singleton
class ActiveTaskRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val activeTaskId = intPreferencesKey("active_task_id")
    }

    val activeTaskIdFlow = context.activeTaskDataStore.data.map { preferences ->
        preferences[Keys.activeTaskId]
    }

    suspend fun setActiveTaskId(taskId: Int?) {
        context.activeTaskDataStore.edit { settings ->
            if (taskId == null) {
                settings.remove(Keys.activeTaskId)
            } else {
                settings[Keys.activeTaskId] = taskId
            }
        }
    }
}
