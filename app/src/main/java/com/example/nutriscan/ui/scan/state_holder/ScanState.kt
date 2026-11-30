package com.example.nutriscan.ui.scan.state_holder

import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.HealthConditionAlert
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.Product

/**
 * Mode actif de capture du scanner.
 */
enum class ScanMode {
    BARCODE,
    NUTRITION_OCR
}

/**
 * État immuable de l'interface utilisateur pour l'ensemble du flux de scan,
 * recherche et analyse nutritionnelle.
 * Suit scrupuleusement le pattern d'état du projet de référence Crypto.
 */
data class ScanState(
    val isLoading: Boolean = false,
    val scanMode: ScanMode = ScanMode.BARCODE,
    val scannedBarcode: String? = null,
    val product: Product? = null,
    val isProductFromOfflineCache: Boolean = false,
    val alternatives: List<Product> = emptyList(),
    val searchResults: List<Product> = emptyList(),
    val scanHistory: List<Product> = emptyList(),
    val isSearching: Boolean = false,
    val searchQuery: String = "",
    val detectedFoods: List<DetectedFood> = emptyList(),
    val isAnalyzingMeal: Boolean = false,
    val mealImageUri: String? = null,
    val error: String? = null,
    val isTorchEnabled: Boolean = false,
    val userAllergies: List<String> = emptyList(),
    val allergenAlerts: List<String> = emptyList(),
    val userHealthConditions: List<HealthCondition> = emptyList(),
    val healthConditionAlerts: List<HealthConditionAlert> = emptyList(),
    val mealAllergenAlerts: List<String> = emptyList(),
    val searchAllergenAlertsByBarcode: Map<String, List<String>> = emptyMap(),
    val historyAllergenAlertsByBarcode: Map<String, List<String>> = emptyMap(),
    // OCR Tableau nutritionnel ML Kit
    val ocrNutriments: Nutriments? = null,
    val ocrRawText: String? = null
)
