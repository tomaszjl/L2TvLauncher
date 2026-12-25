package com.leanbitlab.ltvl.media

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.widget.FrameLayout
import android.widget.ImageView
import com.leanbitlab.ltvl.R
import com.leanbitlab.ltvl.data.PrefsStore
import com.leanbitlab.ltvl.ui.dropPictures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PictureMemoryTest {
    private fun picture(width: Int, height: Int) = File.createTempFile("banner", ".jpg").also { file ->
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
    }

    @Test
    fun aTallBannerIsShrunkAndUsesHalfTheMemory() {
        val bitmap = IconLoader.decode(picture(600, 5000), Bitmap.Config.RGB_565)!!
        assertTrue("${bitmap.width}x${bitmap.height}", bitmap.height <= 1280)
        assertEquals(bitmap.width * bitmap.height * 2, bitmap.byteCount)
    }

    @Test
    fun aNormalBannerKeepsItsSize() {
        val bitmap = IconLoader.decode(picture(640, 360), Bitmap.Config.RGB_565)!!
        assertEquals(640 to 360, bitmap.width to bitmap.height)
    }

    @Test
    fun hiddenCardsLetGoOfTheirPictures() {
        val row = FrameLayout(RuntimeEnvironment.getApplication())
        val card = ImageView(row.context).apply { id = R.id.image; setImageBitmap(Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)) }
        row.addView(FrameLayout(row.context).apply { addView(card) })
        assertNotNull(card.drawable)
        dropPictures(row)
        assertNull(card.drawable)
    }

    /** The same picture as a phone saves it when held upright: sideways, with a note to turn it. */
    private fun turned(width: Int, height: Int, orientation: Int) = picture(width, height).also { file ->
        val bytes = file.readBytes()
        val exif = "Exif".toByteArray() + byteArrayOf(0, 0, 'I'.code.toByte(), 'I'.code.toByte(), 42, 0, 8, 0, 0, 0,
            1, 0, 0x12, 1, 3, 0, 1, 0, 0, 0, orientation.toByte(), 0, 0, 0, 0, 0, 0, 0)
        val head = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE1.toByte(), 0, (exif.size + 2).toByte())
        file.writeBytes(head + exif + bytes.drop(2))
    }

    @Test
    fun phonePhotosAreTurnedUpright() {
        assertEquals(90 to 160, IconLoader.decode(turned(160, 90, 6))!!.let { it.width to it.height })
        assertEquals(160 to 90, IconLoader.decode(turned(160, 90, 3))!!.let { it.width to it.height })
        assertEquals(160 to 90, IconLoader.decode(picture(160, 90))!!.let { it.width to it.height })
        val dir = File(RuntimeEnvironment.getApplication().cacheDir, "pictures").apply { mkdirs() }
        turned(160, 90, 8).copyTo(File(dir, "wallpaper"), overwrite = true)
        assertEquals(90 to 160, WallpaperLoader(dir, RuntimeEnvironment.getApplication().cacheDir).load(false)!!.let { it.width to it.height })
    }

    @Test
    fun theWallpaperCacheIsDecodedAgainForADifferentTargetSize() {
        val cache = RuntimeEnvironment.getApplication().cacheDir
        val dir = File(cache, "pictures").apply { mkdirs() }
        val wallpaper = File(dir, "wallpaper")
        val bitmap = Bitmap.createBitmap(400, 200, Bitmap.Config.RGB_565)
        wallpaper.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val small = WallpaperLoader(dir, cache).load(false, maxWidth = 200, maxHeight = 100)!!
        assertEquals(200 to 100, small.width to small.height)
        // The cached 200x100 copy must not satisfy a later 4K-sized request.
        val full = WallpaperLoader(dir, cache).load(false, maxWidth = 400, maxHeight = 200)!!
        assertEquals(400 to 200, full.width to full.height)
        assertEquals(400 * 200 * 2, full.byteCount)
    }

    @Test
    fun theWallpaperIsDecodedOnlyOnce() {
        val cache = RuntimeEnvironment.getApplication().cacheDir
        val dir = File(cache, "pictures").apply { mkdirs() }
        val wallpaper = File(dir, "wallpaper")
        fun load() = WallpaperLoader(dir, cache).load(false) // a new one: nothing in memory
        fun save(color: Int, config: Bitmap.Config, time: Long) {
            val bitmap = Bitmap.createBitmap(40, 20, config).apply { eraseColor(color); setPixel(3, 2, Color.GREEN) }
            wallpaper.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            wallpaper.setLastModified(time)
        }
        for (color in listOf(Color.RED, 0x80FF0000.toInt())) { // without and with transparency
            save(color, Bitmap.Config.ARGB_8888, if (color == Color.RED) 1_000_000L else 2_000_000L)
            val first = load()!!
            val time = wallpaper.lastModified()
            wallpaper.writeBytes(ByteArray(wallpaper.length().toInt())) // cannot be decoded any more
            wallpaper.setLastModified(time)
            val second = load()!!
            assertTrue(first.sameAs(second))
            assertEquals(first.config to first.hasAlpha(), second.config to second.hasAlpha())
        }
        val copy = File(cache, "wallpaper")
        copy.writeBytes(copy.readBytes().copyOf(100)) // cut short: not used, and no crash
        assertNull(load())
        save(Color.BLUE, Bitmap.Config.ARGB_8888, 5_000_000_000L)
        assertEquals(Color.BLUE, load()!!.getPixel(0, 0)) // a new picture replaces the copy
        wallpaper.delete()
        assertNull(load())
        assertEquals(false, copy.exists())
    }

    @Test
    fun aVeryLongBannerDoesNotFillTheMemory() {
        val context = RuntimeEnvironment.getApplication()
        val loader = IconLoader(context, BitmapMemoryCache(), IconDiskCache(context.cacheDir), PrefsStore(context))
        fun drawn(w: Int, h: Int) = object : ColorDrawable() {
            override fun getIntrinsicWidth() = w
            override fun getIntrinsicHeight() = h
        }.let { loader.draw(it, 320, 180, cover = true) }.let { it.width to it.height }
        assertEquals(640 to 1, drawn(1000, 1))
        assertEquals(36 to 360, drawn(100, 1000))
        assertEquals(320 to 320, drawn(500, 500)) // as before
    }

    @Test
    fun aFailedReplaceKeepsTheOldFileAndLeavesNothingBehind() {
        val dir = File(RuntimeEnvironment.getApplication().cacheDir, "replace").apply { mkdirs() }
        val target = File(dir, "x").apply { writeText("old") }
        assertThrows(IOException::class.java) { replaceFile(target, dir) { it.writeText("half"); throw IOException() } }
        assertEquals("old", target.readText())
        assertEquals(listOf("x"), dir.list()!!.toList())
        replaceFile(target, dir) { it.writeText("new") }
        assertEquals("new", target.readText())
    }
}
