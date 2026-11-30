package com.example.nutriscan.ui.scan.ui_elements

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.example.nutriscan.domain.models.Nutriments
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Analyseur d'images CameraX couplé à Google ML Kit Text Recognition pour la lecture
 * optique (OCR) des tableaux de valeurs nutritionnelles sur les emballages alimentaires.
 */
class NutritionLabelOcrAnalyzer(
    private val onNutritionParsed: (Nutriments, String) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    @Volatile
    private var isScanning = true

    /** Suspend la lecture OCR le temps de valider le dialogue de résultat. */
    fun pauseScanning() {
        isScanning = false
    }

    /** Relance la reconnaissance de texte OCR sur le flux caméra. */
    fun resumeScanning() {
        isScanning = true
    }

    /** Extrait le texte de la frame via ML Kit et déclenche le parsing nutritionnel. */
    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && isScanning) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    if (isScanning && visionText.text.isNotBlank()) {
                        val nutriments = parseNutritionText(visionText.text)
                        if (nutriments != null) {
                            isScanning = false
                            onNutritionParsed(nutriments, visionText.text)
                        }
                    }
                }
                .addOnFailureListener {
                    // Ignorer les erreurs d'une frame individuelle
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    companion object {
        /**
         * Analyse le texte brut extrait par l'OCR et extrait les valeurs nutritionnelles pour 100g.
         * Supporte les formats d'étiquetage français et anglais, y compris multi-colonnes (portion vs 100g).
         */
        fun parseNutritionText(text: String): Nutriments? {
            var calories: Double? = null
            var proteins: Double? = null
            var carbs: Double? = null
            var sugars: Double? = null
            var fat: Double? = null
            var saturatedFat: Double? = null
            var fiber: Double? = null
            var salt: Double? = null

            val colIndex = detectPer100gColumnIndex(text)

            // 1. Extraction Calories (kcal ou kJ)
            val energyLineRegex = Regex("""(?i)(?:énergie|energie|energy|calories|valeur\s+énergétique|kcal)[^\n]*""")
            val energyLineMatch = energyLineRegex.find(text)
            if (energyLineMatch != null) {
                val kcalMatches = Regex("""(\d+(?:[.,]\d+)?)\s*(?:kcal|cal)""", RegexOption.IGNORE_CASE)
                    .findAll(energyLineMatch.value)
                    .mapNotNull { it.groupValues[1].replace(',', '.').toDoubleOrNull() }
                    .toList()
                if (kcalMatches.isNotEmpty()) {
                    calories = kcalMatches.getOrNull(colIndex) ?: kcalMatches.firstOrNull()
                }
            }
            if (calories == null) {
                // Recherche directe d'un nombre suivi de "kcal"
                val directKcalMatches = Regex("""(\d+(?:[.,]\d+)?)\s*kcal""", RegexOption.IGNORE_CASE)
                    .findAll(text)
                    .mapNotNull { it.groupValues[1].replace(',', '.').toDoubleOrNull() }
                    .toList()
                if (directKcalMatches.isNotEmpty()) {
                    calories = directKcalMatches.getOrNull(colIndex) ?: directKcalMatches.firstOrNull()
                }
            }
            if (calories == null) {
                // Si seulement kJ est présent : 1 kcal = 4.184 kJ
                val kjLineMatch = Regex("""(?i)(?:énergie|energie|energy)[^\n]*""").find(text)
                if (kjLineMatch != null) {
                    val kjMatches = Regex("""(\d+(?:[.,]\d+)?)\s*kj""", RegexOption.IGNORE_CASE)
                        .findAll(kjLineMatch.value)
                        .mapNotNull { it.groupValues[1].replace(',', '.').toDoubleOrNull() }
                        .toList()
                    val kj = kjMatches.getOrNull(colIndex) ?: kjMatches.firstOrNull()
                    if (kj != null && kj > 0) {
                        calories = Math.round(kj / 4.184).toDouble()
                    }
                }
            }

            // 2. Matières grasses / Lipides
            fat = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:matières\s+grasses|matieres\s+grasses|lipides|total\s+fat|fat)\b"""),
                colIndex
            )

            // 3. Acides gras saturés
            saturatedFat = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:acides\s+gras\s+saturés|acides\s+gras\s+satures|dont\s+saturés|dont\s+satures|saturated|saturates)\b"""),
                colIndex
            )

            // 4. Glucides
            carbs = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:glucides|carbohydrate|carbohydrates|carbs)\b"""),
                colIndex
            )

            // 5. Dont sucres
            sugars = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:dont\s+sucres|dont\s+sucre|of\s+which\s+sugars|sugars|sucres)\b"""),
                colIndex
            )

            // 6. Fibres
            fiber = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:fibres\s+alimentaires|fibres|dietary\s+fiber|fiber)\b"""),
                colIndex
            )

            // 7. Protéines
            proteins = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:protéines|proteines|protein|proteins)\b"""),
                colIndex
            )

            // 8. Sel / Sodium
            salt = extractValueForColumn(
                text,
                Regex("""(?i)\b(?:sel|salt)\b"""),
                colIndex
            )
            if (salt == null) {
                val sodium = extractValueForColumn(text, Regex("""(?i)\bsodium\b"""), colIndex)
                if (sodium != null) {
                    salt = Math.round(sodium * 2.5 * 100.0) / 100.0
                }
            }

            // Estimation des calories par formule d'Atwater (4-4-9) si calories absentes
            if (calories == null && proteins != null && carbs != null && fat != null) {
                calories = Math.round((proteins * 4.0) + (carbs * 4.0) + (fat * 9.0)).toDouble()
            }

            // Critère de validité : calories identifiées OU au moins 2 macronutriments reconnus
            val recognizedCount = listOfNotNull(calories, proteins, carbs, fat).size
            if (recognizedCount >= 2 || (calories != null && calories > 0)) {
                return Nutriments(
                    calories = calories ?: 0.0,
                    proteins = proteins ?: 0.0,
                    carbs = carbs ?: 0.0,
                    sugars = sugars ?: 0.0,
                    fat = fat ?: 0.0,
                    saturatedFat = saturatedFat ?: 0.0,
                    fiber = fiber ?: 0.0,
                    salt = salt ?: 0.0
                )
            }
            return null
        }

        /**
         * Détecte si un en-tête multi-colonnes place "portion/serving" avant "100g",
         * auquel cas les valeurs pour 100g se trouvent en deuxième colonne (index 1).
         */
        private fun detectPer100gColumnIndex(text: String): Int {
            val per100gRegex = Regex("""(?i)(?:pour|per)?\s*100\s*(?:g|ml)\b""")
            val portionRegex = Regex("""(?i)(?:par\s+(?:portion|sachet|biscuit|part)|per\s+serving|\bportion\b)""")

            for (line in text.lineSequence()) {
                val per100gMatch = per100gRegex.find(line) ?: continue
                val portionMatch = portionRegex.find(line) ?: continue
                if (portionMatch.range.first < per100gMatch.range.first) {
                    return 1
                }
            }
            return 0
        }

        /** Extrait la valeur numérique de la colonne ciblée (en ignorant les "%"). */
        private fun extractValueForColumn(text: String, keywordRegex: Regex, columnIndex: Int): Double? {
            val linePattern = Regex("""${keywordRegex.pattern}([^\n]*)""", RegexOption.IGNORE_CASE)
            val lineMatch = linePattern.find(text) ?: return null
            val tail = lineMatch.groupValues[1]
            val values = Regex("""(\d+(?:[.,]\d+)?)\s*(?:g\b|mg\b|%)?""", RegexOption.IGNORE_CASE)
                .findAll(tail)
                .filter { !it.value.trim().endsWith("%") }
                .mapNotNull { it.groupValues[1].replace(',', '.').toDoubleOrNull() }
                .toList()
            if (values.isEmpty()) return null
            return values.getOrNull(columnIndex) ?: values.firstOrNull()
        }
    }
}
