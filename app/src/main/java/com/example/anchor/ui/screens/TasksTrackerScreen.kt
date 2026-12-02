package com.example.anchor.ui.screens



import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.ui.viewmodel.TaskViewModel
import com.example.anchor.ui.provider.AppViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.anchor.data.local.entity.TaskEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksTrackerScreen(
    navController: NavController? = null,
    viewModel: TaskViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.taskUiState.collectAsState()
    var showCompleted by remember { mutableStateOf(false) }
    var newTaskText by remember { mutableStateOf("") }

    val activeTasks = uiState.taskList.filter { !it.isCompleted }
    val completedTasks = uiState.taskList.filter { it.isCompleted }

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 3) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController?.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(24.dp))
                }
                Text("Task Tracker", style = Typography.titleLarge)
                Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(24.dp))
            }

            // Quick Add Task
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    placeholder = { Text("Add a focused task...") },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
                Button(
                    onClick = {
                        if (newTaskText.isNotBlank()) {
                            viewModel.addTask(newTaskText.trim())
                            newTaskText = ""
                        }
                    },
                    enabled = newTaskText.isNotBlank(),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Add", style = Typography.labelLarge, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
            }

            // Active Tasks Section
            ActiveTasksSection(
                activeTasks = activeTasks,
                onToggle = { task, completed ->
                    viewModel.toggleTaskCompletion(task)
                },
                onDelete = { task ->
                    viewModel.deleteTask(task)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Completed Tasks Section (Collapsible)
            CompletedTasksSection(
                completedTasks = completedTasks,
                showCompleted = showCompleted,
                onToggleShow = { showCompleted = !showCompleted },
                onRestore = { task ->
                    viewModel.toggleTaskCompletion(task)
                }
            )
        }
    }
}

@Composable
fun ActiveTasksSection(
    activeTasks: List<TaskEntity>,
    onToggle: (TaskEntity, Boolean) -> Unit,
    onDelete: (TaskEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Active", style = Typography.titleMedium)
            Text(
                "${activeTasks.size} ${if (activeTasks.size == 1) "task" else "tasks"}",
                style = Typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (activeTasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text("No active tasks", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Add one above to get started", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activeTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        isCompleted = false,
                        onToggle = { onToggle(task, true) },
                        onDelete = { onDelete(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun CompletedTasksSection(
    completedTasks: List<TaskEntity>,
    showCompleted: Boolean,
    onToggleShow: () -> Unit,
    onRestore: (TaskEntity) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Completed (${completedTasks.size})", style = Typography.labelLarge)
                IconButton(onClick = onToggleShow) {
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = if (showCompleted) "Collapse" else "Expand",
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(if (showCompleted) 180f else 0f)
                    )
                }
            }

            if (showCompleted && completedTasks.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(completedTasks, key = { it.id }) { task ->
                        TaskItem(
                            task = task,
                            isCompleted = true,
                            onToggle = { onRestore(task) },
                            onDelete = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: TaskEntity,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Toggle Button
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.secondary else Color.Transparent,
                            shape = CircleShape
                        )
                        .border(
                            width = if (isCompleted) 0.dp else 2.dp,
                            color = if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .clickable(onClick = onToggle),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = "Completed", tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        task.title,
                        style = Typography.bodyLarge,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        if (isCompleted) "Done at ${null?.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) ?: ""}" else "Added",
                        style = Typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Previews
@Preview(showSystemUi = true, name = "Tasks - Light")
@Composable
fun TasksLightPreview() {
    AnchorTheme(darkTheme = false) {
        TasksTrackerScreen(navController = null)
    }
}

@Preview(showSystemUi = true, name = "Tasks - Dark")
@Composable
fun TasksDarkPreview() {
    AnchorTheme(darkTheme = true) {
        TasksTrackerScreen(navController = null)
    }
}
