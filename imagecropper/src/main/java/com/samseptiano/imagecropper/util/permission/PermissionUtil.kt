package com.samseptiano.imagecropper.util.permission

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.samseptiano.imagecropper.R

/**
 * Created by samuel.septiano on 29/07/2026.
 */

object PermissionUtil {

    fun hasPermission(
        context: Context,
        permission: String
    ): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasPermissions(
        context: Context,
        permissions: Array<String>
    ): Boolean {
        return permissions.all {
            hasPermission(context, it)
        }
    }

    fun isPermissionPermanentlyDenied(
        activity: Activity,
        permission: String
    ): Boolean {
        return !ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            permission
        )
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun ShowSettingDialog(context: Context) {
        AlertDialog.Builder(context)
            .setTitle(R.string.lbl_permission_required)
            .setMessage(
                R.string.caption_permission_required
            )
            .setPositiveButton(R.string.lbl_settings) { _, _ ->
                openAppSettings(context)
            }
            .setNegativeButton(R.string.lbl_cancel, null)
            .show()
    }
}