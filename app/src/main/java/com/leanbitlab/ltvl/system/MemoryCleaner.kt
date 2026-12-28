package com.leanbitlab.ltvl.system

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.widget.Toast
import com.leanbitlab.ltvl.LtvApp
import com.leanbitlab.ltvl.R

/** The remote-button bridge runs in this package and must stay bound. */
private const val TINY_REMAP_PACKAGE = "dev.tjl.tinyremap"

/** Frees RAM by closing background processes of other user-installed apps. */
internal fun freeBackgroundMemory(context: Context) {
    (context.applicationContext as? LtvApp)?.evictBitmaps()
    val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return
    val self = context.packageName
    for (info in context.packageManager.getInstalledApplications(0)) {
        val pkg = info.packageName
        if (pkg == self || pkg == TINY_REMAP_PACKAGE) continue
        if (info.flags and ApplicationInfo.FLAG_SYSTEM != 0) continue
        runCatching { manager.killBackgroundProcesses(pkg) }
    }
    Toast.makeText(context, R.string.background_apps_closed, Toast.LENGTH_SHORT).show()
}
