package com.example.anchor.ui.pages.Screens

import android.content.Intent
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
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
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    val promptText = when {
                        phase == BreathingPhase.INHALE -> "Inhale..."
                        phase == BreathingPhase.EXHALE -> "Exhale..."
                        else -> if (appLabel != null) "Are you sure you want to open $appLabel?" else "Pause & Reflect"
                    }

                    Text(
                        text = promptText,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    if (phase == BreathingPhase.FINISH) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                        addCategory(Intent.CATEGORY_HOME)
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    context.startActivity(homeIntent)
                                }
                            ) {
                                Text(text = "Go to Home")
                            }

                            if (!targetPackageName.isNullOrEmpty()) {
                                Button(
                                    onClick = {
                                        BlockedAppsRepository.getInstance(context)
                                            .grantTemporarySession(targetPackageName, 15)
                                        val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackageName)
                                        if (launchIntent != null) {
                                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            context.startActivity(launchIntent)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(text = "Proceed to App")
                                }
                            } else if (navController != null) {
                                Button(
                                    onClick = { navController.popBackStack() }
                                ) {
                                    Text(text = "Done")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun BreathingScreenPreview() {
    AnchorTheme(darkTheme = true) {
        BreathingScreen()
    }
}
