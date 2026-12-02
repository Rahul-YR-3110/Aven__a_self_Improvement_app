package com.example.anchor.ui.screens

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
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
    val usageTime: Long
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
                        usageTime = usageMap[appInfo.packageName] ?: 0L
                    )
                }
                .distinctBy { it.packageName }
                .sortedByDescending { it.usageTime }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "App Blocker",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        appsState?.let { apps ->
                            Text(
                                text = "${apps.size} installed apps • ${blockedPackages.size} blocked",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (navController != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val apps = appsState
            if (apps == null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (apps.isEmpty()) {
                Text(
                    text = "No launchable apps found",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!isAccessibilityGranted) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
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
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Enable Anchor in Accessibility settings to allow app blocking.",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { openAccessibilitySettings(context) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error
                                        )
                                    ) {
                                        Text(text = "Enable", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    items(apps, key = { it.packageName }) { app ->
                        val isBlocked = blockedPackages.contains(app.packageName)
                        AppItem(
                            app = app,
                            isBlocked = isBlocked,
                            onToggleBlocked = { shouldBlock ->
                                scope.launch {
                                    blockedAppsRepository.setAppBlocked(app.packageName, shouldBlock)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppItem(
    app: AppInfo,
    isBlocked: Boolean,
    onToggleBlocked: (Boolean) -> Unit
) {
    val iconBitmap = remember(app.packageName) {
        val width = app.icon.intrinsicWidth.takeIf { it > 0 } ?: 48
        val height = app.icon.intrinsicHeight.takeIf { it > 0 } ?: 48
        app.icon.toBitmap(width = width, height = height).asImageBitmap()
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                bitmap = iconBitmap,
                contentDescription = app.name,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatUsageTime(app.usageTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Switch(
                checked = isBlocked,
                onCheckedChange = { onToggleBlocked(it) }
            )
        }
    }
}

@Preview
@Composable
fun AppBlockerScreenPreview() {
    AnchorTheme(
        darkTheme = true
    ) {
        AppBlockerScreen()
    }
}
