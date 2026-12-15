package com.example.collectiontracker.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

/** Photo files on disk. Saved in private app storage, so no storage permission is needed */
object PhotoStorage {

    private const val PHOTO_DIR = "photos"
    private const val MAX_SAVED_SIZE = 1600   // longest side in pixels
    private const val JPEG_QUALITY = 90

    /** A new unique file for a photo */
    fun createPhotoFile(context: Context): File {
        val dir = File(context.filesDir, PHOTO_DIR).apply { mkdirs() }
        return File(dir, "item_${System.currentTimeMillis()}.jpg")
    }

    /** Saves the camera image rotated upright and scaled down to MAX_SAVED_SIZE */
    fun saveUpright(bitmap: Bitmap, rotationDegrees: Int, file: File) {
        val scale = min(1f, MAX_SAVED_SIZE.toFloat() / max(bitmap.width, bitmap.height))
        val matrix = Matrix().apply {
            postRotate(rotationDegrees.toFloat())
            postScale(scale, scale)
        }
        val upright = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        // use closes the stream even if writing fails
        FileOutputStream(file).use { stream ->
            upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
        }
        if (upright != bitmap) upright.recycle()   // free memory straight away
    }

    /** Loads a photo no bigger than about [maxSize] pixels. Null if the file is missing */
    fun loadBitmap(path: String, maxSize: Int): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null

        // 1st pass - read only the image size, not the pixels
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)

        // Halve the size until it's just above maxSize (small thumbnails use little memory)
        var sampleSize = 1
        while (bounds.outWidth / (sampleSize * 2) >= maxSize &&
            bounds.outHeight / (sampleSize * 2) >= maxSize
        ) {
            sampleSize *= 2
        }

        // 2nd pass - decode the smaller version
        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sampleSize })
    }

    /** Deletes a photo file. Safe to call with null or a missing file */
    fun deletePhoto(path: String?) {
        if (path != null) File(path).delete()
    }
}