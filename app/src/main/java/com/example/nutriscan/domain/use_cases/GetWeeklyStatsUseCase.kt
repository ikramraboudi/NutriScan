package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.domain.models.ActivityAdviceType
import com.example.nutriscan.domain.models.DayStat
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.WeeklyStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Use case calculant les statistiques hebdomadaires, le respect des objectifs et la série de jours consécutifs (streak).
 */
class GetWeeklyStatsUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val goalRepository: GoalRepository
) {

    /** Calcule bilan 7 jours glissants, moyenne, streak, BMR/TDEE et conseil d'activité. */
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
            val profile = goalData?.toNutritionGoal() ?: NutritionGoal()
            val goalCalories = profile.dailyCalories
            val goalProteins = profile.dailyProteinsGrams
            val goalCarbs = profile.dailyCarbsGrams
            val goalFat = profile.dailyFatGrams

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

            val activityCode = SuggestNutritionGoalUseCase.normalizeActivityLevel(profile.activityLevel)
            val bmr = SuggestNutritionGoalUseCase.calculateBmr(
                weightKg = profile.weightKg,
                heightCm = profile.heightCm,
                age = profile.age,
                gender = profile.gender
            )
            val tdee = bmr * SuggestNutritionGoalUseCase.activityMultiplier(activityCode)
            val estimatedBmr = bmr.roundToInt().coerceAtLeast(0)
            val estimatedTdee = tdee.roundToInt().coerceAtLeast(estimatedBmr)
            val estimatedActivityBurn = (estimatedTdee - estimatedBmr).coerceAtLeast(0)
            val calorieBalance = if (daysWithMeals > 0) (averageCalories - tdee).roundToInt() else 0
            val adviceType = resolveActivityAdvice(
                activityLevelCode = activityCode,
                averageCalories = averageCalories,
                tdee = tdee,
                hasLoggedMeals = daysWithMeals > 0
            )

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
                    goalFat = goalFat,
                    activityLevelCode = activityCode,
                    estimatedBmr = estimatedBmr,
                    estimatedTdee = estimatedTdee,
                    estimatedActivityBurn = estimatedActivityBurn,
                    calorieBalance = calorieBalance,
                    activityAdviceType = adviceType
                )
            )
        }
    }

    /** Associe au profil un conseil d'activité physique adapté au niveau et au TDEE. */
    private fun resolveActivityAdvice(
        activityLevelCode: String,
        averageCalories: Double,
        tdee: Double,
        hasLoggedMeals: Boolean
    ): ActivityAdviceType {
        return when (activityLevelCode) {
            "SEDENTARY" -> ActivityAdviceType.PRACTICE_SPORT
            "LIGHT" -> ActivityAdviceType.WALK_MORE
            "MODERATE" -> {
                if (hasLoggedMeals && averageCalories > tdee * 1.15) {
                    ActivityAdviceType.MODERATE_BOOST
                } else {
                    ActivityAdviceType.KEEP_GOOD_PACE
                }
            }
            else -> ActivityAdviceType.EXCELLENT_MOMENTUM
        }
    }
}
