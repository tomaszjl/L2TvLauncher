// Class names kept from the Flutter app (the application id is new, so they could be renamed).

package com.leanbitlab.ltvL

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import android.view.accessibility.AccessibilityEvent
import com.leanbitlab.ltvl.system.freeBackgroundMemory
import com.leanbitlab.ltvl.ui.LauncherActivity

private const val DREAM_BOOT = "dreaming_since_boot"
private const val NO_BOOT = -1
private const val DOUBLE_HOME_MS = 500L

/** For TVs whose own launcher takes the Home button: catches it and opens this one. */
class LauncherAccessibilityService : AccessibilityService() {
    private var dreaming = false
    private val dreamReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            dreaming = intent.action == Intent.ACTION_DREAMING_STARTED
            remembered = false
            state.edit().putInt(DREAM_BOOT, if (dreaming) bootCount() else NO_BOOT).apply()
        }
    }

    /** Android cannot be asked whether a screensaver runs, so a service restarted during one reads what the last one knew. */
    private var remembered = false
    private val state by lazy { getSharedPreferences("home_fix", Context.MODE_PRIVATE) }

    /** Settings.Global.BOOT_COUNT, which Android 7 added. */
    private fun bootCount() = Settings.Global.getInt(contentResolver, "boot_count", NO_BOOT)

    private var registered = false

    override fun onServiceConnected() {
        registered = true
        val boot = bootCount()
        remembered = boot != NO_BOOT && state.getInt(DREAM_BOOT, NO_BOOT) == boot
        ContextCompat.registerReceiver(this, dreamReceiver, IntentFilter(Intent.ACTION_DREAMING_STARTED).apply { addAction(Intent.ACTION_DREAMING_STOPPED) }, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if (registered) unregisterReceiver(dreamReceiver)
        registered = false
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val covered = dreaming || remembered
        remembered = false // good for one key: the screensaver may have ended while no service ran
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return super.onKeyEvent(event)
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            val now = SystemClock.uptimeMillis()
            val doublePress = !covered && lastHomeDown != 0L && now - lastHomeDown in 0..DOUBLE_HOME_MS
            lastHomeDown = if (covered || doublePress) 0L else now
            // A consumed Home never wakes the screensaver, which would stay on top of us.
            if (covered) performGlobalAction(GLOBAL_ACTION_BACK)
            else if (doublePress) freeBackgroundMemory(this)
            startActivity(
                Intent(this, LauncherActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
        return true
    }

    private var lastHomeDown = 0L
}
