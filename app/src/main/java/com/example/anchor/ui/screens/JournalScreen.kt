package com.example.anchor.ui.screens
import androidx.compose.animation.*



import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    var showComposer by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf(Mood.CALM) }

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 4) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Header
            JournalHeader()

            Spacer(modifier = Modifier.height(16.dp))

            // New Reflection Composer
            JournalComposer(
                showComposer = showComposer,
                onDismiss = { showComposer = false },
                onSave = { note, mood ->
                    viewModel.saveJournalEntry(note, mood)
                    showComposer = false
                },
                selectedMood = selectedMood,
                onMoodChange = { selectedMood = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Entries
            RecentEntries(entries = uiState.journalList)
        }
    }
}

@Composable
fun JournalHeader() {
    Column {
        Text("Mood Journal", style = Typography.headlineLarge)
        Text("Private reflections · Encrypted on-device", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun JournalComposer(
    showComposer: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Mood) -> Unit,
    selectedMood: Mood,
    onMoodChange: (Mood) -> Unit
) {
    val moods = listOf(Mood.CALM, Mood.FOCUSED, Mood.GRATEFUL, Mood.TIRED, Mood.ANXIOUS)
    var note by remember { mutableStateOf("") }

    AnimatedVisibility(visible = showComposer, enter = expandVertically(), exit = shrinkVertically()) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("How are you feeling right now?", style = Typography.titleMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(24.dp))
                    }
                }

                // Mood Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moods.forEach { mood ->
                        val isSelected = (mood == selectedMood)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onMoodChange(mood) },
                            label = { Text(mood.displayName) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Note Input
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Daily Reflection", style = Typography.labelMedium) },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("What helped you stay grounded today?") }
                )

                // Save Button
                Button(
                    onClick = {
                        if (note.isNotBlank()) {
                            onSave(note.trim(), selectedMood)
                        }
                    },
                    enabled = note.isNotBlank(),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Reflection", style = Typography.labelLarge, modifier = Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}

@Composable
fun RecentEntries(entries: List<JournalEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Recent Entries", style = Typography.titleMedium, modifier = Modifier.fillMaxWidth())

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No entries yet", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(entries, key = { it.id }) { entry ->
                    JournalEntryCard(entry = entry)
                }
            }
        }
    }
}

@Composable
fun JournalEntryCard(entry: JournalEntity) {
    val moodColor = when (entry.mood) {
        Mood.CALM -> MaterialTheme.colorScheme.secondary
        Mood.FOCUSED -> MaterialTheme.colorScheme.primary
        Mood.GRATEFUL -> MaterialTheme.colorScheme.tertiary
        Mood.TIRED -> MaterialTheme.colorScheme.onSurfaceVariant
        Mood.ANXIOUS -> MaterialTheme.colorScheme.error
    }
    val moodBgColor = when (entry.mood) {
        Mood.CALM -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        Mood.FOCUSED -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        Mood.GRATEFUL -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
        Mood.TIRED -> MaterialTheme.colorScheme.surfaceContainerLow
        Mood.ANXIOUS -> MaterialTheme.colorScheme.errorContainer
    }
    val moodTextColor = when (entry.mood) {
        Mood.CALM -> MaterialTheme.colorScheme.onSecondaryContainer
        Mood.FOCUSED -> MaterialTheme.colorScheme.primary
        Mood.GRATEFUL -> MaterialTheme.colorScheme.onTertiaryContainer
        Mood.TIRED -> MaterialTheme.colorScheme.onSurfaceVariant
        Mood.ANXIOUS -> MaterialTheme.colorScheme.onErrorContainer
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    entry.mood.displayName,
                    style = Typography.labelMedium,
                    color = moodTextColor,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .background(moodBgColor, shape = RoundedCornerShape(16.dp))
                )
                Text(
                    entry.timestamp.format(DateTimeFormatter.ofPattern("EEE, HH:mm")),
                    style = Typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                entry.notes,
                style = Typography.bodyMedium,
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

@Preview(showSystemUi = true, name = "Journal - Dark")
@Composable
fun JournalDarkPreview() {
    AnchorTheme(darkTheme = true) {
        JournalScreen(navController = null)
    }
}
