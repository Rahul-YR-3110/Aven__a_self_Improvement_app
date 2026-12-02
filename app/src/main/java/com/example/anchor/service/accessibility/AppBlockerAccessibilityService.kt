package com.example.anchor.service.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.example.anchor.MainActivity
import com.example.anchor.data.repository.BlockedAppsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AppBlockerAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var repository: BlockedAppsRepository

    override fun onCreate() {
        super.onCreate()
        repository = BlockedAppsRepository.getInstance(applicationContext)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        // Ignore Anchor itself and system package names
        if (packageName == applicationContext.packageName ||
            packageName == "com.android.systemui" ||
            packageName.contains("launcher")
        ) {
            return
        }

        serviceScope.launch {
            val blockedPackages = repository.getBlockedPackages()
            if (blockedPackages.contains(packageName)) {
                if (!repository.isSessionActive(packageName)) {
                    launchBreathingScreen(packageName)
                }
            }
        }
    }

    private fun launchBreathingScreen(targetPackageName: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("SHOW_BREATHING", true)
            putExtra("TARGET_PACKAGE", targetPackageName)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        // Required method for AccessibilityService
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
