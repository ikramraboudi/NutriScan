package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.domain.models.DayStat
import com.example.nutriscan.domain.models.WeeklyStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

/**
 * Use case calculant les statistiques hebdomadaires, le respect des objectifs et la série de jours consécutifs (streak).
 */
class GetWeeklyStatsUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val goalRepository: GoalRepository
) {

    operator fun invoke(endDateStr: String? = null): Flow<Resource<WeeklyStats>> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

        val calendar = Calendar.getInstance()
        if (!endDateStr.isNullOrBlank()) {
            dateFormat.parse(endDateStr)?.let { calendar.time = it }
        }

        // Calcule les 7 derniers jours se terminant à la date choisie
        val last7Dates = mutableListOf<String>()
        val dayLabels = mutableListOf<String>()
        val tempCal = calendar.clone() as Calendar

        for (i in 6 downTo 0) {
            val c = calendar.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            last7Dates.add(dateFormat.format(c.time))
            dayLabels.add(dayLabelFormat.format(c.time).replace(".", "").replaceFirstChar { it.uppercase() })
        }

        val startDate = last7Dates.first()
        val endDate = last7Dates.last()

        val entriesFlow = mealRepository.observeEntriesBetween(startDate, endDate)
        val goalFlow = goalRepository.observeGoal()

        return entriesFlow.combine(goalFlow) { entriesData, goalData ->
            val entries = entriesData.map { it.toMealEntry() }
            val goalCalories = goalData?.dailyCalories ?: 2000
            val goalProteins = goalData?.dailyProteinsGrams ?: 130
            val goalCarbs = goalData?.dailyCarbsGrams ?: 220
            val goalFat = goalData?.dailyFatGrams ?: 65

            val dayStats = last7Dates.mapIndexed { index, date ->
                val dayEntries = entries.filter { it.date == date }
                val dayCalories = dayEntries.sumOf { it.calories }
                val dayProteins = dayEntries.sumOf { it.proteins }
                val dayCarbs = dayEntries.sumOf { it.carbs }
                val dayFat = dayEntries.sumOf { it.fat }
                val isGoalMet = dayCalories in (goalCalories * 0.85)..(goalCalories * 1.15) && dayEntries.isNotEmpty()

                DayStat(
                    date = date,
                    dayLabel = dayLabels[index],
                    calories = dayCalories,
                    proteins = dayProteins,
                    carbs = dayCarbs,
                    fat = dayFat,
                    isGoalMet = isGoalMet
                )
            }

            val totalCalories = dayStats.sumOf { it.calories }
            val daysWithMeals = dayStats.count { it.calories > 0 }
            val averageCalories = if (daysWithMeals > 0) totalCalories / daysWithMeals else 0.0
            val daysGoalMetCount = dayStats.count { it.isGoalMet }

            // Calcul du streak (série de jours consécutifs avec des repas enregistrés en remontant depuis le dernier jour)
            var streak = 0
            for (i in dayStats.indices.reversed()) {
                if (dayStats[i].calories > 0) {
                    streak++
                } else if (i == dayStats.lastIndex) {
                    // Si aujourd'hui n'est pas encore loggé, on ne brise pas forcément le streak d'hier
                    continue
                } else {
                    break
                }
            }

            Resource.Success(
                WeeklyStats(
                    days = dayStats,
                    averageCalories = averageCalories,
                    totalCalories = totalCalories,
                    streakDays = streak,
                    daysGoalMetCount = daysGoalMetCount,
                    goalCalories = goalCalories,
                    goalProteins = goalProteins,
                    goalCarbs = goalCarbs,
                    goalFat = goalFat
                )
            )
        }
    }
}
