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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.anchor.data.local.entity.JournalEntity
import com.example.anchor.data.local.entity.Mood
import com.example.anchor.ui.provider.AppViewModelProvider
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.ui.viewmodel.JournalViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    navController: NavController? = null,
    viewModel: JournalViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.journalUiState.collectAsState()
    var selectedMood by remember { mutableStateOf(Mood.CALM) }
    
    val isDark = isSystemInDarkTheme()

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 4) },
        containerColor = Color.Transparent,
        modifier = Modifier.avenBackground(isDark)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Header (Shared App Header)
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
            
            // Screen Header
            JournalHeader(isDark)

            Spacer(modifier = Modifier.height(16.dp))

            // New Reflection Composer
            JournalComposerInline(
                isDark = isDark,
                onSave = { note, mood -> viewModel.saveJournalEntry(note, mood) },
                selectedMood = selectedMood,
                onMoodChange = { selectedMood = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Entries
            RecentEntries(entries = uiState.journalList, isDark = isDark, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun JournalHeader(isDark: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Mood Journal", style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp), color = MaterialTheme.colorScheme.onSurface)
        Text("Private reflections · Encrypted on-device", style = Typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalComposerInline(
    isDark: Boolean,
    onSave: (String, Mood) -> Unit,
    selectedMood: Mood,
    onMoodChange: (Mood) -> Unit
) {
    val moods = listOf(Mood.CALM, Mood.FOCUSED, Mood.GRATEFUL, Mood.TIRED, Mood.ANXIOUS)
    var note by remember { mutableStateOf("") }

    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("How are you feeling right now?", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                
                // Mood Chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    moods.forEach { mood ->
                        val isSelected = (mood == selectedMood)
                        
                        val chipBgColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer 
                                          else (if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest)
                        val chipTextColor = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        val chipBorderColor = if (isSelected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant
                        
                        Box(
                            modifier = Modifier
                                .background(color = chipBgColor, shape = CircleShape)
                                .border(width = 1.dp, color = chipBorderColor, shape = CircleShape)
                                .clip(CircleShape)
                                .clickable { onMoodChange(mood) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(mood.displayName, style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = chipTextColor)
                        }
                    }
                }
            }

            // Note Input
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Daily Reflection", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                
                BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = Typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .background(
                                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            if (note.isEmpty()) {
                                Text(
                                    "What helped you stay grounded today?",
                                    style = Typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable {
                        if (note.isNotBlank()) {
                            onSave(note.trim(), selectedMood)
                            note = ""
                        }
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Save Reflection", style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
fun RecentEntries(entries: List<JournalEntity>, isDark: Boolean, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = modifier) {
        Text("Recent Entries", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No entries yet", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(entries, key = { it.id }) { entry ->
                    JournalEntryCardInline(entry = entry, isDark = isDark)
                }
            }
        }
    }
}

@Composable
fun JournalEntryCardInline(entry: JournalEntity, isDark: Boolean) {
    val moodBgColor = when (entry.mood) {
        Mood.CALM -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        Mood.FOCUSED -> if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        Mood.GRATEFUL -> if (isDark) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
        Mood.TIRED -> MaterialTheme.colorScheme.surfaceContainerLow
        Mood.ANXIOUS -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
    }
    val moodTextColor = when (entry.mood) {
        Mood.CALM -> MaterialTheme.colorScheme.onSecondaryContainer
        Mood.FOCUSED -> MaterialTheme.colorScheme.primary
        Mood.GRATEFUL -> MaterialTheme.colorScheme.tertiary
        Mood.TIRED -> MaterialTheme.colorScheme.onSurfaceVariant
        Mood.ANXIOUS -> MaterialTheme.colorScheme.error
    }

    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(color = moodBgColor, shape = CircleShape)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        entry.mood.displayName,
                        style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                        color = moodTextColor
                    )
                }
                Text(
                    entry.timestamp.format(DateTimeFormatter.ofPattern("EEE, HH:mm")),
                    style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                entry.notes,
                style = Typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// Previews
@Preview(showSystemUi = true, name = "Journal - Light")
@Composable
fun JournalLightPreview() {
    AnchorTheme(darkTheme = false) {
        JournalScreen(navController = null)
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Journal - Dark")
@Composable
fun JournalDarkPreview() {
    AnchorTheme(darkTheme = true) {
        JournalScreen(navController = null)
    }
}
