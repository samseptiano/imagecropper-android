package com.samseptiano.imagecropper.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

object Helper {

    /**
     * Decode a Uri into a Bitmap with correct EXIF orientation applied.
     * Uses BitmapFactory only (no ImageDecoder) so orientation is fully under our control
     * and works the same for camera + gallery on all API levels.
     */
    fun Uri.toBitmap(context: Context): Bitmap? {
        return try {
            // 1. Read orientation first
            val orientation = readExifOrientation(context, this)

            // 2. Decode the raw pixels (BitmapFactory never auto-rotates)
            val bitmap = context.contentResolver.openInputStream(this)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: return null

            // 3. Apply rotation / flip if needed
            applyOrientation(bitmap, orientation)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun readExifOrientation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input: InputStream ->
                val exif = ExifInterface(input)
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> {
                matrix.postRotate(90f)
            }
            ExifInterface.ORIENTATION_ROTATE_180 -> {
                matrix.postRotate(180f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> {
                matrix.postRotate(270f)
            }
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.postScale(1f, -1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> {
                // ORIENTATION_NORMAL or unknown → return original
                return bitmap
            }
        }

        return try {
            val result = Bitmap.createBitmap(
                bitmap,
                0, 0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )
            if (result != bitmap) {
                bitmap.recycle()
            }
            result
        } catch (e: OutOfMemoryError) {
            bitmap
        }
    }

    fun saveImage(context: Context, croppedImage: Bitmap) {
        val filename = "${System.currentTimeMillis()}.jpg"
        var fos: OutputStream? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            val resolver = context.contentResolver

            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/ImageCropper")
            }

            val imageUri = resolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )

            fos = imageUri?.let { resolver.openOutputStream(it) }

        } else {

            val imagesDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "ImageCropper"
            )

            imagesDir.mkdirs()

            val imageFile = File(imagesDir, filename)
            fos = FileOutputStream(imageFile)
        }

        fos?.use {
            croppedImage.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }

        Toast.makeText(context, "Image Saved to Pictures/ImageCropper", Toast.LENGTH_SHORT).show()
    }

    fun createImageUri(context: Context): Uri {

        val imageFile = File.createTempFile(
            "IMG_${System.currentTimeMillis()}",
            ".jpg",
            context.cacheDir
        )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            imageFile
        )
    }
}