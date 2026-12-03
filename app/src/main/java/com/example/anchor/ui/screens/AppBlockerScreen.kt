package com.example.anchor.ui.screens

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavController
import com.example.anchor.data.repository.BlockedAppsRepository
import com.example.anchor.service.accessibility.AppBlockerAccessibilityService
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.ui.theme.Typography
import com.example.anchor.util.checkAccessibilityPermission
import com.example.anchor.util.openAccessibilitySettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    val usageTime: Long,
    val pauseCount: Int = 0
)

fun getTodaysAppTime(context: Context): Map<String, Long> {
    val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    val startTime = calendar.timeInMillis
    val endTime = System.currentTimeMillis()

    val usageStats = usm.queryAndAggregateUsageStats(startTime, endTime)
    return usageStats.mapValues { (_, stats) ->
        stats.totalTimeInForeground
    }
}

fun formatUsageTime(timeMillis: Long): String {
    val totalMinutes = timeMillis / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBlockerScreen(
    navController: NavController? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val blockedAppsRepository = remember { BlockedAppsRepository.getInstance(context) }

    val blockedPackages by blockedAppsRepository.blockedPackagesFlow.collectAsState(initial = emptySet())

    var isAccessibilityGranted by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isAccessibilityGranted = checkAccessibilityPermission(
            context,
            AppBlockerAccessibilityService::class.java
        )
    }

    // State for breathing modal
    var falseModal by remember { mutableStateOf(false) }
    var breathingTargetApp by remember { mutableStateOf<String?>(null) }
    var breathingSeconds by remember { mutableIntStateOf(10) }
    var breathingPhase by remember { mutableStateOf("inhale") }
    var continueEnabled by remember { mutableStateOf(false) }

    fun simulateIntervention(appName: String) {
        breathingTargetApp = appName
        falseModal = true
    }

    val appsState by produceState<List<AppInfo>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            val usageMap = getTodaysAppTime(context)
            val packageManager = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .map { resolveInfo ->
                    val appInfo = resolveInfo.activityInfo.applicationInfo
                    AppInfo(
                        name = resolveInfo.loadLabel(packageManager).toString(),
                        packageName = appInfo.packageName,
                        icon = resolveInfo.loadIcon(packageManager),
                        usageTime = usageMap[appInfo.packageName] ?: 0L,
                        pauseCount = 0
                    )
                }
                .distinctBy { it.packageName }
                .sortedByDescending { it.usageTime }
        }
    }

    // Breathing animation
    val ringScale by animateFloatAsState(
        targetValue = if (breathingPhase == "inhale") 1f else 0.75f,
        animationSpec = tween(4000, easing = { it })
    )

    // Breathing countdown
    LaunchedEffect(falseModal, breathingTargetApp) {
        if (falseModal) {
            breathingSeconds = 10
            breathingPhase = "inhale"
            continueEnabled = false

            while (breathingSeconds > 0 && falseModal) {
                delay(1000)
                if (!falseModal) return@LaunchedEffect
                breathingSeconds--
                // Match the 4-second breath cycle logic from HTML
                if (breathingSeconds % 4 == 0 || breathingSeconds % 4 == 3) {
                    breathingPhase = "inhale"
                } else {
                    breathingPhase = "exhale"
                }
            }
            if (falseModal) {
                continueEnabled = true
                breathingPhase = "ready"
            }
        }
    }

    val isDark = isSystemInDarkTheme()

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 1) },
        containerColor = Color.Transparent,
        modifier = Modifier.avenBackground(isDark)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Shared Header Component (Same as Home / Task Tracker)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 8.dp),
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
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Page Header
                AppBlockerHeader()

                // Accessibility Status Card
                if (!isAccessibilityGranted) {
                    AccessibilityRequiredCard()
                } else {
                    AccessibilityGuardCard(
                        pausedCount = appsState?.count { blockedPackages.contains(it.packageName) } ?: 0,
                        isDark = isDark,
                        onTestClick = {
                            val targetAppName = appsState?.firstOrNull { blockedPackages.contains(it.packageName) }?.name ?: "App"
                            simulateIntervention(targetAppName)
                        }
                    )

                    // Guarded Apps List
                    GuardedAppsSection(
                        appsState = appsState,
                        blockedPackages = blockedPackages,
                        isDark = isDark,
                        onToggleBlocked = { pkg, shouldBlock ->
                            scope.launch {
                                blockedAppsRepository.setAppBlocked(pkg, shouldBlock)
                            }
                        },
                        onSimulate = { name -> simulateIntervention(name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Breathing Modal Overlay
            if (falseModal) {
                BreathingInterventionModal(
                    appName = breathingTargetApp ?: "App",
                    secondsRemaining = breathingSeconds,
                    phase = breathingPhase,
                    ringScale = ringScale,
                    continueEnabled = continueEnabled,
                    isDark = isDark,
                    onStayFocused = { falseModal = false },
                    onContinue = { falseModal = false },
                    onDismiss = { falseModal = false }
                )
            }
        }
    }
}

@Composable
fun AppBlockerHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Mindful App Blocker",
            style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Intercepts distracting app launches via Android Accessibility Service with a 10-second breathing pause.",
            style = Typography.bodyMedium.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AccessibilityRequiredCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Accessibility Service Required",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = Typography.titleMedium
                )
                Text(
                    text = "Enable Anchor in Accessibility settings to allow app blocking.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val context = LocalContext.current
            Button(
                onClick = { openAccessibilitySettings(context) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Enable", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AccessibilityGuardCard(
    pausedCount: Int,
    isDark: Boolean,
    onTestClick: () -> Unit
) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp)) // gutter-sm
                    Column {
                        Text("Accessibility Guard", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                        Text("Local-only interception", style = Typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isDark) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "$pausedCount paused",
                        style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onTestClick)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Air, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test 10s Mindful Pause", style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}

@Composable
fun GuardedAppsSection(
    appsState: List<AppInfo>?,
    blockedPackages: Set<String>,
    isDark: Boolean,
    onToggleBlocked: (String, Boolean) -> Unit,
    onSimulate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Installed Apps (${appsState?.size ?: 0})", style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
            Text("Toggle switch to guard", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        appsState?.let { apps ->
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    val isBlocked = blockedPackages.contains(app.packageName)
                    AppRow(
                        app = app,
                        isBlocked = isBlocked,
                        isDark = isDark,
                        onToggleBlocked = { onToggleBlocked(app.packageName, it) },
                        onSimulate = { onSimulate(app.name) }
                    )
                }
            }
        } ?: Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun AppRow(
    app: AppInfo,
    isBlocked: Boolean,
    isDark: Boolean,
    onToggleBlocked: (Boolean) -> Unit,
    onSimulate: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        val width = app.icon.intrinsicWidth.takeIf { it > 0 } ?: 48
        val height = app.icon.intrinsicHeight.takeIf { it > 0 } ?: 48
        app.icon.toBitmap(width = width, height = height).asImageBitmap()
    }

    // Glassmorphism mapping
    val bgColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    val iconBgColor = if (isBlocked) {
        if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    } else {
        if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = bgColor, shape = RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = app.name,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(app.name, style = Typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${app.pauseCount} pauses today", style = Typography.bodyMedium.copy(fontSize = 14.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable(onClick = onSimulate)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Simulate", style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                }

                // Custom Switch implementation for Aven style
                Switch(
                    checked = isBlocked,
                    onCheckedChange = onToggleBlocked,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedTrackColor = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.height(28.dp)
                )
            }
        }
    }
}

@Composable
fun BreathingInterventionModal(
    appName: String,
    secondsRemaining: Int,
    phase: String,
    ringScale: Float,
    continueEnabled: Boolean,
    isDark: Boolean,
    onStayFocused: () -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .avenBackground(isDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mindful Pause", style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.secondary)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = if (isDark) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                }
            }

            // Breathing Animation Center
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(176.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer animated ring
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { scaleX = ringScale; scaleY = ringScale }
                            .background(
                                color = if (isDark) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                    )
                    
                    // Inner solid frosted circle
                    val innerBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.75f) else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
                    Box(
                        modifier = Modifier
                            .size(128.dp)
                            .background(color = innerBg, shape = CircleShape)
                            .border(width = 2.dp, color = MaterialTheme.colorScheme.secondary, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "00:${"%02d".format(secondsRemaining)}",
                                style = Typography.titleLarge.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when(phase) {
                                    "inhale" -> "Breathe in"
                                    "exhale" -> "Breathe out"
                                    else -> "Ready"
                                },
                                style = Typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "Take a breath before opening $appName",
                    style = Typography.headlineMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.1).sp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Pause for 10 seconds to decide if this aligns with your focus right now.",
                    style = Typography.bodyMedium.copy(fontSize = 14.sp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Bottom Actions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 32.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onStayFocused)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Stay Focused & Close", style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onPrimary)
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (continueEnabled) MaterialTheme.colorScheme.secondaryContainer 
                                    else (if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceVariant), 
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable(enabled = continueEnabled, onClick = onContinue)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (continueEnabled) "Continue to $appName" else "Continue in ${secondsRemaining}s",
                        style = Typography.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                        color = if (continueEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true, name = "App Blocker - Light")
@Composable
fun AppBlockerLightPreview() {
    AnchorTheme(darkTheme = false) {
        AppBlockerScreen(navController = null)
    }
}

@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "App Blocker - Dark")
@Composable
fun AppBlockerDarkPreview() {
    AnchorTheme(darkTheme = true) {
        AppBlockerScreen(navController = null)
    }
}
