package com.example.anchor.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.anchor.data.local.entity.TaskEntity
import com.example.anchor.ui.provider.AppViewModelProvider
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.ui.viewmodel.TaskViewModel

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

    val isDark = isSystemInDarkTheme()

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 3) },
        containerColor = Color.Transparent,
        modifier = Modifier.avenBackground(isDark)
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
                    .padding(top = 24.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(
                                color = if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Custom Aven icon placeholder
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Aven Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        "Aven", 
                        style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Profile button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { /* Go to profile */ },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Task Tracker",
                    style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Focus on what matters today",
                    style = Typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Add Task form approach from HTML
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), // mapped from gutter-sm
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    textStyle = Typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (newTaskText.isNotBlank()) {
                            viewModel.addTask(newTaskText.trim())
                            newTaskText = ""
                        }
                    }),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(
                                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (newTaskText.isEmpty()) {
                                Text(
                                    "Add a focused task...",
                                    style = Typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            innerTextField()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable {
                            if (newTaskText.isNotBlank()) {
                                viewModel.addTask(newTaskText.trim())
                                newTaskText = ""
                            }
                        }
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Add", 
                        style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            // Active Tasks Section
            ActiveTasksSection(
                activeTasks = activeTasks,
                isDark = isDark,
                onToggle = { task, _ -> viewModel.toggleTaskCompletion(task) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Completed Tasks Section
            CompletedTasksSection(
                completedTasks = completedTasks,
                showCompleted = showCompleted,
                isDark = isDark,
                onToggleShow = { showCompleted = !showCompleted },
                onRestore = { task -> viewModel.toggleTaskCompletion(task) }
            )
        }
    }
}

@Composable
fun ActiveTasksSection(
    activeTasks: List<TaskEntity>,
    isDark: Boolean,
    onToggle: (TaskEntity, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Active", 
                style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                "${activeTasks.size} tasks",
                style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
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
                Text(
                    "No active tasks", 
                    style = Typography.bodyMedium, 
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp), // gutter-sm is 8px
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activeTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        isCompleted = false,
                        isDark = isDark,
                        onToggle = { onToggle(task, true) }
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
    isDark: Boolean,
    onToggleShow: () -> Unit,
    onRestore: (TaskEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp)
                )
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleShow)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Completed (${completedTasks.size})", 
                    style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (showCompleted) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (showCompleted) 180f else 0f)
                )
            }
        }

        if (showCompleted && completedTasks.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp), // gutter-sm is 8px
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                items(completedTasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        isCompleted = true,
                        isDark = isDark,
                        onToggle = { onRestore(task) }
                    )
                }
            }
        }
    }
}

@Composable
fun TaskItem(
    task: TaskEntity,
    isCompleted: Boolean,
    isDark: Boolean,
    onToggle: () -> Unit
) {
    // Glassmorphism background mapping exactly from HTML
    // bg-light-surface-container-low/70 or dark:bg-dark-surface-container/70
    val bgColor = if (isCompleted) {
        if (isDark) MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f) // HTML: dark-surface-container/70
        else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f) // HTML: light-surface-container-low/70
    } else {
        if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) // HTML: dark-surface-container-low/75
        else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f) // HTML: light-surface-container-lowest/80
    }
    
    val borderColor = if (isCompleted) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Toggle Button (transparent border when active, solid when completed)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        if (isCompleted) MaterialTheme.colorScheme.secondary else Color.Transparent,
                        shape = CircleShape
                    )
                    .border(
                        width = if (isCompleted) 0.dp else 2.dp,
                        color = if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check, 
                        contentDescription = "Restore", 
                        tint = MaterialTheme.colorScheme.onSecondary, 
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check, 
                        contentDescription = "Complete", 
                        tint = Color.Transparent, 
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = task.title,
                    style = Typography.bodyLarge.copy(fontSize = 16.sp),
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isCompleted) "Done" else "Focus",
                    style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}



@Preview(showSystemUi = true, name = "Tasks - Light")
@Composable
fun TasksLightPreview() {
    AnchorTheme(darkTheme = false) {
        TasksTrackerScreen(navController = null)
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Tasks - Dark")
@Composable
fun TasksDarkPreview() {
    AnchorTheme(darkTheme = true) {
        TasksTrackerScreen(navController = null)
    }
}
