package com.example.timelock

import android.content.Context
import android.os.SystemClock
import android.provider.Settings

object Lock {
    // Settings + package installer are always blocked while locked, so the lock can't be switched off or the app uninstalled.
    val ALWAYS = setOf("com.android.settings", "com.google.android.packageinstaller", "com.android.packageinstaller")

    private fun p(c: Context) = c.getSharedPreferences("lock", 0)
    private fun boot(c: Context) = Settings.Global.getInt(c.contentResolver, Settings.Global.BOOT_COUNT, 0)

    fun start(c: Context, pkgs: Set<String>, minutes: Long) {
        val ms = minutes * 60_000
        p(c).edit().putStringSet("pkgs", pkgs).putInt("boot", boot(c))
            .putLong("endElapsed", SystemClock.elapsedRealtime() + ms)
            .putLong("endWall", System.currentTimeMillis() + ms).apply()
    }

    fun blocked(c: Context): Set<String> = p(c).getStringSet("pkgs", emptySet())!! + ALWAYS

    // Same boot: monotonic clock, so changing the phone's date does nothing.
    // shortcut: after a reboot it falls back to the wall clock, which can be changed; upgrade to a server time if that matters.
    fun remainingMs(c: Context): Long {
        val p = p(c)
        return if (boot(c) == p.getInt("boot", 0)) p.getLong("endElapsed", 0) - SystemClock.elapsedRealtime()
        else p.getLong("endWall", 0) - System.currentTimeMillis()
    }
}
