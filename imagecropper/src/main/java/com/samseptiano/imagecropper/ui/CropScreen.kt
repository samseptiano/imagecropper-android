package com.samseptiano.imagecropper.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samseptiano.imagecropper.CropDefaults
import com.samseptiano.imagecropper.CropRatio
import com.samseptiano.imagecropper.CropShape
import com.samseptiano.imagecropper.GridLinesType
import com.samseptiano.imagecropper.ImageCropper
import com.samseptiano.imagecropper.rememberCropController
import com.samseptiano.imagecropper.util.Helper.toBitmap

/**
 * ImageCropper Main Screen
 * Created by Samuel Septiano
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScreen(
    onBackPressed: () -> Unit = {},
    onSavedImage: (Context, Bitmap) -> Unit = { context: Context, bitmap: Bitmap -> }
) {

    val context = LocalContext.current

    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var cropShape by remember { mutableStateOf<CropShape>(CropShape.Original) }

    var gridLinesType by remember { mutableStateOf(GridLinesType.GRID) }
    var resetKey by remember { mutableStateOf(0) }

    val cropController = imageBitmap?.let {
        key(resetKey) {
            rememberCropController(
                bitmap = it,
                cropOptions = CropDefaults.cropOptions(
                    cropShape = cropShape,
                    gridLinesType = gridLinesType
                )
            )
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        imageBitmap = uri?.toBitmap(context)
    }

    Scaffold(
        topBar = {

            TopAppBar(
                title = { Text("ImageCropper") },

                navigationIcon = {

                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },

                actions = {
                    if (cropController != null) {

                        // Reset button
                        IconButton(
                            onClick = {
                                imagePicker.launch(PickVisualMediaRequest())
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Choose gallery",
                                tint = Color.Black
                            )
                        }

                        // Reset button
                        IconButton(
                            onClick = {
                                resetKey++
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                tint = Color.Black
                            )
                        }
                        //save button
                        IconButton(
                            onClick = {
                                cropController?.crop()?.let { cropped ->
                                    onSavedImage(context, cropped)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Save",
                                tint = Color.Black
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (cropController != null) {

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    IconButton(
                        onClick = { cropController.rotateAntiClockwise() }
                    ) {
                        Icon(
                            Icons.Default.RotateLeft,
                            contentDescription = "Rotate Left",
                            tint = Color.Black
                        )
                    }

                    IconButton(
                        onClick = { cropController.rotateClockwise() }
                    ) {
                        Icon(
                            Icons.Default.RotateRight,
                            contentDescription = "Rotate Right",
                            tint = Color.Black
                        )
                    }

                    IconButton(
                        onClick = { cropController.flipVertically() }
                    ) {
                        Icon(
                            Icons.Default.Flip,
                            contentDescription = "Flip Vertical",
                            tint = Color.Black
                        )
                    }

                    IconButton(
                        onClick = { cropController.flipHorizontally() }
                    ) {
                        Icon(
                            Icons.Default.Flip,
                            contentDescription = "Flip Horizontal",
                            tint = Color.Black
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                ImageCropper(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    cropController = cropController
                )

                Spacer(Modifier.height(16.dp))

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    SegmentedButton(
                        selected = cropShape == CropShape.FreeForm,
                        onClick = { cropShape = CropShape.FreeForm },
                        shape = SegmentedButtonDefaults.itemShape(0, 4)
                    ) {
                        Text("Free", fontSize = 12.sp)
                    }

                    SegmentedButton(
                        selected = cropShape == CropShape.Original,
                        onClick = { cropShape = CropShape.Original },
                        shape = SegmentedButtonDefaults.itemShape(1, 4)
                    ) {
                        Text("Original", fontSize = 12.sp)
                    }

                    SegmentedButton(
                        selected = cropShape is CropShape.AspectRatio &&
                                cropShape == CropShape.AspectRatio(CropRatio.SQUARE),

                        onClick = {
                            cropShape = CropShape.AspectRatio(CropRatio.SQUARE)
                            gridLinesType = GridLinesType.CROSSHAIR
                        },

                        shape = SegmentedButtonDefaults.itemShape(2, 4)
                    ) {
                        Text("1:1", fontSize = 12.sp)
                    }

                    SegmentedButton(
                        selected = cropShape is CropShape.AspectRatio &&
                                cropShape == CropShape.AspectRatio(CropRatio.LANDSCAPE_16_9),

                        onClick = {
                            cropShape = CropShape.AspectRatio(CropRatio.LANDSCAPE_16_9)
                            gridLinesType = GridLinesType.CROSSHAIR
                        },

                        shape = SegmentedButtonDefaults.itemShape(3, 4)
                    ) {
                        Text("16:9", fontSize = 12.sp)
                    }
                }

            } else {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest())
                        }
                    ) {
                        Text("Pick Image")
                    }
                }
            }
        }
    }
}