package com.example.nutriscan

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application principale NutriScan annotée avec @HiltAndroidApp pour déclencher la génération de code Hilt.
 */
@HiltAndroidApp
class NutriScanApplication : Application()
