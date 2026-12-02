package com.example.anchor.ui.screens



import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.util.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterIntakeScreen(
    navController: NavController? = null
) {
    var waterMl by remember { mutableStateOf(1500) }
    val goal = 2500
    val pct = (waterMl.toFloat() / goal).coerceIn(0f, 1f)

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 0) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Header with Back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController?.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(24.dp))
                }
                Text("Hydration", style = Typography.titleLarge)
                Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(24.dp))
            }

            // Progress Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Water Drop Ring
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .clip(CircleShape)
                            .border(
                                width = 8.dp,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = CircleShape
                            )
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.4f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${waterMl.toString().replace(Regex("(?<=\\d)(?=(\\d{3})+$)"), ",")}",
                                style = Typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "${(pct * 100).toInt()}% of 2,500 ml",
                                style = Typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    // Linear Progress Bar
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = pct,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }

                    // Quick Add Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickAddButton("+ 150 ml", 150, MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f), MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f)) {
                            waterMl = (waterMl + 150).coerceAtMost(3500)
                        }
                        QuickAddButton("+ 250 ml", 250, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, modifier = Modifier.weight(1f)) {
                            waterMl = (waterMl + 250).coerceAtMost(3500)
                        }
                        QuickAddButton("+ 500 ml", 500, MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f), MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f)) {
                            waterMl = (waterMl + 500).coerceAtMost(3500)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reminders Section
            RemindersSection()
        }
    }
}

@Composable
fun QuickAddButton(label: String, amount: Int, bgColor: Color, textColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = textColor
        ),
        modifier = modifier
    ) {
        Text(label, style = Typography.labelMedium, modifier = Modifier.padding(vertical = 10.dp))
    }
}

@Composable
fun RemindersSection() {
    var remindersEnabled by remember { mutableStateOf(true) }
    var selectedInterval by remember { mutableStateOf("Every 90m") }
    val intervals = listOf("Every 60m", "Every 90m", "Every 2h")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Reminder Schedule", style = Typography.titleMedium, modifier = Modifier.fillMaxWidth())

        // Toggle
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Background Notifications", style = Typography.titleMedium)
                    Text("Scheduled locally via WorkManager", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { remindersEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }
        }

        // Interval Chips
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Reminder Interval", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    intervals.forEach { interval ->
                        val isSelected = (interval == selectedInterval)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedInterval = interval },
                            label = { Text(interval) },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Quiet hours", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("22:00 – 07:30", style = Typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

// Previews
@Preview(showSystemUi = true, name = "Water Intake - Light")
@Composable
fun WaterIntakeLightPreview() {
    AnchorTheme(darkTheme = false) {
        WaterIntakeScreen(navController = null)
    }
}

@Preview(showSystemUi = true, name = "Water Intake - Dark")
@Composable
fun WaterIntakeDarkPreview() {
    AnchorTheme(darkTheme = true) {
        WaterIntakeScreen(navController = null)
    }
}
