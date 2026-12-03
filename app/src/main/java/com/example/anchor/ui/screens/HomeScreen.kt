package com.example.anchor.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography

// Aven Home Dashboard Screen
@Composable
fun HomeScreen(
    navController: NavController,
    usageaccess: Boolean = false
) {
    val isDark = isSystemInDarkTheme()

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 0) },
        containerColor = Color.Transparent,
        modifier = Modifier.avenBackground(isDark)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header (Aven logo & Profile)
            TopAppHeader(isDark)
            
            // Greeting & Daily Overview
            GreetingSection(isDark)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Glanceable Metrics Strip
            MetricsStrip(isDark)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Core Feature Hub Cards
            WellnessToolkit(navController, isDark)
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TopAppHeader(isDark: Boolean) {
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
                    imageVector = Icons.Default.Check, // Replaced with Check for the Aven svg placeholder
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
}

@Composable
fun GreetingSection(isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Good evening, Rahul",
                style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Offline sanctuary · All data stored locally",
                style = Typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Edit Profile Button
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .clickable { /* Edit name */ },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Edit your name",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MetricsStrip(isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp) // gutter-sm
    ) {
        MetricCard(
            label = "Mindful Pauses",
            value = "3",
            valueColor = MaterialTheme.colorScheme.primary,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Top Streak",
            value = "12d",
            valueColor = MaterialTheme.colorScheme.secondary,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = "Tasks Done",
            value = "2 / 6",
            valueColor = MaterialTheme.colorScheme.onSurface,
            isDark = isDark,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MetricCard(label: String, value: String, valueColor: Color, isDark: Boolean, modifier: Modifier) {
    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = modifier
            .background(color = bgColor, shape = RoundedCornerShape(12.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold), color = valueColor) // Should use tabular nums in a real app
        }
    }
}

@Composable
fun WellnessToolkit(navController: NavController, isDark: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Your Wellness Toolkit", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { // gutter-sm
            // 1. Mindful App Blocker
            ToolkitCard(
                title = "Mindful App Blocker",
                subtitle = "4 apps guarded · 10s breath pause",
                icon = Icons.Default.SelfImprovement,
                iconBgColor = if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                iconTintColor = MaterialTheme.colorScheme.primary,
                isDark = isDark,
                onClick = { navController.navigate("AppBlockerScreen") }
            )
            // 2. Habit & Streak Builder
            ToolkitCard(
                title = "Habit & Streak Builder",
                subtitle = "3 of 4 habits completed today",
                icon = Icons.Default.LocalFireDepartment,
                iconBgColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTintColor = MaterialTheme.colorScheme.onSecondaryContainer,
                isDark = isDark,
                onClick = { navController.navigate("HabitTracker") }
            )
            // 3. Task Tracker
            ToolkitCard(
                title = "Task Tracker",
                subtitle = "4 active · 2 completed",
                icon = Icons.Default.CheckCircle,
                iconBgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceVariant,
                iconTintColor = MaterialTheme.colorScheme.onSurfaceVariant,
                isDark = isDark,
                onClick = { navController.navigate("TasksTrackerScreen") }
            )
            // 4. Mood Journaling
            ToolkitCard(
                title = "Mood Journaling",
                subtitle = "Last tag: Calm · 1 reflection today",
                icon = Icons.Default.EditNote,
                iconBgColor = if (isDark) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f),
                iconTintColor = MaterialTheme.colorScheme.tertiary,
                isDark = isDark,
                onClick = { navController.navigate("journals") }
            )
            // 5. Smart Hydration Engine (Action Card)
            HydrationCard(isDark)
        }
    }
}

@Composable
fun ToolkitCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconTintColor: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color = iconBgColor, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTintColor, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(title, style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = Typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun HydrationCard(isDark: Boolean) {
    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    
    var waterMl by remember { mutableIntStateOf(1500) }
    val maxWater = 2500
    val progress = (waterMl.toFloat() / maxWater.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { /* Navigate to Hydration */ }, 
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                    Text("Smart Hydration Engine", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "${"%,d".format(waterMl)} / 2,500 ml · Next at 15:30", 
                        style = Typography.bodyMedium.copy(fontSize = 14.sp), 
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            }
            
            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(
                        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = CircleShape
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .background(color = MaterialTheme.colorScheme.secondary, shape = CircleShape)
                )
            }
            
            // Footer with Quick Log button
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quick log", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Box(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable { waterMl = minOf(maxWater, waterMl + 250) }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                        Text("250 ml", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }
    }
}

// Previews for visual verification
@Preview(showSystemUi = true, name = "Aven Home - Light")
@Composable
fun HomeScreenLightPreview() {
    AnchorTheme(darkTheme = false) {
        HomeScreen(navController = rememberNavController())
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Aven Home - Dark")
@Composable
fun HomeScreenDarkPreview() {
    AnchorTheme(darkTheme = true) {
        HomeScreen(navController = rememberNavController(), usageaccess = false)
    }
}
