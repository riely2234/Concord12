package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/**
 * Safely copies and resizes user-picked images from the zero-permission Android Photo Picker
 * into app-private storage (filesDir/profile_media/) so they persist across restarts.
 */
object ProfileMediaManager {

    private const val DIR_NAME = "profile_media"

    suspend fun saveProfileImage(
        context: Context,
        sourceUri: Uri,
        prefix: String,
        targetWidth: Int,
        targetHeight: Int,
        jpegQuality: Int = 86,
        previousPath: String = "",
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            // First decode bounds only to prevent OOM on large camera photos.
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Could not read selected image.")

            val srcW = bounds.outWidth
            val srcH = bounds.outHeight
            if (srcW <= 0 || srcH <= 0) error("Unsupported image format.")

            var sampleSize = 1
            while (srcW / (sampleSize * 2) >= targetWidth && srcH / (sampleSize * 2) >= targetHeight) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Failed to decode selected image.")

            val processed = centerCropScale(decoded, targetWidth, targetHeight)
            if (processed !== decoded) decoded.recycle()

            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                if (!processed.compress(Bitmap.CompressFormat.JPEG, jpegQuality, fos)) {
                    error("Failed to save processed image.")
                }
            }
            processed.recycle()

            if (previousPath.isNotBlank() && previousPath != outFile.absolutePath) {
                runCatching {
                    val old = File(previousPath)
                    if (old.exists() && old.canonicalPath.startsWith(dir.canonicalPath)) {
                        old.delete()
                    }
                }
            }

            outFile.absolutePath
        }
    }

    fun deleteIfOwned(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val dir = File(context.filesDir, DIR_NAME)
            val file = File(path)
            if (file.exists() && file.canonicalPath.startsWith(dir.canonicalPath)) {
                file.delete()
            }
        }
    }

    private fun centerCropScale(src: Bitmap, dstW: Int, dstH: Int): Bitmap {
        val scale = max(dstW.toFloat() / src.width, dstH.toFloat() / src.height)
        val matrix = Matrix().apply { postScale(scale, scale) }
        val scaled = Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)

        val x = ((scaled.width - dstW) / 2).coerceAtLeast(0)
        val y = ((scaled.height - dstH) / 2).coerceAtLeast(0)
        val w = min(dstW, scaled.width - x)
        val h = min(dstH, scaled.height - y)

        val cropped = Bitmap.createBitmap(scaled, x, y, w, h)
        if (cropped !== scaled && scaled !== src) scaled.recycle()
        return cropped
    }
}
