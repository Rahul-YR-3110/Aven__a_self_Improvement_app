package com.example.anchor.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Shared background modifier for Aven Design System
fun Modifier.avenBackground(isDark: Boolean): Modifier = this.drawBehind {
    if (isDark) {
        // background-color: #0C0F0D;
        drawRect(Color(0xFF0C0F0D))
        
        // radial-gradient(ellipse 85% 55% at 15% 8%, rgba(47, 106, 80, 0.38), transparent 65%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(47, 106, 80, 97), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.08f),
                radius = size.width * 0.85f
            )
        )
        // radial-gradient(ellipse 75% 55% at 88% 42%, rgba(57, 102, 110, 0.34), transparent 65%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(57, 102, 110, 86), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.42f),
                radius = size.width * 0.75f
            )
        )
        // radial-gradient(ellipse 80% 50% at 35% 92%, rgba(162, 209, 183, 0.16), transparent 60%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(162, 209, 183, 40), Color.Transparent),
                center = Offset(size.width * 0.35f, size.height * 0.92f),
                radius = size.width * 0.80f
            )
        )
        // radial-gradient(circle at 82% 14%, rgba(134, 83, 53, 0.16), transparent 50%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(134, 83, 53, 40), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.14f),
                radius = size.width * 0.50f
            )
        )
    } else {
        // background-color: #F4F8F5;
        drawRect(Color(0xFFF4F8F5))
        
        // linear-gradient(160deg, #F2F7F3 0%, #F7FAF8 48%, #FBF6F1 100%)
        drawRect(
            Brush.linearGradient(
                0.0f to Color(0xFFF2F7F3),
                0.48f to Color(0xFFF7FAF8),
                1.0f to Color(0xFFFBF6F1),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * 1.5f) // approximate 160deg
            )
        )
        
        // radial-gradient(ellipse 90% 60% at 10% 5%, rgba(118, 192, 152, 0.52), transparent 65%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(118, 192, 152, 132), Color.Transparent),
                center = Offset(size.width * 0.10f, size.height * 0.05f),
                radius = size.width * 0.90f
            )
        )
        // radial-gradient(ellipse 85% 60% at 92% 38%, rgba(116, 186, 202, 0.48), transparent 65%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(116, 186, 202, 122), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.38f),
                radius = size.width * 0.85f
            )
        )
        // radial-gradient(ellipse 85% 55% at 25% 95%, rgba(218, 176, 142, 0.44), transparent 60%)
        drawRect(
            Brush.radialGradient(
                colors = listOf(Color(218, 176, 142, 112), Color.Transparent),
                center = Offset(size.width * 0.25f, size.height * 0.95f),
                radius = size.width * 0.85f
            )
        )
    }
}
