package com.example.anchor

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.anchor.ui.pages.Onboarding.LoginScreen
import com.example.anchor.ui.pages.Screens.AppBlockerScreen
import com.example.anchor.ui.pages.Screens.BreathingScreen
import com.example.anchor.ui.pages.Screens.HabitTrackerScreen
import com.example.anchor.ui.pages.Screens.HomeScreen
import com.example.anchor.ui.pages.Screens.JournalScreen
import com.example.anchor.ui.pages.Screens.ProfileScreen
import com.example.anchor.ui.pages.Screens.TasksTrackerScreen
import com.example.anchor.ui.pages.Screens.UsageAccessScreen
import com.example.anchor.ui.pages.water.WaterIntakeScreen
import com.example.anchor.ui.theme.AnchorTheme
import com.example.anchor.universalFunctions.NotificationHelper

class MainActivity : ComponentActivity() {

    private var pendingTargetPackageState = mutableStateOf<String?>(null)
    private var shouldShowBreathingState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        enableEdgeToEdge()

        handleIntent(intent)

        val defaultStartDest = if (UserPreferences.isLoggedIn(this)) "home" else "login"

        setContent {
            var isDark by remember { mutableStateOf(true) }
            val usageaccess = UserPreferences.getUsageAccessGranted(this)

            AnchorTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val showBreathing by shouldShowBreathingState
                    val pendingPackage by pendingTargetPackageState

                    LaunchedEffect(showBreathing, pendingPackage) {
                        if (showBreathing) {
                            val route = if (!pendingPackage.isNullOrEmpty()) {
                                "BreathingScreen?targetPackage=$pendingPackage"
                            } else {
                                "BreathingScreen"
                            }
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                            shouldShowBreathingState.value = false
                        }
                    }

                    NavHost(navController = navController, startDestination = defaultStartDest) {
                        composable("login") { LoginScreen(navController = navController) }
                        composable("home") { HomeScreen(navController, usageaccess) }
                        composable("journals") { JournalScreen(navController = navController) }
                        composable("HabitTracker") { HabitTrackerScreen(navController = navController) }
                        composable("AppBlockerScreen") { AppBlockerScreen(navController = navController) }
                        composable("WaterIntakeScreen") { WaterIntakeScreen() }
                        composable("TasksTrackerScreen") { TasksTrackerScreen(navController = navController) }
                        composable(
                            "ProfilePage"
                        ) {
                            ProfileScreen(
                                isDark = isDark,
                                themeChange = { isDark = it },
                                navController = navController
                            )
                        }
                        composable("UsageAccessScreen") { UsageAccessScreen(navController = navController) }
                        composable(
                            route = "BreathingScreen?targetPackage={targetPackage}",
                            arguments = listOf(
                                navArgument("targetPackage") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val targetPkg = backStackEntry.arguments?.getString("targetPackage")
                            BreathingScreen(navController = navController, targetPackageName = targetPkg)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val showBreathing = intent.getBooleanExtra("SHOW_BREATHING", false)
        if (showBreathing) {
            val targetPkg = intent.getStringExtra("TARGET_PACKAGE")
            pendingTargetPackageState.value = targetPkg
            shouldShowBreathingState.value = true
        }
    }
}
