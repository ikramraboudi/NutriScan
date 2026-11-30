package com.example.nutriscan.ui

/**
 * Définition scellée des routes de navigation pour l'ensemble de l'application NutriScan.
 * Suit le pattern de Clean Architecture utilisé dans l'application de référence Crypto.
 */
sealed class Screen(val route: String) {

    // Écrans d'authentification
    object Login : Screen("login_screen")
    object Register : Screen("register_screen")

    // Écrans principaux avec barre de navigation inférieure
    object Home : Screen("home_screen")
    object Diary : Screen("diary_screen")
    object Progress : Screen("progress_screen")
    object Profile : Screen("profile_screen")

    // Écrans de scan et recherche
    object Scanner : Screen("scanner_screen")
    object MealScan : Screen("meal_scan_screen")
    object Search : Screen("search_screen")
    object ScanHistory : Screen("scan_history_screen")

    // Écrans de résultats
    object ProductResult : Screen("product_result_screen/{barcode}?isScanned={isScanned}") {
        /** Construit la route de fiche produit pour un code-barres donné. */
        fun createRoute(barcode: String, isScanned: Boolean = false): String =
            if (isScanned) "product_result_screen/$barcode?isScanned=true" else "product_result_screen/$barcode"
    }
    object MealResult : Screen("meal_result_screen")

    // Écrans de gestion et édition
    object AddMeal : Screen("add_meal_screen?mealType={mealType}&date={date}&mealId={mealId}") {
        /** Construit la route d'ajout ou d'édition de repas avec paramètres optionnels. */
        fun createRoute(mealType: String? = null, date: String? = null, mealId: Long? = null): String {
            val params = mutableListOf<String>()
            if (!mealType.isNullOrBlank()) params.add("mealType=$mealType")
            if (!date.isNullOrBlank()) params.add("date=$date")
            if (mealId != null && mealId > 0L) params.add("mealId=$mealId")
            return if (params.isEmpty()) "add_meal_screen" else "add_meal_screen?${params.joinToString("&")}"
        }
    }
    object History : Screen("history_screen")
    object GoalEdit : Screen("goal_edit_screen")
}
