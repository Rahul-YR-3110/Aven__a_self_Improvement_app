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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            HeaderSection()
            MetricsStrip()
            WellnessToolkit(navController)
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Good evening, Rahul", style = Typography.headlineLarge)
            Text("Offline sanctuary · Local storage", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(36.dp))
    }
}

@Composable
fun MetricsStrip() {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("Pauses", "3", Modifier.weight(1f))
        MetricCard("Streak", "12d", Modifier.weight(1f))
        MetricCard("Tasks", "2/6", Modifier.weight(1f))
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = Typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WellnessToolkit(navController: NavController) {
    Text("Your Wellness Toolkit", style = Typography.titleMedium, modifier = Modifier.padding(vertical = 16.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolkitCard("Mindful App Blocker", "4 apps guarded", Icons.Default.Shield) { navController.navigate("AppBlockerScreen") }
        ToolkitCard("Habit & Streak Builder", "3 of 4 habits done", Icons.Default.LocalFireDepartment) { navController.navigate("HabitTracker") }
        ToolkitCard("Task Tracker", "4 active · 2 done", Icons.Default.CheckCircle) { navController.navigate("TasksTrackerScreen") }
        ToolkitCard("Mood Journaling", "Last tag: Calm", Icons.Default.EditNote) { navController.navigate("journals") }
    }
}

@Composable
fun ToolkitCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp).padding(8.dp))
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(title, style = Typography.titleMedium)
                Text(subtitle, style = Typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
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

@Preview(showSystemUi = true, name = "Dark Mode")
@Composable
fun HomeScreenPreview() {
    AnchorTheme(darkTheme = true) {
        val fakeNavController = rememberNavController()
        HomeScreen(navController = fakeNavController, usageaccess = false)
    }
}
