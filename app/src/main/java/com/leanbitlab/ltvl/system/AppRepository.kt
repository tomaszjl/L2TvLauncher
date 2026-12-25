package com.leanbitlab.ltvl.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.UserManager
import androidx.core.content.ContextCompat
import androidx.core.content.pm.PackageInfoCompat
import com.leanbitlab.ltvl.data.AWAITING_INSTALL
import com.leanbitlab.ltvl.data.AppEntry
import com.leanbitlab.ltvl.data.LtvDbHelper
import com.leanbitlab.ltvl.data.PrefsStore

/**
 * The database is the source for the first frame; [refresh] then brings it in line with the system.
 * All calls except [watch] block: run them off the main thread.
 */
class AppRepository(private val context: Context, private val db: LtvDbHelper, private val onRemoved: (String) -> Unit = {}) {

    private val prefs = PrefsStore(context)

    /** Apps that cannot be opened (disabled, nothing to launch, or restored and not installed yet): not shown, but their place is kept. */
    @Volatile var disabled: Set<String> = prefs.disabledApps
        private set

    /** Returns true if anything changed. */
    fun refresh(): Boolean {
        val installed = installedApps()
        // An empty answer means PackageManager failed: deleting everything would lose the layout.
        if (installed.isEmpty()) return false
        val stored = db.apps()
        val (changed, missing) = diff(stored, installed)
        val awaited = stored.filter { it.versionCode == AWAITING_INSTALL }.mapTo(HashSet()) { it.packageName }
        // A partial list right after boot also omits apps that are still installed: delete only what PackageManager does not know.
        // This app is never listed, but a backup of LTvLauncher holds it like any other app.
        val removed = missing.filter {
            it == context.packageName || it in UPSTREAM_L2_PACKAGES || it !in awaited && !isInstalled(context, it)
        }
        if (changed.isNotEmpty()) db.upsertApps(changed)
        if (removed.isNotEmpty()) {
            db.deleteApps(removed)
            removed.forEach(onRemoved) // a reinstall with the same version code must not show the old icon
        }
        val nowDisabled = (missing - removed.toSet()).filterTo(HashSet(), ::isDisabled)
        val toggled = nowDisabled != disabled
        disabled = nowDisabled
        if (toggled) prefs.disabledApps = nowDisabled
        return changed.isNotEmpty() || removed.isNotEmpty() || toggled
    }

    /** Calls [onChange] on the main thread after a package changes. Pass the result to [unwatch] when done. */
    fun watch(onChange: () -> Unit): BroadcastReceiver {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                // The removal half of an update: PACKAGE_REPLACED follows.
                if (intent.action == Intent.ACTION_PACKAGE_REMOVED &&
                    intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
                ) return
                onChange()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        return receiver
    }

    /** Must go through the context that registered the receiver. */
    fun unwatch(receiver: BroadcastReceiver) = context.unregisterReceiver(receiver)

    private fun isDisabled(name: String) = try {
        val info = context.packageManager.getApplicationInfo(name, PackageManager.GET_UNINSTALLED_PACKAGES)
        !info.enabled || info.flags and ApplicationInfo.FLAG_INSTALLED == 0 ||
            // Before the first unlock after a boot most apps look as if they had nothing to open.
            (Build.VERSION.SDK_INT < 24 || context.getSystemService(UserManager::class.java).isUserUnlocked) && launchIntent(context.packageManager, name) == null
    } catch (_: PackageManager.NameNotFoundException) { true }

    private fun installedApps(): List<AppEntry> {
        val pm = context.packageManager
        fun packages(category: String) = pm
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(category), 0)
            .associateBy { it.activityInfo.packageName }
        val tv = packages(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val all = packages(Intent.CATEGORY_LAUNCHER) + tv
        return (all - context.packageName - UPSTREAM_L2_PACKAGES).mapNotNull { (name, info) ->
            val version = try {
                // Both: a rebuilt app can keep its version code, and an updated system app its time.
                pm.getPackageInfo(name, 0).let { PackageInfoCompat.getLongVersionCode(it) + it.lastUpdateTime } and Long.MAX_VALUE
            } catch (_: PackageManager.NameNotFoundException) {
                return@mapNotNull null // uninstalled since the query
            }
            AppEntry(
                packageName = name,
                displayName = info.activityInfo.applicationInfo.loadLabel(pm).toString(),
                versionCode = version,
                isSideloaded = name !in tv,
                isHidden = false,
                lastLaunched = 0,
            )
        }
    }
}

/** Official L2TvLauncher packages, kept off the grid when this Shield fork is installed alongside them. */
private val UPSTREAM_L2_PACKAGES = setOf(
    "com.leanbitlab.l2tvlauncher",
    "com.leanbitlab.l2tvlauncher.debug",
)

// The flag also finds apps on an unmounted drive or in the middle of an update: deleting those would lose their place.
internal fun isInstalled(context: Context, name: String) = try {
    context.packageManager.getPackageInfo(name, PackageManager.GET_UNINSTALLED_PACKAGES); true
} catch (_: PackageManager.NameNotFoundException) { false }

/** What opening the app starts, or null if it has nothing to open. */
fun launchIntent(pm: PackageManager, name: String): Intent? = pm.getLeanbackLaunchIntentForPackage(name) ?: pm.getLaunchIntentForPackage(name)

/** Apps to insert or update, and packages to delete. User state in [stored] does not count as a change. */
internal fun diff(stored: List<AppEntry>, installed: List<AppEntry>): Pair<List<AppEntry>, List<String>> {
    val old = stored.associateBy { it.packageName }
    val changed = installed.filter {
        val before = old[it.packageName]
        before == null || before.copy(isHidden = it.isHidden, lastLaunched = it.lastLaunched) != it
    }
    val present = installed.mapTo(HashSet()) { it.packageName }
    return changed to old.keys.filterNot { it in present }
}
