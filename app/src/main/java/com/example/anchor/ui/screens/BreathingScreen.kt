package com.example.anchor.ui.screens



import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import android.content.Intent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.anchor.data.repository.BlockedAppsRepository
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import kotlinx.coroutines.delay

enum class BreathingPhase {
    INHALE, EXHALE, FINISH
}

@Composable
fun BreathingScreen(
    navController: NavController? = null,
    targetPackageName: String? = null
) {
    val context = LocalContext.current
    var phase by remember { mutableStateOf(BreathingPhase.EXHALE) }

    val appLabel = remember(targetPackageName) {
        if (!targetPackageName.isNullOrEmpty()) {
            try {
                val pm = context.packageManager
                val info = pm.getApplicationInfo(targetPackageName, 0)
                pm.getApplicationLabel(info).toString()
            } catch (e: Exception) {
                targetPackageName
            }
        } else {
            null
        }
    }

    LaunchedEffect(Unit) {
        phase = BreathingPhase.INHALE
        delay(5000)
        phase = BreathingPhase.EXHALE
        delay(5000)
        phase = BreathingPhase.FINISH
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.BottomCenter
        ) {
            val fullScreenHeight = maxHeight
            val fullScreenWidth = maxWidth
            val minHeight = 120.dp

            val animatedCornerRadius by animateDpAsState(
                targetValue = if (phase == BreathingPhase.INHALE) 0.dp else fullScreenWidth / 3.5f,
                animationSpec = tween(durationMillis = 5000, easing = EaseIn),
                label = "BreathingBoxCornerRadius"
            )
            val animatedHeight by animateDpAsState(
                targetValue = if (phase == BreathingPhase.INHALE) fullScreenHeight else minHeight,
                animationSpec = tween(
                    durationMillis = 5000,
                    easing = FastOutSlowInEasing
                ),
                label = "BreathingBoxHeight"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .requiredHeight(animatedHeight)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(
                            topStart = animatedCornerRadius,
                            topEnd = animatedCornerRadius
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top: App name
                    Box(modifier = Modifier.padding(top = 24.dp)) {
                        Text(
                            text = appLabel ?: "App",
                            style = Typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    // Center: Phase text
                    Text(
                        text = when (phase) {
                            BreathingPhase.INHALE -> "Breathe in..."
                            BreathingPhase.EXHALE -> "Breathe out..."
                            BreathingPhase.FINISH -> "Ready"
                        },
                        style = Typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    // Bottom: Actions
                    when (phase) {
                        BreathingPhase.FINISH -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                                    .padding(bottom = 32.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        // Navigate to the blocked app
                                        if (targetPackageName != null) {
                                            val intent = context.packageManager.getLaunchIntentForPackage(targetPackageName)
                                            intent?.let { context.startActivity(it) }
                                        }
                                        navController?.popBackStack()
                                    },
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Continue to ${appLabel ?: "App"}", style = Typography.labelLarge, modifier = Modifier.padding(vertical = 16.dp))
                                }
                                OutlinedButton(
                                    onClick = {
                                        // Stay focused - don't open app
                                        navController?.popBackStack()
                                    },
                                    shape = RoundedCornerShape(28.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Stay Focused & Close", style = Typography.labelLarge, modifier = Modifier.padding(vertical = 16.dp))
                                }
                            }
                        }
                        else -> {
                            Spacer(modifier = Modifier.padding(bottom = 48.dp))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showSystemUi = true, name = "Breathing - Light")
@Composable
fun BreathingScreenLightPreview() {
    AnchorTheme(darkTheme = false) {
        BreathingScreen()
    }
}

@Preview(showSystemUi = true, name = "Breathing - Dark")
@Composable
fun BreathingScreenDarkPreview() {
    AnchorTheme(darkTheme = true) {
        BreathingScreen()
    }
}
