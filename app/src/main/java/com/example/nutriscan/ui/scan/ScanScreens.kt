package com.example.nutriscan.ui.scan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BarcodeScannerScreen(
    onBarcodeDetected: (String) -> Unit = {},
    onNavigateToMealScan: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Scanner de code-barres (CameraX + ML Kit)", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun ProductResultScreen(
    barcode: String,
    onNavigateBack: () -> Unit = {},
    onNavigateToAlternative: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Fiche produit ($barcode)", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun MealScanScreen(
    onPhotoCaptured: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Reconnaissance IA de plat (Photo)", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun MealResultScreen(
    onNavigateToDiary: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Aliments reconnus par IA", style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun SearchScreen(
    onNavigateToProduct: (String) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Recherche manuelle de produits", style = MaterialTheme.typography.titleLarge)
    }
}
