package com.example.anchor.ui.screens
import kotlinx.coroutines.delay
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.items



import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign


import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
    var breathingSeconds by remember { mutableStateOf(10) }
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
                        pauseCount = 0 // TODO: Connect to actual pause tracking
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
                breathingPhase = if (breathingPhase == "inhale") "exhale" else "inhale"
            }
            if (falseModal) {
                continueEnabled = true
            }
        }
    }

    Scaffold(
        bottomBar = { AvenBottomNavigationBar(navController, 1) },
        containerColor = MaterialTheme.colorScheme.background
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
                // Header
                AppBlockerHeader()

                // Accessibility Status Card
                if (!isAccessibilityGranted) {
                    AccessibilityRequiredCard()
                } else {
                    AccessibilityGuardCard(
                        pausedCount = appsState?.count { it.pauseCount > 0 } ?: 0,
                        onTestClick = { simulateIntervention("Instagram") }
                    )

                    // Guarded Apps List
                    GuardedAppsSection(
                        appsState = appsState,
                        blockedPackages = blockedPackages,
                        onToggleBlocked = { pkg, shouldBlock ->
                            scope.launch {
                                blockedAppsRepository.setAppBlocked(pkg, shouldBlock)
                            }
                        },
                        onSimulate = { name -> simulateIntervention(name) }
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
                    onStayFocused = {
                        falseModal = false
                    },
                    onContinue = {
                        falseModal = false
                    },
                    onDismiss = {
                        falseModal = false
                    }
                )
            }
        }
    }
}

@Composable
fun AppBlockerHeader() {
    Column {
        Text("Mindful App Blocker", style = Typography.headlineLarge)
        Text(
            "Intercepts distracting app launches via Android Accessibility Service with a 10-second breathing pause.",
            style = Typography.bodyMedium,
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
    onTestClick: () -> Unit
) {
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Accessibility Guard", style = Typography.titleMedium)
                        Text("Local-only interception", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    "$pausedCount paused",
                    style = Typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .background(
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(20.dp)
                        )
                )
            }

            Button(
                onClick = onTestClick,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Air, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test 10s Mindful Pause", style = Typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun GuardedAppsSection(
    appsState: List<AppInfo>?,
    blockedPackages: Set<String>,
    onToggleBlocked: (String, Boolean) -> Unit,
    onSimulate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Guarded Apps", style = Typography.titleMedium)
            Text("Tap Simulate to test", style = Typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        appsState?.let { apps ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                apps.forEach { app ->
                    val isBlocked = blockedPackages.contains(app.packageName)
                    if (isBlocked) {
                        AppRow(
                            app = app,
                            isBlocked = true,
                            onToggleBlocked = { onToggleBlocked(app.packageName, it) },
                            onSimulate = { onSimulate(app.name) }
                        )
                    }
                }
            }
        } ?: Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun AppRow(
    app: AppInfo,
    isBlocked: Boolean,
    onToggleBlocked: (Boolean) -> Unit,
    onSimulate: () -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        val width = app.icon.intrinsicWidth.takeIf { it > 0 } ?: 48
        val height = app.icon.intrinsicHeight.takeIf { it > 0 } ?: 48
        app.icon.toBitmap(width = width, height = height).asImageBitmap()
    }

    // Determine icon color based on app
    val iconBgColor = when (app.name.lowercase()) {
        "instagram" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)
        "youtube" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    }
    val iconTintColor = when (app.name.lowercase()) {
        "instagram" -> MaterialTheme.colorScheme.tertiary
        "youtube" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = app.name,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(app.name, style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("${app.pauseCount} pauses today", style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSimulate,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Simulate", style = Typography.labelMedium)
                }

                // Custom Switch implementation for Aven style
                Switch(
                    checked = isBlocked,
                    onCheckedChange = onToggleBlocked,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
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
    onStayFocused: () -> Unit,
    onContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mindful Pause", style = Typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(24.dp))
                }
            }

            // Breathing Animation Center
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer { scaleX = ringScale; scaleY = ringScale }
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.secondary,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "00:${"%02d".format(secondsRemaining)}",
                                style = Typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (phase == "inhale") "Breathe in" else "Breathe out",
                                style = Typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Take a breath before opening $appName",
                    style = Typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Pause for 10 seconds to decide if this aligns with your focus right now.",
                    style = Typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Bottom Actions
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onStayFocused,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Stay Focused & Close", style = Typography.labelLarge, modifier = Modifier.padding(vertical = 16.dp))
                }
                Button(
                    onClick = onContinue,
                    enabled = continueEnabled,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (continueEnabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = if (continueEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (continueEnabled) "Continue to $appName" else "Continue in ${secondsRemaining}s",
                        style = Typography.labelLarge,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

// Previews
@Preview(showSystemUi = true, name = "App Blocker - Light")
@Composable
fun AppBlockerLightPreview() {
    AnchorTheme(darkTheme = false) {
        AppBlockerScreen(navController = null)
    }
}

@Preview(showSystemUi = true, name = "App Blocker - Dark")
@Composable
fun AppBlockerDarkPreview() {
    AnchorTheme(darkTheme = true) {
        AppBlockerScreen(navController = null)
    }
}
