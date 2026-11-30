package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.toMealEntry
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.Recommendation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Use case générant des recommandations alimentaires intelligentes basées sur les repas
 * déjà enregistrés, l'avancement calorique et les allergies de l'utilisateur.
 */
class GetRecommendationsUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val goalRepository: GoalRepository
) {

    /** Produit les conseils du jour (protéines, reste calorique, hydratation, allergies). */
    operator fun invoke(date: String): Flow<Resource<List<Recommendation>>> {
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
            val allergies = goalData?.allergies ?: emptyList()
            val healthConditions = goalData?.healthConditions.orEmpty()
                .mapNotNull { HealthCondition.fromCode(it) }
                .distinct()

            val recommendations = mutableListOf<Recommendation>()

            // 0. Conseils ciblés selon les conditions de santé sélectionnées dans le profil
            healthConditions.forEach { condition ->
                recommendations.add(buildConditionRecommendation(condition))
            }

            // 1. Recommandation protéique
            if (totalProteins < (goalProteins * 0.5) && totalCalories > 500) {
                recommendations.add(
                    Recommendation(
                        id = "rec_proteins",
                        title = "Augmentez vos protéines",
                        description = "Vous n'avez atteint que ${(totalProteins).toInt()}g sur vos ${goalProteins}g cibles. Pensez aux œufs, au poulet, au poisson ou au tofu pour le prochain repas.",
                        iconName = "fitness",
                        category = "MACROS",
                        isPositive = false
                    )
                )
            } else if (totalProteins >= (goalProteins * 0.8)) {
                recommendations.add(
                    Recommendation(
                        id = "rec_proteins_ok",
                        title = "Bravo pour vos protéines !",
                        description = "Votre apport protéique est optimal aujourd'hui (${totalProteins.toInt()}g / ${goalProteins}g).",
                        iconName = "check",
                        category = "MACROS",
                        isPositive = true
                    )
                )
            }

            // 2. Gestion du reste calorique
            val remainingCalories = goalCalories - totalCalories
            if (remainingCalories > 600) {
                recommendations.add(
                    Recommendation(
                        id = "rec_dinner_budget",
                        title = "Budget calorique disponible",
                        description = "Il vous reste ${remainingCalories.toInt()} kcal pour votre prochain repas. Privilégiez des légumes de saison et des féculents complets.",
                        iconName = "restaurant",
                        category = "CALORIES",
                        isPositive = true
                    )
                )
            } else if (remainingCalories < 0) {
                recommendations.add(
                    Recommendation(
                        id = "rec_over_budget",
                        title = "Objectif calorique dépassé",
                        description = "Vous avez dépassé de ${(-remainingCalories).toInt()} kcal votre cible. Privilégiez une tisane ou une marche légère ce soir.",
                        iconName = "warning",
                        category = "CALORIES",
                        isPositive = false
                    )
                )
            }

            // 3. Hydratation et fibres
            recommendations.add(
                Recommendation(
                    id = "rec_water_fiber",
                    title = "Hydratation & Fibres",
                    description = "N'oubliez pas de boire au moins 1,5L d'eau tout au long de la journée pour accompagner votre digestion.",
                    iconName = "water",
                    category = "HYDRATATION",
                    isPositive = true
                )
            )

            // 4. Rappel allergies si configurées
            if (allergies.isNotEmpty()) {
                recommendations.add(
                    Recommendation(
                        id = "rec_allergens",
                        title = "Surveillance allergènes active",
                        description = "NutriScan vérifie automatiquement la présence de : ${allergies.joinToString(", ")} lors de vos scans.",
                        iconName = "shield",
                        category = "SANTÉ",
                        isPositive = true
                    )
                )
            }

            Resource.Success(recommendations)
        }
    }

    /** Construit une recommandation nutritionnelle ciblée pour une condition de santé du profil. */
    private fun buildConditionRecommendation(condition: HealthCondition): Recommendation {
        return when (condition) {
            HealthCondition.DIABETES -> Recommendation(
                id = REC_HEALTH_DIABETES_ID,
                title = "Repère glycémie — Diabète",
                description = "Privilégiez les glucides complexes riches en fibres et limitez les sucres ajoutés (> 12 g/100 g). Repère nutritionnel indicatif, ne remplace pas un avis médical.",
                iconName = "health",
                category = "SANTÉ",
                isPositive = true
            )
            HealthCondition.HYPERTENSION -> Recommendation(
                id = REC_HEALTH_HYPERTENSION_ID,
                title = "Repère sodium — Hypertension",
                description = "Limitez les aliments riches en sel (> 1,2 g/100 g) et assaisonnez avec des herbes et épices. Repère nutritionnel indicatif, ne remplace pas un avis médical.",
                iconName = "health",
                category = "SANTÉ",
                isPositive = true
            )
            HealthCondition.CHOLESTEROL -> Recommendation(
                id = REC_HEALTH_CHOLESTEROL_ID,
                title = "Repère lipides — Cholestérol",
                description = "Réduisez les graisses saturées (> 5 g/100 g) et favorisez les huiles végétales et poissons gras. Repère nutritionnel indicatif, ne remplace pas un avis médical.",
                iconName = "health",
                category = "SANTÉ",
                isPositive = true
            )
        }
    }

    companion object {
        const val REC_HEALTH_DIABETES_ID = "rec_health_diabetes"
        const val REC_HEALTH_HYPERTENSION_ID = "rec_health_hypertension"
        const val REC_HEALTH_CHOLESTEROL_ID = "rec_health_cholesterol"
    }
}
