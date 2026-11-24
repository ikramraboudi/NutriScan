package com.example.nutriscan.domain.models

/**
 * Score de santé global calculé (0 à 100) combinant Nutri-Score, NOVA et composition nutritionnelle.
 */
data class HealthScore(
    val score: Int,
    val label: String,
    val positivePoints: List<String> = emptyList(),
    val negativePoints: List<String> = emptyList()
)
