package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

sealed class VideoImportResult {
    data class Success(
        val localPath: String,
        val durationSec: Int,
        val thumbnailPath: String?
    ) : VideoImportResult()

    data class TooLong(val durationSec: Int) : VideoImportResult()
    data object Failed : VideoImportResult()
}

object ImageUtils {
    fun copyUriToInternalAndHash(
        context: Context,
        uri: Uri,
        destDir: File,
        prefix: String
    ): Pair<String, String>? = runCatching {
        if (!destDir.exists()) destDir.mkdirs()
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@runCatching null
        if (bytes.isEmpty()) return@runCatching null
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val hexHash = digest.joinToString("") { "%02x".format(it) }
        val fileName = "${prefix}_${hexHash.take(12)}.jpg"
        val outFile = File(destDir, fileName)
        if (!outFile.exists()) {
            outFile.writeBytes(bytes)
        }
        outFile.absolutePath to hexHash
    }.getOrNull()

    private val maxCacheBytes: Int = (Runtime.getRuntime().maxMemory().toInt() / 8)
        .coerceIn(4 * 1024 * 1024, 16 * 1024 * 1024)

    private val bitmapCache = object : LruCache<String, Bitmap>(maxCacheBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private fun buildCacheKey(path: String, maxDim: Int): String {
        val file = File(path)
        return if (file.exists()) "$path:${file.lastModified()}:${file.length()}:$maxDim"
        else "$path:$maxDim"
    }

    fun getCachedBitmap(path: String, maxDim: Int = 768): Bitmap? {
        val key = buildCacheKey(path, maxDim)
        return bitmapCache.get(key)
    }

    fun decodeScaledBitmap(path: String, maxDim: Int = 768): Bitmap? = runCatching {
        val key = buildCacheKey(path, maxDim)
        bitmapCache.get(key)?.let { return@runCatching it }
        val file = File(path)
        if (!file.exists()) return@runCatching null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        val largest = max(bounds.outWidth, bounds.outHeight)
        if (largest <= 0) return@runCatching null
        var sample = 1
        while (largest / sample > maxDim) sample *= 2
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = BitmapFactory.decodeFile(path, opts) ?: return@runCatching null
        bitmapCache.put(key, decoded)
        decoded
    }.getOrNull()

    /**
     * Non-blocking Compose bitmap loader backed by LruCache and Dispatchers.IO.
     * Prevents UI hangs and dropped IME frames during recomposition.
     */
    @Composable
    fun rememberScaledBitmap(path: String?, maxDim: Int = 768): State<ImageBitmap?> {
        val initial = if (path.isNullOrBlank()) null else getCachedBitmap(path, maxDim)?.asImageBitmap()
        return produceState(initialValue = initial, key1 = path, key2 = maxDim) {
            if (path.isNullOrBlank()) {
                value = null
                return@produceState
            }
            val cached = getCachedBitmap(path, maxDim)
            if (cached != null) {
                value = cached.asImageBitmap()
                return@produceState
            }
            val decoded = withContext(Dispatchers.IO) {
                decodeScaledBitmap(path, maxDim)
            }
            value = decoded?.asImageBitmap()
        }
    }

    /**
     * Copies an owner-selected or recorded room video into internal app storage,
     * validates its length (max 20s + 1s encoding tolerance), and extracts a thumbnail frame.
     */
    fun copyVideoUriAndInspect(
        context: Context,
        uri: Uri,
        destDir: File,
        maxDurationMs: Long = 21_000L
    ): VideoImportResult {
        return runCatching {
            val retriever = MediaMetadataRetriever()
            val durationMs: Long
            val frameBmp: Bitmap?
            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                frameBmp = retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(0L)
            } finally {
                runCatching { retriever.release() }
            }

            val durationSec = (durationMs / 1000.0).roundToInt().coerceAtLeast(1)
            if (durationMs > maxDurationMs) {
                return@runCatching VideoImportResult.TooLong(durationSec)
            }

            if (!destDir.exists()) destDir.mkdirs()
            val stamp = System.currentTimeMillis()
            val videoFile = File(destDir, "room_vid_$stamp.mp4")
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(videoFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
                true
            } ?: false
            if (!copied || !videoFile.exists() || videoFile.length() == 0L) {
                return@runCatching VideoImportResult.Failed
            }

            val thumbPath = if (frameBmp != null) {
                val thumbFile = File(destDir, "room_vid_${stamp}_thumb.jpg")
                runCatching {
                    FileOutputStream(thumbFile).use { out ->
                        frameBmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
                    }
                    thumbFile.absolutePath
                }.getOrNull()
            } else {
                null
            }

            VideoImportResult.Success(
                localPath = videoFile.absolutePath,
                durationSec = durationSec,
                thumbnailPath = thumbPath
            )
        }.getOrElse { VideoImportResult.Failed }
    }

    fun extractVideoThumbnail(path: String): Bitmap? = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(path)
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L)
        } finally {
            runCatching { retriever.release() }
        }
    }.getOrNull()

    fun saveProfilePhotoFromBitmap(bitmap: Bitmap, destDir: File, prefix: String): String? = runCatching {
        if (!destDir.exists()) destDir.mkdirs()
        val outFile = File(destDir, "${prefix}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        outFile.absolutePath.takeIf { outFile.exists() && outFile.length() > 0L }
    }.getOrNull()

    fun saveProfilePhotoFromUri(context: Context, uri: Uri, destDir: File, prefix: String): String? = runCatching {
        val tempBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return@runCatching null
        if (tempBytes.isEmpty()) return@runCatching null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(tempBytes, 0, tempBytes.size, bounds)
        val largest = max(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (largest / sample > 640) sample *= 2
        val decoded = BitmapFactory.decodeByteArray(
            tempBytes,
            0,
            tempBytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return@runCatching null
        saveProfilePhotoFromBitmap(decoded, destDir, prefix)
    }.getOrNull()
}
