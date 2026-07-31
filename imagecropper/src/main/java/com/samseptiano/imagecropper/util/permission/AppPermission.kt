package com.samseptiano.imagecropper.util.permission
import android.Manifest
import android.os.Build

/**
 * Created by samuel.septiano on 29/07/2026.
 */

object AppPermission {

    fun camera() = arrayOf(
        Manifest.permission.CAMERA
    )

    fun gallery() =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }

    fun cameraAndGallery() =
        camera() + gallery()
}