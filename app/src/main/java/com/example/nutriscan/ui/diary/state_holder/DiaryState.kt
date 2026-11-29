package com.example.nutriscan.ui.diary.state_holder

import com.example.nutriscan.domain.models.DailySummary
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.Recommendation
import com.example.nutriscan.ui.components.DayStreakInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * État immuable pour le tableau de bord d'accueil et le journal alimentaire quotidien.
 * Suit l'architecture MVVM réactive du projet de référence Crypto.
 */
data class DiaryState(
    val isLoading: Boolean = false,
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val userName: String = "Utilisateur NutriScan",
    val dailySummary: DailySummary? = null,
    val streakDays: Int = 0,
    val weeklyDays: List<DayStreakInfo> = emptyList(),
    val recommendations: List<Recommendation> = emptyList(),
    val waterMl: Int = 0,
    val waterGoalMl: Int = 2000,
    val editingMeal: MealEntry? = null,
    val error: String? = null
)
