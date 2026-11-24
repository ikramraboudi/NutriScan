package com.example.nutriscan.domain.models

/**
 * Recommandation alimentaire personnalisée basée sur les repas enregistrés et les objectifs.
 */
data class Recommendation(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String = "lightbulb",
    val category: String = "NUTRITION",
    val isPositive: Boolean = true
)
