package com.example.nutriscan.common

/**
 * Filtre une saisie numérique décimale en acceptant le point ou la virgule
 * (convertie en point) et en limitant à un seul séparateur décimal.
 */
fun sanitizeDecimalInput(raw: String): String {
    val normalized = raw.replace(',', '.')
    val sb = StringBuilder()
    var hasDot = false
    for (ch in normalized) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !hasDot) {
            sb.append(ch)
            hasDot = true
        }
    }
    return sb.toString()
}
