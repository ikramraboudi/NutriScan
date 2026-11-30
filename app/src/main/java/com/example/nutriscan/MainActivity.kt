package com.example.nutriscan

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nutriscan.ui.NutriScanApp
import com.example.nutriscan.ui.theme.AppThemeViewModel
import com.example.nutriscan.ui.theme.NutriScanTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    // Point d'entrée UI : configure edge-to-edge, thème, locale (FR/EN/AR) et sens LTR/RTL
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: AppThemeViewModel = hiltViewModel()
            val isDarkMode by themeViewModel.isDarkMode
            val savedLanguageCode by themeViewModel.languageCode

            LaunchedEffect(savedLanguageCode) {
                val targetCode = savedLanguageCode ?: return@LaunchedEffect
                val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                if (!currentTags.equals(targetCode, ignoreCase = true)) {
                    Locale.setDefault(Locale(targetCode))
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(targetCode)
                    )
                }
            }

            val activeLanguage = savedLanguageCode
                ?: AppCompatDelegate.getApplicationLocales()[0]?.language
                ?: Locale.getDefault().language
            val layoutDirection = if (activeLanguage.equals("ar", ignoreCase = true)) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                NutriScanTheme(darkTheme = isDarkMode) {
                    NutriScanApp()
                }
            }
        }
    }
}
