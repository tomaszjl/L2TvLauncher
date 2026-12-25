package com.leanbitlab.ltvl.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import com.leanbitlab.ltvl.data.AppEntry
import com.leanbitlab.ltvl.data.BackupManager
import com.leanbitlab.ltvl.data.LayoutData
import com.leanbitlab.ltvl.data.LtvDbHelper
import com.leanbitlab.ltvl.data.toggleFavorite
import com.leanbitlab.ltvl.data.withDefaultCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
class AppRepositoryTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val db = LtvDbHelper(context)
    private val packages = shadowOf(context.packageManager)
    private val launcher = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

    private fun install(name: String, updated: Long = 0) {
        packages.installPackage(PackageInfo().apply {
            packageName = name
            versionCode = 1
            lastUpdateTime = updated
            applicationInfo = android.content.pm.ApplicationInfo().apply {
                packageName = name
                flags = android.content.pm.ApplicationInfo.FLAG_INSTALLED
            }
        })
        val main = ComponentName(name, "$name.Main")
        packages.addOrUpdateActivity(android.content.pm.ActivityInfo().apply {
            packageName = name
            this.name = main.className
        })
        packages.addIntentFilterForActivity(main, launcher)
    }

    private fun names() = db.apps().map { it.packageName }

    @Test
    fun restoredAppsKeepTheirPlaceUntilTheyAreInstalled() {
        install("a")
        AppRepository(context, db).refresh()
        val b = AppEntry("b", "b", 5, false, false, 0) // the TV of the backup has it, this one does not yet
        db.replaceLayout(db.readLayout().let { it.copy(apps = it.apps + b) }.withDefaultCategories().toggleFavorite("b"))
        val backup = ByteArrayOutputStream().also { BackupManager(context, db).export(it) }.toByteArray()

        db.replaceLayout(LayoutData(emptyList(), emptyList(), emptyList(), emptyList()))
        BackupManager(context, db).import(backup.inputStream())
        val apps = AppRepository(context, db)
        apps.refresh()
        assertTrue("b" in names())
        assertTrue("b" in apps.disabled) // no card

        install("b")
        apps.refresh()
        assertTrue("b" !in apps.disabled)
        assertEquals(2, db.readLayout().categoryApps.count { it.packageName == "b" }) // TV Apps and Favorites
        assertEquals(1L, db.apps().first { it.packageName == "b" }.versionCode) // no longer waiting: an uninstall removes it again
    }

    @Test
    fun aBackupThatHoldsThisAppGivesItNoCard() {
        install("a")
        install(context.packageName)
        val own = AppEntry(context.packageName, "L2TvLauncher", 0, false, false, 0)
        db.replaceLayout(LayoutData(listOf(own), emptyList(), emptyList(), emptyList()).withDefaultCategories())
        AppRepository(context, db).refresh()
        assertEquals(listOf("a"), names())
    }

    @Test
    fun upstreamL2LauncherIsNotListedInTheFork() {
        install("a")
        install("com.leanbitlab.l2tvlauncher")
        val upstream = AppEntry("com.leanbitlab.l2tvlauncher", "L2TvLauncher", 1, false, false, 0)
        db.replaceLayout(LayoutData(listOf(upstream), emptyList(), emptyList(), emptyList()).withDefaultCategories())
        AppRepository(context, db).refresh()
        assertEquals(listOf("a"), names())
        assertEquals(0, db.readLayout().categoryApps.count { it.packageName == upstream.packageName })
    }

    @Test
    fun anAppWithNothingToLaunchHasNoCard() {
        install("a")
        install("b")
        val apps = AppRepository(context, db)
        apps.refresh()
        packages.clearIntentFilterForActivity(ComponentName("b", "b.Main"))
        apps.refresh()
        assertEquals(setOf("b"), apps.disabled)
        assertEquals(listOf("a", "b"), names())
        // Known from the first frame of the next process on.
        assertEquals(setOf("b"), AppRepository(context, db).disabled)
    }

    @Test
    fun aReplacedAppWithTheSameVersionCodeIsAnUpdate() {
        install("a", updated = 1000)
        val apps = AppRepository(context, db)
        apps.refresh()
        val before = db.apps().single().versionCode
        install("a", updated = 2000)
        assertTrue(apps.refresh())
        assertNotEquals(before, db.apps().single().versionCode)
    }
}
