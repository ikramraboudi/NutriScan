package com.example.nutriscan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nutriscan.ui.NutriScanApp
import com.example.nutriscan.ui.theme.AppThemeViewModel
import com.example.nutriscan.ui.theme.NutriScanTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: AppThemeViewModel = hiltViewModel()
            val isDarkMode by themeViewModel.isDarkMode
            NutriScanTheme(darkTheme = isDarkMode) {
                NutriScanApp()
            }
        }
    }
}
