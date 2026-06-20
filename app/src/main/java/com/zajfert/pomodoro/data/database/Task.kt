package com.zajfert.pomodoro.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val description: String,
    val pomodoros: Int,
    val completedPomodoros: Int = 0,
    val priority: Int = 0,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
