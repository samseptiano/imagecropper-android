package com.samseptiano.imagecropper_demo.ui.theme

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.samseptiano.imagecropper.ui.CropScreen
import com.samseptiano.imagecropper.util.Helper


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            MyAppTheme {
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Welcome to ImageCropper")
                        Spacer(Modifier.height(32.dp))
                        Button(onClick = { navController.navigate("crop") }) {
                            Text("Buka ImageCropper")
                        }
                    }
                }

                composable("crop") {
                    CropScreen(
                        onBackPressed = { navController.popBackStack() },
                        onSavedImage = { context, croppedImage ->
                            Helper.saveImage(context, croppedImage)
                        }
                    )
                }
            }
//            }
        }
    }
}