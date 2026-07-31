package com.samseptiano.imagecropper.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.samseptiano.imagecropper.R
import com.samseptiano.imagecropper.util.Helper.createImageUri
import com.samseptiano.imagecropper.util.Helper.toBitmap

/**
 * Created by samuel.septiano on 31/07/2026.
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImagePickerBottomSheet(
    show: Boolean,
    onDismiss: () -> Unit,
    onImageSelected: (Bitmap) -> Unit
) {

    if (!show) return

    val context = LocalContext.current

    var photoUri by remember {
        mutableStateOf<Uri?>(null)
    }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri ->

            onDismiss()

            uri?.toBitmap(context)?.let {
                onImageSelected(it)
            }

        }

    /*
        Resolution comparison
        TakePicturePreview() --Thumbnail (typically 320×240 to 1280×720 depending on device)
        TakePicture()        --Full camera resolution (12MP, 48MP, etc.)
    */

    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->

            if (success) {
                onDismiss()
                photoUri?.toBitmap(context)?.let { bitmap ->
                    onImageSelected(bitmap)
                }
            }

        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )
    ) {

        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    photoUri = createImageUri(context)

                    photoUri?.let {
                        cameraLauncher.launch(it)
                    }

                },
            headlineContent = {
                Text(stringResource(R.string.lbl_open_camera))
            },
            leadingContent = {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null
                )
            },
            supportingContent = {
                Text(stringResource(R.string.lbl_take_a_new_photo))
            }
        )

        ListItem(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {

                    galleryLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )

                },
            headlineContent = {
                Text(stringResource(R.string.lbl_pick_gallery))
            },
            leadingContent = {
                Icon(
                    Icons.Default.PhotoLibrary,
                    contentDescription = null
                )
            },
            supportingContent = {
                Text(stringResource(R.string.lbl_choose_from_gallery))
            }
        )
    }
}