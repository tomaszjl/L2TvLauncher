package com.leanbitlab.ltvl.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.Calendar

// Day is 06:00-17:59, as in the Flutter app. A missing day/night file falls back to "wallpaper".
internal fun wallpaperName(timeBased: Boolean, hour: Int, exists: (String) -> Boolean): String {
    val timed = if (hour in 6..17) "wallpaper_day" else "wallpaper_night"
    return if (timeBased && exists(timed)) timed else "wallpaper"
}

internal fun sampleSize(width: Int, height: Int, maxWidth: Int = 1920, maxHeight: Int = 1080): Int {
    var sample = 1
    while (width / sample > maxWidth || height / sample > maxHeight) sample *= 2
    return sample
}

/**
 * [load] does blocking I/O: call from Dispatchers.IO.limitedParallelism(2).
 * [release] is safe on the main thread.
 */
class WallpaperLoader(private val dir: File, private val cacheDir: File) {
    @Volatile private var cached: Pair<String, Bitmap>? = null
    @Volatile private var generation = 0

    private fun file(timeBased: Boolean, hour: Int) = File(dir, wallpaperName(timeBased, hour) { File(dir, it).isFile })

    private fun key(file: File) = "${file.name}:${file.lastModified()}:${file.length()}"

    fun exists(timeBased: Boolean) = file(timeBased, Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).isFile

    /** The current picture if it is still in memory. Cheap enough for the main thread. */
    fun cached(timeBased: Boolean, hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): Bitmap? =
        cached?.takeIf { it.first == key(file(timeBased, hour)) }?.second

    fun load(
        timeBased: Boolean,
        hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): Bitmap? {
        cached(timeBased, hour)?.let { return it }
        val file = file(timeBased, hour)
        if (!file.isFile) {
            copy(file).delete()
            cached = null
            return null
        }
        val key = key(file)

        val startGeneration = generation
        val bitmap = readCopy(file) ?: decode(file)?.also { writeCopy(file, it) } ?: return null
        // Do not re-retain if release() ran while decoding.
        if (startGeneration == generation) cached = key to bitmap
        return bitmap
    }

    private fun decode(file: File): Bitmap? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, options)
        val turn = orientation(file)
        options.inSampleSize = if (sideways(turn)) sampleSize(options.outHeight, options.outWidth) else sampleSize(options.outWidth, options.outHeight)
        options.inJustDecodeBounds = false
        options.inPreferredConfig = Bitmap.Config.RGB_565
        // A user's file is never deleted here, even if it fails to decode.
        return BitmapFactory.decodeFile(file.path, options)?.upright(turn)
    }

    /** The pixels as they are shown: a large picture takes over a second to decode at every start, these do not. */
    private fun copy(file: File) = File(cacheDir, file.name)

    private fun readCopy(file: File): Bitmap? {
        val copy = copy(file)
        if (!copy.isFile) return null
        return try {
            RandomAccessFile(copy, "r").use {
                val data = it.channel.map(FileChannel.MapMode.READ_ONLY, 0, it.length())
                if (data.remaining() < HEADER || data.long != file.lastModified() || data.long != file.length()) return null
                val (width, height) = data.int to data.int
                val config = if (data.int == 1) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
                val alpha = data.int == 1
                // Cut short, by a power cut for one.
                if (data.remaining() != width * height * (if (config == Bitmap.Config.RGB_565) 2 else 4)) return null
                Bitmap.createBitmap(width, height, config).apply {
                    setHasAlpha(alpha)
                    copyPixelsFromBuffer(data)
                }
            }
        } catch (e: IOException) {
            Log.w("Pictures", "No wallpaper copy", e)
            null
        }
    }

    private fun writeCopy(file: File, bitmap: Bitmap) {
        if (bitmap.config != Bitmap.Config.RGB_565 && bitmap.config != Bitmap.Config.ARGB_8888) return
        val data = ByteBuffer.allocate(HEADER + bitmap.byteCount)
        data.putLong(file.lastModified()).putLong(file.length()).putInt(bitmap.width).putInt(bitmap.height)
            .putInt(if (bitmap.config == Bitmap.Config.RGB_565) 1 else 0).putInt(if (bitmap.hasAlpha()) 1 else 0)
        bitmap.copyPixelsToBuffer(data)
        try {
            replaceFile(copy(file), cacheDir) { part ->
                part.outputStream().use { it.write(data.array()); it.fd.sync() }
            }
        } catch (e: IOException) {
            Log.w("Pictures", "No wallpaper copy", e) // a full disk only costs the faster start
        }
    }

    /** The file that is shown at this hour: changes when day turns to night. */
    fun name(timeBased: Boolean) = file(timeBased, Calendar.getInstance().get(Calendar.HOUR_OF_DAY)).name

    fun release() {
        generation++
        cached = null
    }

    private companion object {
        /** File time and size, width, height, 16-bit colours, transparency. */
        const val HEADER = 32
    }
}
