package com.example.anchor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.anchor.ui.theme.Typography

@Composable
fun AvenBottomNavigationBar(navController: NavController? = null, currentIndex: Int = 0) {
    val isDark = isSystemInDarkTheme()
    
    val bgColor = if (isDark) {
        Color(0xFF101412).copy(alpha = 0.75f)
    } else {
        Color(0xFFFFFFFF).copy(alpha = 0.8f)
    }
    
    val borderColor = if (isDark) {
        Color(0xFF434946).copy(alpha = 0.6f)
    } else {
        Color(0xFFAEB3AF).copy(alpha = 0.6f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .drawBehind {
                drawLine(
                    color = borderColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavItem(
            selected = currentIndex == 0,
            icon = Icons.Outlined.Home,
            label = "Home",
            onClick = { navController?.navigate("HomeScreen") }
        )
        NavItem(
            selected = currentIndex == 1,
            icon = Icons.Default.SelfImprovement,
            label = "Blocker",
            onClick = { navController?.navigate("AppBlockerScreen") }
        )
        NavItem(
            selected = currentIndex == 2,
            icon = Icons.Outlined.LocalFireDepartment,
            label = "Habits",
            onClick = { navController?.navigate("HabitTracker") }
        )
        NavItem(
            selected = currentIndex == 3,
            icon = Icons.Default.CheckCircle,
            label = "Tasks",
            onClick = { navController?.navigate("TasksTrackerScreen") }
        )
        NavItem(
            selected = currentIndex == 4,
            icon = Icons.Outlined.EditNote,
            label = "Journal",
            onClick = { navController?.navigate("journals") }
        )
    }
}

@Composable
private fun RowScope.NavItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    val selectedColor = if (isDark) Color(0xFFA2D1B7) else Color(0xFF2F6A50) // Primary
    val unselectedColor = if (isDark) Color(0xFFA7ACA8) else Color(0xFF5B605D) // OnSurfaceVariant

    val color = if (selected) selectedColor else unselectedColor

    Column(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = Typography.labelMedium,
            color = color
        )
    }
}
