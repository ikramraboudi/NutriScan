package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.domain.models.DailySummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use case calculant le résumé nutritionnel de la journée (cumuls calories/macros, reste à consommer)
 * en combinant en temps réel les repas du jour et l'objectif utilisateur.
 */
class GetDailySummaryUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val goalRepository: GoalRepository
) {

    /** Combine repas du jour et objectif utilisateur pour calculer DailySummary. */
    operator fun invoke(date: String): Flow<Resource<DailySummary>> {
        val entriesFlow = mealRepository.observeEntriesByDate(date)
        val goalFlow = goalRepository.observeGoal()

        return entriesFlow.combine(goalFlow) { entriesData, goalData ->
            val entries = entriesData.map { it.toMealEntry() }
            val totalCalories = entries.sumOf { it.calories }
            val totalProteins = entries.sumOf { it.proteins }
            val totalCarbs = entries.sumOf { it.carbs }
            val totalFat = entries.sumOf { it.fat }

            val goalCalories = goalData?.dailyCalories ?: 2000
            val goalProteins = goalData?.dailyProteinsGrams ?: 130
            val goalCarbs = goalData?.dailyCarbsGrams ?: 220
            val goalFat = goalData?.dailyFatGrams ?: 65

            Resource.Success(
                DailySummary(
                    date = date,
                    totalCalories = totalCalories,
                    totalProteins = totalProteins,
                    totalCarbs = totalCarbs,
                    totalFat = totalFat,
                    goalCalories = goalCalories,
                    goalProteins = goalProteins,
                    goalCarbs = goalCarbs,
                    goalFat = goalFat,
                    entries = entries
                )
            )
        }
    }
}
