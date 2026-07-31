package com.samseptiano.imagecropper.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samseptiano.imagecropper.R
import com.samseptiano.imagecropper.CropDefaults
import com.samseptiano.imagecropper.CropRatio
import com.samseptiano.imagecropper.CropShape
import com.samseptiano.imagecropper.GridLinesType
import com.samseptiano.imagecropper.ImageCropper
import com.samseptiano.imagecropper.rememberCropController

/**
 * ImageCropper Main Screen
 * Created by Samuel Septiano
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScreen(
    bitmap: Bitmap,
    onBackPressed: () -> Unit = {},
    onSavedImage: (Bitmap) -> Unit
) {

    var cropShape by remember {
        mutableStateOf<CropShape>(CropShape.Original)
    }

    var gridLinesType by remember {
        mutableStateOf(GridLinesType.GRID)
    }

    var resetKey by remember {
        mutableStateOf(0)
    }

    val cropController = key(
        resetKey,
        cropShape,
        gridLinesType
    ) {

        rememberCropController(
            bitmap = bitmap,
            cropOptions = CropDefaults.cropOptions(
                cropShape = cropShape,
                gridLinesType = gridLinesType
            )
        )
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(stringResource(R.string.title))
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBackPressed
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            null,
                            tint = Color.Black
                        )
                    }
                },

                actions = {

                    IconButton(
                        onClick = {
                            resetKey++
                        }
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            null,
                            tint = Color.Black
                        )
                    }

                    IconButton(
                        onClick = {

                            cropController.crop().let {
                                onSavedImage(it)
                            }

                        }
                    ) {
                        Icon(
                            Icons.Default.Check,
                            null,
                            tint = Color.Black
                        )
                    }

                }

            )

        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            Spacer(
                Modifier.height(12.dp)
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.SpaceEvenly

            ) {

                IconButton(
                    onClick = {
                        cropController.rotateAntiClockwise()
                    }
                ) {

                    Icon(
                        Icons.Default.RotateLeft,
                        null
                    )

                }

                IconButton(
                    onClick = {
                        cropController.rotateClockwise()
                    }
                ) {

                    Icon(
                        Icons.Default.RotateRight,
                        null
                    )

                }

                IconButton(
                    onClick = {
                        cropController.flipVertically()
                    }
                ) {

                    Icon(
                        Icons.Default.Flip,
                        null
                    )

                }

                IconButton(
                    onClick = {
                        cropController.flipHorizontally()
                    }
                ) {

                    Icon(
                        Icons.Default.Flip,
                        null
                    )

                }

            }

            Spacer(
                Modifier.height(12.dp)
            )

            ImageCropper(

                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                cropController = cropController

            )

            Spacer(
                Modifier.height(16.dp)
            )

            SingleChoiceSegmentedButtonRow(

                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),

            ) {

                SegmentedButton(

                    selected = cropShape == CropShape.FreeForm,

                    onClick = {
                        cropShape = CropShape.FreeForm
                        gridLinesType = GridLinesType.GRID
                    },

                    shape = SegmentedButtonDefaults.itemShape(0, 5)

                ) {

                    Icon(
                        painter = painterResource(R.drawable.ic_crop_free),
                        contentDescription = "Free",
                        tint = Color.Black
                    )

                }

                SegmentedButton(

                    selected = cropShape == CropShape.Original,

                    onClick = {
                        cropShape = CropShape.Original
                        gridLinesType = GridLinesType.GRID
                    },

                    shape = SegmentedButtonDefaults.itemShape(1, 5)

                ) {

                    Icon(
                        painter = painterResource(R.drawable.ic_crop_original),
                        contentDescription = "Original",
                        tint = Color.Black
                    )

                }

                SegmentedButton(

                    selected =
                        cropShape ==
                                CropShape.AspectRatio(CropRatio.SQUARE),

                    onClick = {

                        cropShape =
                            CropShape.AspectRatio(
                                CropRatio.SQUARE
                            )

                        gridLinesType =
                            GridLinesType.CROSSHAIR

                    },

                    shape = SegmentedButtonDefaults.itemShape(2, 5)

                ) {

                    Text(
                        stringResource(R.string.lbl_crop_1_1),
                        fontSize = 12.sp
                    )


                }
                SegmentedButton(

                    selected =
                        cropShape ==
                                CropShape.AspectRatio(
                                    CropRatio.LANDSCAPE_4_3
                                ),

                    onClick = {

                        cropShape =
                            CropShape.AspectRatio(
                                CropRatio.LANDSCAPE_4_3
                            )

                        gridLinesType =
                            GridLinesType.CROSSHAIR

                    },

                    shape = SegmentedButtonDefaults.itemShape(3, 3)

                ) {

                    Text(
                        stringResource(R.string.lbl_crop_4_3),
                        fontSize = 12.sp
                    )

                }
                SegmentedButton(

                    selected =
                        cropShape ==
                                CropShape.AspectRatio(
                                    CropRatio.LANDSCAPE_16_9
                                ),

                    onClick = {

                        cropShape =
                            CropShape.AspectRatio(
                                CropRatio.LANDSCAPE_16_9
                            )

                        gridLinesType =
                            GridLinesType.CROSSHAIR

                    },

                    shape = SegmentedButtonDefaults.itemShape(4, 5)

                ) {

                    Text(
                        stringResource(R.string.lbl_crop_16_9),
                        fontSize = 12.sp
                    )

                }

            }

            Spacer(
                Modifier.height(16.dp)
            )

        }

    }

}