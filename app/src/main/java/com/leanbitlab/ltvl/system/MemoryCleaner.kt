package com.leanbitlab.ltvl.system

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import com.leanbitlab.ltvl.LtvApp
import com.leanbitlab.ltvl.R
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.util.concurrent.TimeUnit

private const val DOUBLE_PRESS_MS = 500L
private const val CLEANUP_DEBOUNCE_MS = 700L
private const val TAG = "MemoryCleaner"
private var lastCleanup = 0L

/** Remembers the previous Home press and reports when the next one completes a double press. */
internal class HomePressTracker(private val windowMs: Long = DOUBLE_PRESS_MS) {
    private var lastPress = 0L

    @Synchronized
    fun pressed(now: Long = SystemClock.uptimeMillis()): Boolean {
        val double = lastPress != 0L && now - lastPress in 0..windowMs
        lastPress = if (double) 0L else now
        return double
    }

    @Synchronized
    fun reset() {
        lastPress = 0L
    }
}

private enum class ClearResult { CLEARED, NEED_PERMISSION, UNAVAILABLE }

/** Frees RAM: drops L2's icon cache and asks the Shizuku shell to close all background apps. */
internal fun freeBackgroundMemory(context: Context, now: Long = SystemClock.uptimeMillis()) {
    synchronized(MemoryCleanerLock) {
        if (lastCleanup != 0L && now - lastCleanup in 0..CLEANUP_DEBOUNCE_MS) return
        lastCleanup = now
    }
    (context.applicationContext as? LtvApp)?.evictBitmaps()
    val message = when (clearWithShizuku()) {
        ClearResult.CLEARED -> R.string.background_apps_closed
        ClearResult.NEED_PERMISSION, ClearResult.UNAVAILABLE -> R.string.free_memory_shizuku_needed
    }
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

private fun clearWithShizuku(): ClearResult {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return ClearResult.UNAVAILABLE
    val running = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
    if (!running) return ClearResult.UNAVAILABLE
    val granted = runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false)
    if (!granted) {
        runCatching { Shizuku.requestPermission(0) }
        return ClearResult.NEED_PERMISSION
    }
    return try {
        // The public API has no process helper; the provider ships this private method.
        val stringArrayClass = arrayOf("").javaClass
        val newProcess = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            stringArrayClass,
            stringArrayClass,
            String::class.java
        ).apply { isAccessible = true }
        val result = newProcess.invoke(null, arrayOf("/system/bin/am", "kill-all"), null, null)
        if (result is ShizukuRemoteProcess) {
            val finished = result.waitForTimeout(3, TimeUnit.SECONDS)
            result.destroy()
            if (finished) ClearResult.CLEARED else ClearResult.UNAVAILABLE
        } else {
            ClearResult.UNAVAILABLE
        }
    } catch (t: Throwable) {
        Log.w(TAG, "Shizuku am kill-all failed", t)
        ClearResult.UNAVAILABLE
    }
}

private object MemoryCleanerLock
