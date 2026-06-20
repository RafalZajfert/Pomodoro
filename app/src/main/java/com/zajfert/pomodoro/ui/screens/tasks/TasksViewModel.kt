package com.zajfert.pomodoro.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zajfert.pomodoro.data.ActiveTaskRepository
import com.zajfert.pomodoro.data.TasksRepository
import com.zajfert.pomodoro.data.database.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val tasksRepository: TasksRepository,
    private val activeTaskRepository: ActiveTaskRepository
) : ViewModel() {

    val tasksUiModel = combine(
        tasksRepository.getAllTasks(),
        activeTaskRepository.activeTaskIdFlow
    ) { tasks, activeTaskId ->
        TasksUiModel(
            tasks = tasks,
            activeTask = tasks.find { it.id == activeTaskId }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasksUiModel())

    fun onAddTask(description: String, pomodoros: Int) {
        viewModelScope.launch {
            tasksRepository.insertTask(Task(description = description, pomodoros = pomodoros.coerceAtLeast(1)))
        }
    }

    fun onTaskCheckedChange(task: Task, isChecked: Boolean) {
        viewModelScope.launch {
            tasksRepository.updateTask(task.copy(isDone = isChecked))
            if (isChecked && task.id == tasksUiModel.value.activeTask?.id) {
                activeTaskRepository.setActiveTaskId(null)
            }
        }
    }

    fun onDeleteTask(task: Task) {
        viewModelScope.launch {
            tasksRepository.deleteTask(task)
            if (task.id == tasksUiModel.value.activeTask?.id) {
                activeTaskRepository.setActiveTaskId(null)
            }
        }
    }

    fun onTaskSelected(task: Task) {
        if (task.id == tasksUiModel.value.activeTask?.id) {
            viewModelScope.launch {
                activeTaskRepository.setActiveTaskId(null)
            }
            return
        }

        if (task.isDone || task.completedPomodoros >= task.pomodoros) return

        viewModelScope.launch {
            activeTaskRepository.setActiveTaskId(task.id)
        }
    }

    fun onAddPomodoro(task: Task) {
        viewModelScope.launch {
            tasksRepository.updateTask(task.copy(pomodoros = task.pomodoros + 1))
        }
    }

    fun onResetPomodoros(task: Task) {
        viewModelScope.launch {
            tasksRepository.resetCompletedPomodoros(task)
        }
    }
}

data class TasksUiModel(
    val tasks: List<Task> = emptyList(),
    val activeTask: Task? = null
)
