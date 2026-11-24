package com.example.nutriscan.ui.progress.state_holder

import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.WeeklyStats

/**
 * État immuable pour l'écran de statistiques, graphiques et historique complet des repas.
 */
data class ProgressState(
    val isLoading: Boolean = false,
    val weeklyStats: WeeklyStats? = null,
    val historyEntries: List<MealEntry> = emptyList(),
    val error: String? = null
)
