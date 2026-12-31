package com.studylock.v2

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.content.Intent

class FocusAccessibilityService : AccessibilityService() {
    // Baseline MVP: while a session is active, redirect launches of common distracting apps.
    // Add/edit package names in the list below. System settings, dialer and emergency functions are never intercepted.
    private val blocked = setOf(
        "com.instagram.android", "com.facebook.katana", "com.zhiliaoapp.musically",
        "com.google.android.youtube", "com.reddit.frontpage", "com.snapchat.android",
        "com.whatsapp"
    )
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if(event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val prefs = getSharedPreferences("studylock", MODE_PRIVATE)
        if(!prefs.getBoolean("active", false)) return
        if(pkg in blocked) {
            val intent = Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }
    }
    override fun onInterrupt() {}
}
