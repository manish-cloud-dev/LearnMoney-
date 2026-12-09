package com.rupeedukaan.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rupeedukaan.app.ui.ShopScreen
import com.rupeedukaan.app.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFFF8F00),
                    secondary = Color(0xFF2E7D32),
                    background = Color(0xFFFFF8E1),
                    surface = Color.White
                )
            ) {
                val shopViewModel: ShopViewModel = viewModel()
                ShopScreen(
                    viewModel = shopViewModel,
                    onQuitApp = { finish() }
                )
            }
        }
    }
}
