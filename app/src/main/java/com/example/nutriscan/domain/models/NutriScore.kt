package com.example.nutriscan.domain.models

/**
 * Note Nutri-Score officielle (A à E) ou inconnue.
 */
enum class NutriScore {
    A, B, C, D, E, UNKNOWN;

    companion object {
        /** Parse la lettre Nutri-Score (A..E) ou retourne UNKNOWN. */
        fun fromString(grade: String?): NutriScore {
            return when (grade?.trim()?.uppercase()) {
                "A" -> A
                "B" -> B
                "C" -> C
                "D" -> D
                "E" -> E
                else -> UNKNOWN
            }
        }
    }
}
