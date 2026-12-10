package com.example.timelock

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class LockService : AccessibilityService() {
    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val pkg = e.packageName?.toString() ?: return
        if (Lock.remainingMs(this) > 0 && pkg in Lock.blocked(this)) performGlobalAction(GLOBAL_ACTION_HOME)
    }
    override fun onInterrupt() {}
}
