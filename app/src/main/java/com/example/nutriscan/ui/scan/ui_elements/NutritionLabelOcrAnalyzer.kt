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

    fun pauseScanning() {
        isScanning = false
    }

    fun resumeScanning() {
        isScanning = true
    }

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
         * Supporte les formats d'étiquetage français et anglais.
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

            // 1. Extraction Calories (kcal ou kJ)
            val kcalRegex = Regex("""(?i)(?:énergie|energie|energy|calories|valeur\s+énergétique|kcal).*?(\d+(?:[.,]\d+)?)\s*(?:kcal|cal)""")
            val kcalMatch = kcalRegex.find(text)
            if (kcalMatch != null) {
                calories = kcalMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }
            if (calories == null) {
                // Recherche directe d'un nombre suivi de "kcal"
                val directKcal = Regex("""(\d+(?:[.,]\d+)?)\s*kcal""", RegexOption.IGNORE_CASE).find(text)
                if (directKcal != null) {
                    calories = directKcal.groupValues[1].replace(',', '.').toDoubleOrNull()
                }
            }
            if (calories == null) {
                // Si seulement kJ est présent : 1 kcal = 4.184 kJ
                val kjMatch = Regex("""(?i)(?:énergie|energie|energy).*?(\d+(?:[.,]\d+)?)\s*kj""").find(text)
                if (kjMatch != null) {
                    val kj = kjMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
                    if (kj != null && kj > 0) {
                        calories = Math.round(kj / 4.184).toDouble()
                    }
                }
            }

            // 2. Matières grasses / Lipides
            val fatRegex = Regex("""(?i)(?:matières\s+grasses|matieres\s+grasses|lipides|total\s+fat|fat)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val fatMatch = fatRegex.find(text)
            if (fatMatch != null) {
                fat = fatMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 3. Acides gras saturés
            val satFatRegex = Regex("""(?i)(?:acides\s+gras\s+saturés|acides\s+gras\s+satures|dont\s+saturés|dont\s+satures|saturated|saturates)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val satFatMatch = satFatRegex.find(text)
            if (satFatMatch != null) {
                saturatedFat = satFatMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 4. Glucides
            val carbsRegex = Regex("""(?i)(?:glucides|carbohydrate|carbohydrates|carbs)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val carbsMatch = carbsRegex.find(text)
            if (carbsMatch != null) {
                carbs = carbsMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 5. Dont sucres
            val sugarsRegex = Regex("""(?i)(?:dont\s+sucres|dont\s+sucre|of\s+which\s+sugars|sugars|sucres)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val sugarsMatch = sugarsRegex.find(text)
            if (sugarsMatch != null) {
                sugars = sugarsMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 6. Fibres
            val fiberRegex = Regex("""(?i)(?:fibres\s+alimentaires|fibres|dietary\s+fiber|fiber)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val fiberMatch = fiberRegex.find(text)
            if (fiberMatch != null) {
                fiber = fiberMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 7. Protéines
            val proteinRegex = Regex("""(?i)(?:protéines|proteines|protein|proteins)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val proteinMatch = proteinRegex.find(text)
            if (proteinMatch != null) {
                proteins = proteinMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            }

            // 8. Sel / Sodium
            val saltRegex = Regex("""(?i)(?:sel|salt)\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""")
            val saltMatch = saltRegex.find(text)
            if (saltMatch != null) {
                salt = saltMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
            } else {
                val sodiumMatch = Regex("""(?i)sodium\b[^\n\d]*(\d+(?:[.,]\d+)?)\s*g?""").find(text)
                if (sodiumMatch != null) {
                    val sodium = sodiumMatch.groupValues[1].replace(',', '.').toDoubleOrNull()
                    if (sodium != null) salt = Math.round(sodium * 2.5 * 100.0) / 100.0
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
    }
}
