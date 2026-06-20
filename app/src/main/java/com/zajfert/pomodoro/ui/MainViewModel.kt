package com.zajfert.pomodoro.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zajfert.pomodoro.data.ActiveTaskRepository
import com.zajfert.pomodoro.data.TasksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    tasksRepository: TasksRepository,
    activeTaskRepository: ActiveTaskRepository
) : ViewModel() {

    val allTasks = tasksRepository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTask = combine(
        allTasks,
        activeTaskRepository.activeTaskIdFlow
    ) { tasks, activeTaskId ->
        tasks.find { it.id == activeTaskId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

}
