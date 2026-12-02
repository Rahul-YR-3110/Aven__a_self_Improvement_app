package com.example.anchor.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun AvenBottomNavigationBar(navController: NavController? = null, currentIndex: Int = 0) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        NavigationBarItem(
            selected = currentIndex == 0,
            onClick = { navController?.navigate("HomeScreen") },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentIndex == 1,
            onClick = { navController?.navigate("AppBlockerScreen") },
            icon = { Icon(Icons.Default.Shield, null) },
            label = { Text("Blocker") }
        )
        NavigationBarItem(
            selected = currentIndex == 2,
            onClick = { navController?.navigate("HabitTracker") },
            icon = { Icon(Icons.Default.LocalFireDepartment, null) },
            label = { Text("Habits") }
        )
        NavigationBarItem(
            selected = currentIndex == 3,
            onClick = { navController?.navigate("TasksTrackerScreen") },
            icon = { Icon(Icons.Default.Checklist, null) },
            label = { Text("Tasks") }
        )
        NavigationBarItem(
            selected = currentIndex == 4,
            onClick = { navController?.navigate("journals") },
            icon = { Icon(Icons.Default.EditNote, null) },
            label = { Text("Journal") }
        )
    }
}
