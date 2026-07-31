package com.samseptiano.imagecropper.util.permission

import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.samseptiano.imagecropper.util.permission.PermissionUtil.ShowSettingDialog

/**
 * Created by samuel.septiano on 31/07/2026.
 */

@Composable
fun permissionRequester(
    onGranted: () -> Unit,
    onDenied: () -> Unit
): (Array<String>) -> Unit {

    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->

        val granted = result.values.all { it }

        if (granted) {
            onGranted()
        } else {

            ShowSettingDialog(context)
            onDenied()

        }
    }

    return { permissions ->

        val allGranted = permissions.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) {
            onGranted()
        } else {
            launcher.launch(permissions)
        }
    }
}