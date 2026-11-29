package com.example.nutriscan.common

/**
 * Constantes globales de l'application NutriScan.
 */
object Constants {
    // Open Food Facts API
    const val OPEN_FOOD_FACTS_BASE_URL = "https://world.openfoodfacts.org/"
    const val OPEN_FOOD_FACTS_USER_AGENT = "NutriScan/1.0 (contact@nutriscan.com)"

    // Gemini API (Vision IA)
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    const val GEMINI_MODEL = "gemini-flash-lite-latest"

    // Clés d'arguments de navigation
    const val PARAM_BARCODE = "barcode"

    // Base de données Room
    const val DATABASE_NAME = "nutriscan_db"

    // Cache mémoire (nombre maximum d'éléments dans le LruCache)
    const val PRODUCT_CACHE_SIZE = 100

    // Identifiant par défaut lorsqu'aucun utilisateur n'est connecté
    const val GUEST_USER_ID = "guest"
}
