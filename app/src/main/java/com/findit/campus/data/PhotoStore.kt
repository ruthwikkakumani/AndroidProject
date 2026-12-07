package com.findit.campus.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.palette.graphics.Palette
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.findit.campus.data.cloud.CloudServices
import com.findit.campus.data.cloud.awaitResult
import java.util.UUID

class PhotoStore(private val context: Context, private val cloud: CloudServices) {
    private val memoryCache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }
    private val remoteMutex = Mutex()

    suspend fun save(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        val file = File(dir, "item-${UUID.randomUUID()}.jpg")
        FileOutputStream(file).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        }
        file.absolutePath
    }

    suspend fun loadDisplay(path: String, maxSide: Int = 900): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "$maxSide:$path"
        memoryCache.get(cacheKey)?.let { return@withContext it }
        val bitmap = if (path.startsWith("gs://")) loadRemote(path, maxSide) else loadLocal(path, maxSide)
        bitmap?.also { memoryCache.put(cacheKey, it) }
    }

    private suspend fun loadRemote(path: String, maxSide: Int): Bitmap? {
        val storage = cloud.storage ?: return null
        val cacheFile = remoteCacheFile(path)
        val bytes = remoteMutex.withLock {
            val cached = if (cacheFile.isFile && cacheFile.length() > 0L) {
                runCatching { cacheFile.readBytes() }.getOrNull()
            } else null
            cached ?: try {
                val downloaded = storage.getReferenceFromUrl(path).getBytes(8L * 1024 * 1024).awaitResult()
                writeRemoteCache(cacheFile, downloaded)
                downloaded
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
        } ?: return null
        return decodeBytes(bytes, maxSide).also {
            if (it == null) cacheFile.delete()
        }
    }

    private fun loadLocal(path: String, maxSide: Int): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds, maxSide) }
        return BitmapFactory.decodeFile(file.absolutePath, options)
    }

    private fun decodeBytes(bytes: ByteArray, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds, maxSide) }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        val scaled = scaleDown(bitmap, maxSide)
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    private fun remoteCacheFile(path: String): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(path.toByteArray(Charsets.UTF_8))
        val key = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return File(File(context.filesDir, "photo-cache").apply { mkdirs() }, "$key.img")
    }

    private fun writeRemoteCache(file: File, bytes: ByteArray) {
        val temporary = File(file.parentFile, "${file.name}.tmp")
        try {
            FileOutputStream(temporary).use { it.write(bytes) }
            if (file.exists()) file.delete()
            if (!temporary.renameTo(file)) {
                file.writeBytes(bytes)
                temporary.delete()
            }
            pruneRemoteCache(file.parentFile)
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    private fun pruneRemoteCache(directory: File?, limitBytes: Long = 64L * 1024 * 1024) {
        val files = directory?.listFiles { candidate -> candidate.isFile && candidate.extension == "img" }
            ?.sortedBy { it.lastModified() }?.toMutableList() ?: return
        var total = files.sumOf { it.length() }
        while (total > limitBytes && files.isNotEmpty()) {
            val oldest = files.removeAt(0)
            val size = oldest.length()
            if (oldest.delete()) total -= size
        }
    }

    suspend fun readPicker(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds, 1280) }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return@withContext null
        val orientation = runCatching { context.contentResolver.openInputStream(uri)?.use {
            android.media.ExifInterface(it).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1)
        } }.getOrNull() ?: 1
        val matrix = android.graphics.Matrix().apply {
            when (orientation) {
                2 -> setScale(-1f, 1f)
                3 -> setRotate(180f)
                4 -> setScale(1f, -1f)
                5 -> { setRotate(90f); postScale(-1f, 1f) }
                6 -> setRotate(90f)
                7 -> { setRotate(270f); postScale(-1f, 1f) }
                8 -> setRotate(270f)
            }
        }
        if (orientation == 1) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true).also {
            if (it !== bitmap) bitmap.recycle()
        }
    }
}

fun scaleDown(source: Bitmap, maxSide: Int): Bitmap {
    val largest = maxOf(source.width, source.height)
    if (largest <= maxSide) return source
    val scale = maxSide.toFloat() / largest
    val width = (source.width * scale).toInt().coerceAtLeast(1)
    val height = (source.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, width, height, true)
}

fun dominantColorHex(bitmap: Bitmap): String? {
    val palette = Palette.from(bitmap).clearFilters().maximumColorCount(12).generate()
    val rgb = palette.vibrantSwatch?.rgb ?: palette.dominantSwatch?.rgb ?: return null
    return String.format(Locale.US, "#%06X", 0xFFFFFF and rgb)
}

private fun sampleSize(bounds: BitmapFactory.Options, maxSide: Int): Int {
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide) sample *= 2
    return sample
}
