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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.anchor.data.local.entity.HabitEntity
import com.example.anchor.ui.provider.AppViewModelProvider
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.ui.viewmodel.HabitItemUiState
import com.example.anchor.ui.viewmodel.HabitUiState
import com.example.anchor.ui.viewmodel.HabitViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTrackerScreen(
    navController: NavController? = null,
    viewModel: HabitViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.habitUiState.collectAsState()
    var showAddHabit by remember { mutableStateOf(false) }
    var habitToDelete by remember { mutableStateOf<HabitEntity?>(null) }
    
    val isDark = isSystemInDarkTheme()

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 2) },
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Habit & Streak Builder", style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp), color = MaterialTheme.colorScheme.onSurface)
                    Text("Build steady daily rhythms", style = Typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable { showAddHabit = !showAddHabit }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        Text("New Habit", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp)) // gutter-md

            // Streak Summary Banner
            StreakSummaryCard(uiState, isDark)

            Spacer(modifier = Modifier.height(16.dp)) // gutter-md

            if (showAddHabit) {
                AddHabitFormInline(
                    isDark = isDark,
                    onSave = { title ->
                        viewModel.addHabit(title, 1) // Defaults to 1 per HTML prototype
                        showAddHabit = false
                    }
                )
                Spacer(modifier = Modifier.height(16.dp)) // gutter-md
            }

            // Habits List
            if (uiState.habits.isEmpty()) {
                EmptyHabitsState(modifier = Modifier.weight(1f), isDark)
            } else {
                HabitsList(
                    habits = uiState.habits,
                    isDark = isDark,
                    onDelete = { habitToDelete = it },
                    onDayClick = { habit, date -> viewModel.onDayTapped(habit, date) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Delete Confirmation Dialog
            habitToDelete?.let { habit ->
                AlertDialog(
                    onDismissRequest = { habitToDelete = null },
                    title = { Text("Delete Habit?") },
                    text = { Text("Are you sure you want to delete '${habit.title}'?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.deleteHabit(habit)
                                habitToDelete = null
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Delete", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { habitToDelete = null }) {
                            Text("Cancel")
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
    }
}

@Composable
fun StreakSummaryCard(uiState: HabitUiState, isDark: Boolean) {
    val longestStreak = uiState.habits.maxOfOrNull { it.habit.streak } ?: 0
    val today = LocalDate.now()
    val completedToday = uiState.habits.count { item ->
        val record = item.recordsByDate[today.toString()]
        record?.isCompleted == true
    }
    val totalHabits = uiState.habits.size

    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Longest Active Streak", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$longestStreak Days", style = Typography.headlineMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Today", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "$completedToday / $totalHabits",
                    style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun AddHabitFormInline(
    isDark: Boolean,
    onSave: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    
    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Habit Name", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = Typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (title.isNotBlank()) onSave(title.trim())
                    }),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (title.isEmpty()) {
                                Text(
                                    "e.g. 10 min evening stretch",
                                    style = Typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Frequency: Daily", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable(enabled = title.isNotBlank()) { if (title.isNotBlank()) onSave(title.trim()) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Save Habit", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
fun EmptyHabitsState(modifier: Modifier = Modifier, isDark: Boolean) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "No habits tracked yet",
                style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tap 'New Habit' to start tracking.",
                style = Typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HabitsList(
    habits: List<HabitItemUiState>,
    isDark: Boolean,
    onDelete: (HabitEntity) -> Unit,
    onDayClick: (HabitEntity, LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp), // gutter-md
        contentPadding = PaddingValues(bottom = 100.dp),
        modifier = modifier
    ) {
        items(habits, key = { it.habit.id }) { itemState ->
            HabitRowInline(
                itemState = itemState,
                isDark = isDark,
                onDayClick = { onDayClick(itemState.habit, LocalDate.now()) }
            )
        }
    }
}

@Composable
fun HabitRowInline(
    itemState: HabitItemUiState,
    isDark: Boolean,
    onDayClick: () -> Unit
) {
    val habit = itemState.habit
    val today = LocalDate.now()
    val record = itemState.recordsByDate[today.toString()]
    val isCompleted = record?.isCompleted == true

    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Toggle Button (Check)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.secondary else Color.Transparent,
                            shape = CircleShape
                        )
                        .border(
                            width = if (isCompleted) 0.dp else 2.dp,
                            color = if (isCompleted) Color.Transparent else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable(onClick = onDayClick),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check, 
                            contentDescription = "Completed", 
                            tint = MaterialTheme.colorScheme.onSecondary, 
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = habit.title,
                        style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Daily · ${habit.dailyTarget} / day",
                        style = Typography.bodyMedium.copy(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Streak Pill
            val streakBgColor = if (isCompleted) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f) else (if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow)
            val streakTextColor = if (isCompleted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            
            Box(
                modifier = Modifier
                    .background(color = streakBgColor, shape = CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${habit.streak}d",
                    style = Typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace),
                    color = streakTextColor
                )
            }
        }
    }
}

@Preview(showSystemUi = true, name = "Habit Tracker - Light")
@Composable
fun HabitTrackerLightPreview() {
    AnchorTheme(darkTheme = false) {
        HabitTrackerScreen(navController = null)
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Habit Tracker - Dark")
@Composable
fun HabitTrackerDarkPreview() {
    AnchorTheme(darkTheme = true) {
        HabitTrackerScreen(navController = null)
    }
}
