package com.example.timelock

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
    private val h = Handler(Looper.getMainLooper())

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onPause() {
        super.onPause()
        h.removeCallbacksAndMessages(null)
    }

    private fun render() {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 32) }
        setContentView(ScrollView(this).apply { addView(col) })

        if (Lock.remainingMs(this) > 0) {            // locked: only a countdown, no way to cancel
            val t = TextView(this).apply { textSize = 28f }
            col.addView(t)
            val tick = object : Runnable {
                override fun run() {
                    val s = Lock.remainingMs(this@MainActivity) / 1000
                    if (s <= 0) { render(); return }
                    t.text = "Locked\n%d:%02d:%02d left".format(s / 3600, s / 60 % 60, s % 60)
                    h.postDelayed(this, 1000)
                }
            }
            tick.run()
            return
        }

        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains(packageName) == true
        if (!enabled) col.addView(Button(this).apply {
            text = "Step 1: enable TimeLock accessibility service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })

        val mins = EditText(this).apply { hint = "Minutes"; inputType = InputType.TYPE_CLASS_NUMBER }
        col.addView(mins)
        val boxes = packageManager
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
            .map { r -> CheckBox(this).apply { text = r.loadLabel(packageManager); tag = r.activityInfo.packageName } }
        col.addView(Button(this).apply {
            text = "Lock selected apps"
            setOnClickListener {
                val m = mins.text.toString().toLongOrNull() ?: 0
                val pkgs = boxes.filter { it.isChecked }.map { it.tag as String }.toSet()
                if (m <= 0 || pkgs.isEmpty() || !enabled) { toast("Enable the service, pick minutes and at least one app"); return@setOnClickListener }
                Lock.start(this@MainActivity, pkgs, m)
                render()
            }
        })
        boxes.forEach(col::addView)
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
}
