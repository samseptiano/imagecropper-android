package com.samseptiano.imagecropper_demo.ui.theme

import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.samseptiano.imagecropper.ui.CropScreen
import com.samseptiano.imagecropper.ui.ImagePickerBottomSheet
import com.samseptiano.imagecropper.util.Helper
import com.samseptiano.imagecropper.util.permission.AppPermission
import com.samseptiano.imagecropper.util.permission.permissionRequester


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            MyAppTheme {
            val navController = rememberNavController()

            val context = LocalContext.current
            var buttonImageCropper by remember { mutableStateOf(false) }
            var bitmap by remember { mutableStateOf<Bitmap?>(null) }

            val permissions = AppPermission.cameraAndGallery()

            val requestPermission = permissionRequester(
                onGranted = {
                    buttonImageCropper = true
                },

                onDenied = {
                    // Show dialog / snackbar
                }

            )

            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Welcome to ImageCropper")
                        Spacer(Modifier.height(32.dp))
                        Button(onClick = {
                            requestPermission(permissions)
                        }) {
                            Text("Open ImageCropper")
                        }
                    }

                    ImagePickerBottomSheet(
                        show = buttonImageCropper,
                        onDismiss = {
                            buttonImageCropper = false
                        },
                        onImageSelected = {
                            bitmap = it
                        }
                    )

                    bitmap?.let {

                        CropScreen(

                            bitmap = it,

                            onBackPressed = {
                                bitmap = null
                            },

                            onSavedImage = { cropped ->

                                Helper.saveImage(context, cropped)
                                bitmap = null
                            }

                        )
                    }

                }

                composable("profile") {

                }
            }
//            }
        }
    }
}