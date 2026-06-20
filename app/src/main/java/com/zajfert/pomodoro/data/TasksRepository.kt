package com.zajfert.pomodoro.data

import com.zajfert.pomodoro.data.database.Task
import com.zajfert.pomodoro.data.database.TaskDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TasksRepository @Inject constructor(private val taskDao: TaskDao) {
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun resetCompletedPomodoros(task: Task) {
        taskDao.resetCompletedPomodoros(task.id)
    }
}
