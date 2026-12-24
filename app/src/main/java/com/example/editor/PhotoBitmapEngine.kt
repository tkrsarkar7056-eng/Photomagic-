package com.example.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Handles zero-permission photo decoding (EXIF-corrected), live filter thumbnails,
 * full-resolution edited PNG rendering, MediaStore gallery export, and FileProvider sharing.
 */
object PhotoBitmapEngine {

    private const val MAX_PREVIEW_EDGE_PX = 1600
    private const val MAX_EXPORT_EDGE_PX = 3000
    private const val THUMB_EDGE_PX = 200
    private const val SHARE_DIR = "shared_images"

    suspend fun loadFromUri(context: Context, uri: Uri): LoadedPhoto = withContext(Dispatchers.IO) {
        val (origW, origH) = decodeBounds(context, uri)
            ?: throw IllegalArgumentException("Unable to read image bounds")

        val decoded = decodeSampledBitmap(context, uri, MAX_PREVIEW_EDGE_PX)
            ?: throw IllegalArgumentException("Unable to decode image")

        val exifAngle = readExifRotation(context, uri)
        val oriented = rotateIfNeeded(decoded, exifAngle)
        if (oriented !== decoded) {
            decoded.recycle()
        }

        val swapped = exifAngle == 90 || exifAngle == 270
        val displayName = resolveDisplayName(context, uri) ?: "photo"
        val thumb = createThumbnail(oriented, THUMB_EDGE_PX)

        LoadedPhoto(
            previewBitmap = oriented,
            filterThumbnail = thumb,
            sourceUri = uri,
            isSample = false,
            originalWidth = if (swapped) origH else origW,
            originalHeight = if (swapped) origW else origH,
            displayName = displayName,
        )
    }

    suspend fun loadSamplePhoto(context: Context): LoadedPhoto = withContext(Dispatchers.IO) {
        val resId = R.drawable.img_sample_mountain_1798124025699
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, options)
        val origW = options.outWidth
        val origH = options.outHeight

        val sampleOptions = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(origW, origH, MAX_PREVIEW_EDGE_PX)
        }
        val decoded = BitmapFactory.decodeResource(context.resources, resId, sampleOptions)
            ?: throw IllegalStateException("Failed to decode sample mountain photo")
        val thumb = createThumbnail(decoded, THUMB_EDGE_PX)

        LoadedPhoto(
            previewBitmap = decoded,
            filterThumbnail = thumb,
            sourceUri = null,
            isSample = true,
            originalWidth = origW,
            originalHeight = origH,
            displayName = "Alpine Lake Sample",
        )
    }

    suspend fun saveEditedToGallery(
        context: Context,
        photo: LoadedPhoto,
        edits: PhotoEditParams,
    ): Uri = withContext(Dispatchers.IO) {
        val rendered = renderEditedBitmap(context, photo, edits)
        try {
            val timestamp = System.currentTimeMillis()
            val fileName = "photomagic-edited-$timestamp.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/PhotoMagic",
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val uri = resolver.insert(collection, values)
                    ?: throw IllegalStateException("Could not create MediaStore record")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!rendered.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            throw IllegalStateException("PNG compression failed")
                        }
                    } ?: throw IllegalStateException("Could not open MediaStore stream")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } catch (e: Exception) {
                    resolver.delete(uri, null, null)
                    throw e
                }
            } else {
                // Fallback for API 24–28: write to FileProvider cache URI
                writeShareCachePng(context, rendered, fileName)
            }
        } finally {
            rendered.recycle()
        }
    }

    suspend fun saveEditedToStream(
        context: Context,
        photo: LoadedPhoto,
        edits: PhotoEditParams,
        outputStream: OutputStream,
    ) = withContext(Dispatchers.IO) {
        val rendered = renderEditedBitmap(context, photo, edits)
        try {
            if (!rendered.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                throw IllegalStateException("PNG compression failed")
            }
        } finally {
            rendered.recycle()
        }
    }

    suspend fun createShareUri(
        context: Context,
        photo: LoadedPhoto,
        edits: PhotoEditParams,
    ): Uri = withContext(Dispatchers.IO) {
        val rendered = renderEditedBitmap(context, photo, edits)
        try {
            val fileName = "photomagic-edited-${System.currentTimeMillis()}.png"
            writeShareCachePng(context, rendered, fileName)
        } finally {
            rendered.recycle()
        }
    }

    private fun writeShareCachePng(context: Context, bitmap: Bitmap, fileName: String): Uri {
        val dir = File(context.cacheDir, SHARE_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        // Keep cache tidy by pruning older temp exports
        dir.listFiles()?.forEach { old ->
            if (System.currentTimeMillis() - old.lastModified() > 3_600_000L) {
                old.delete()
            }
        }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                throw IllegalStateException("PNG compression failed")
            }
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    private fun renderEditedBitmap(
        context: Context,
        photo: LoadedPhoto,
        edits: PhotoEditParams,
    ): Bitmap {
        val sourceBitmap = loadHighResSource(context, photo)
        val shouldRecycleSource = sourceBitmap !== photo.previewBitmap

        return try {
            val srcW = sourceBitmap.width
            val srcH = sourceBitmap.height
            val swap = edits.displayWidthHeightSwapped
            val outW = if (swap) srcH else srcW
            val outH = if (swap) srcW else srcH

            val result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(result)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(PhotoColorMatrix.buildAndroidMatrix(edits))
            }

            canvas.save()
            canvas.translate(outW / 2f, outH / 2f)
            canvas.rotate(edits.rotationDegrees.toFloat())
            canvas.scale(if (edits.isFlippedHorizontal) -1f else 1f, 1f)
            canvas.drawBitmap(sourceBitmap, -srcW / 2f, -srcH / 2f, paint)
            canvas.restore()
            result
        } finally {
            if (shouldRecycleSource && !sourceBitmap.isRecycled) {
                sourceBitmap.recycle()
            }
        }
    }

    private fun loadHighResSource(context: Context, photo: LoadedPhoto): Bitmap {
        val uri = photo.sourceUri ?: return photo.previewBitmap
        return try {
            val decoded = decodeSampledBitmap(context, uri, MAX_EXPORT_EDGE_PX)
                ?: return photo.previewBitmap
            val exifAngle = readExifRotation(context, uri)
            val oriented = rotateIfNeeded(decoded, exifAngle)
            if (oriented !== decoded) {
                decoded.recycle()
            }
            oriented
        } catch (_: Exception) {
            photo.previewBitmap
        }
    }

    private fun decodeBounds(context: Context, uri: Uri): Pair<Int, Int>? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: return null
        return if (options.outWidth > 0 && options.outHeight > 0) {
            options.outWidth to options.outHeight
        } else {
            null
        }
    }

    private fun decodeSampledBitmap(context: Context, uri: Uri, maxEdge: Int): Bitmap? {
        val (w, h) = decodeBounds(context, uri) ?: return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(w, h, maxEdge)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
    }

    private fun readExifRotation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL,
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270
                    else -> 0
                }
            } ?: 0
        } catch (_: Exception) {
            0
        }
    }

    private fun rotateIfNeeded(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun createThumbnail(source: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(source.width, source.height)
        if (longest <= maxEdge) return source
        val scale = maxEdge.toFloat() / longest.toFloat()
        val w = max(1, (source.width * scale).roundToInt())
        val h = max(1, (source.height * scale).roundToInt())
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun computeInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var inSampleSize = 1
        val longest = max(width, height)
        while ((longest / inSampleSize) > maxEdge * 1.4f) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
