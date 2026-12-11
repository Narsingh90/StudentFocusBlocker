package com.example.studentfocusblocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class AppBlockerService : AccessibilityService() {

    private var lastToastTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val prefs = getSharedPreferences("FocusPrefs", Context.MODE_PRIVATE)
        val endTime = prefs.getLong("end_time", 0L)
        if (System.currentTimeMillis() >= endTime) return

        val currentPackage = event.packageName?.toString() ?: return

        // Allowed apps (khud ka app, Home screen launcher, System UI aur Phone Calls)
        val homePackage = getDefaultLauncherPackage()
        val allowedPackages = setOf(
            packageName,
            homePackage,
            "com.android.systemui",
            "com.android.incallui",
            "com.google.android.dialer",
            "com.android.dialer",
            "com.samsung.android.dialer",
            "com.android.phone"
        )

        if (currentPackage !in allowedPackages && !currentPackage.contains("launcher")) {
            performGlobalAction(GLOBAL_ACTION_HOME)

            val now = System.currentTimeMillis()
            if (now - lastToastTime > 3000) {
                Toast.makeText(this, "Focus! Abhi study session chal raha hai.", Toast.LENGTH_SHORT).show()
                lastToastTime = now
            }
        }
    }

    private fun getDefaultLauncherPackage(): String {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = packageManager.resolveActivity(intent, 0)
        return resolveInfo?.activityInfo?.packageName ?: ""
    }

    override fun onInterrupt() {}
}
