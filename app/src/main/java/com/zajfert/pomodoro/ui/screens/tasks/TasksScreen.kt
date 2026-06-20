package com.zajfert.pomodoro.ui.screens.tasks

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.FloatingActionButtonMMD
import com.mudita.mmd.components.checkbox.CheckboxMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD
import com.zajfert.pomodoro.data.database.Task
import com.zajfert.pomodoro.ui.theme.PomodoroTheme

@Composable
fun TasksScreen(
    onBack: () -> Unit,
    viewModel: TasksViewModel = hiltViewModel()
) {
    val uiModel by viewModel.tasksUiModel.collectAsState()

    TasksContent(
        uiModel = uiModel,
        onBack = onBack,
        onAddTask = { description, pomodoros -> viewModel.onAddTask(description, pomodoros) },
        onTaskCheckedChange = { task, isChecked -> viewModel.onTaskCheckedChange(task, isChecked) },
        onDeleteTask = { task -> viewModel.onDeleteTask(task) },
        onTaskSelected = { task -> viewModel.onTaskSelected(task) },
        onAddPomodoro = { task -> viewModel.onAddPomodoro(task) },
        onResetPomodoros = { task -> viewModel.onResetPomodoros(task) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksContent(
    uiModel: TasksUiModel,
    onBack: () -> Unit,
    onAddTask: (String, Int) -> Unit,
    onTaskCheckedChange: (Task, Boolean) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onTaskSelected: (Task) -> Unit,
    onAddPomodoro: (Task) -> Unit,
    onResetPomodoros: (Task) -> Unit
) {
    var showAddScreen by remember { mutableStateOf(false) }

    if (showAddScreen) {
        AddTaskScreen(
            onDismiss = { showAddScreen = false },
            onAddTask = { description, pomodoros ->
                onAddTask(description, pomodoros)
                showAddScreen = false
            }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBarMMD(
                    title = {
                        Text("Tasks", style = MaterialTheme.typography.headlineSmall)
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
            },
            floatingActionButton = {
                FloatingActionButtonMMD(onClick = { showAddScreen = true }) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        ) { padding ->
            LazyColumnMMD(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                        isScrollbarVisible = false,
            ) {
                items(uiModel.tasks) { task ->
                    TaskItem(
                        task = task,
                        isActive = task.id == uiModel.activeTask?.id,
                        onCheckedChange = { isChecked -> onTaskCheckedChange(task, isChecked) },
                        onDelete = { onDeleteTask(task) },
                        onSelected = { onTaskSelected(task) },
                        onAddPomodoro = { onAddPomodoro(task) },
                        onResetPomodoros = { onResetPomodoros(task) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: Task,
    isActive: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onSelected: () -> Unit,
    onAddPomodoro: () -> Unit,
    onResetPomodoros: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelected)
            .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CheckboxMMD(checked = task.isDone, onCheckedChange = onCheckedChange)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(task.description, fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal)
            Text(
                "Pomodoros: ${task.completedPomodoros}/${task.pomodoros}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .border(width = 1.5.dp, color = MaterialTheme.colorScheme.primary)
                .clickable { onAddPomodoro() },
            contentAlignment = Alignment.Center
        ) {
            Text("+1", style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .border(width = 1.5.dp, color = MaterialTheme.colorScheme.primary)
                .clickable { onResetPomodoros() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Filled.RestartAlt,
                contentDescription = "Restart"
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .border(width = 1.5.dp, color = MaterialTheme.colorScheme.primary)
                .clickable { onDelete() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(onDismiss: () -> Unit, onAddTask: (String, Int) -> Unit) {
    var description by remember { mutableStateOf("") }
    var pomodoros by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBarMMD(
                title = {
                    Text("Add Task", style = MaterialTheme.typography.headlineSmall)
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                },
                actions = {
                    ButtonMMD(
                        onClick = { onAddTask(description, pomodoros.toIntOrNull() ?: 1) },
                        shape = RectangleShape,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Column(horizontalAlignment = Alignment.Start) {
                Text("Description", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    shape = RectangleShape,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.Start) {
                Text("Pomodoros", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = pomodoros,
                    onValueChange = { pomodoros = it },
                    shape = RectangleShape,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TasksScreenPreview() {
    PomodoroTheme {
        TasksContent(
            uiModel = TasksUiModel(
                tasks = listOf(
                    Task(id = 1, description = "Task 1", pomodoros = 3, completedPomodoros = 1),
                    Task(id = 2, description = "Task 2", pomodoros = 1, isDone = true)
                ),
                activeTask = Task(id = 1, description = "Task 1", pomodoros = 3, completedPomodoros = 1)
            ),
            onAddTask = { _, _ -> },
            onTaskCheckedChange = { _, _ -> },
            onDeleteTask = {},
            onTaskSelected = {},
            onAddPomodoro = {},
            onResetPomodoros = {},
            onBack = {}
        )
    }
}
