package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.Product
import java.text.Normalizer
import javax.inject.Inject

/**
 * Use case faisant correspondre les allergènes déclarés en français dans le profil utilisateur
 * avec les tags Open Food Facts (ex: en:milk, en:nuts, en:gluten) et la liste d'ingrédients.
 */
class MatchAllergensUseCase @Inject constructor() {

    /** Retourne la liste des allergies utilisateur détectées dans les tags ou ingrédients du produit. */
    operator fun invoke(product: Product?, allergies: List<String>): List<String> {
        if (product == null || allergies.isEmpty()) return emptyList()

        val normalizedTags = product.allergens.map { normalizeText(it) }
        val normalizedAllergens = normalizeText(product.allergens.joinToString(" "))
        val normalizedIngredients = normalizeText(product.ingredientsText)
            .replace("beurre de cacao", " ")
            .replace("cocoa butter", " ")
            .replace("lait de coco", " ")
            .replace("coconut milk", " ")
            .replace("noix de coco", " ")
            .replace("noix de muscade", " ")
        val combinedText = "$normalizedAllergens $normalizedIngredients"

        return allergies.filter { allergy ->
            val keywords = synonymsForAllergy(allergy)
            keywords.any { keyword ->
                val normKeyword = normalizeText(keyword)
                normalizedTags.any { tag ->
                    tag == normKeyword || tag.endsWith(":$normKeyword") || tag.contains(normKeyword)
                } || Regex("""(?:^|[^a-z0-9])${Regex.escape(normKeyword)}(?:$|[^a-z0-9])""")
                    .containsMatchIn(combinedText)
            }
        }
    }

    /** Retourne les allergies du profil correspondant aux aliments détectés par l'IA. */
    operator fun invoke(detectedFoods: List<DetectedFood>, allergies: List<String>): List<String> {
        if (detectedFoods.isEmpty() || allergies.isEmpty()) return emptyList()

        val combinedNames = normalizeText(detectedFoods.joinToString(" ") { it.name })
            .replace("lait de coco", " ")
            .replace("beurre de cacao", " ")
            .replace("noix de coco", " ")
            .replace("noix de muscade", " ")
        return allergies.filter { allergy ->
            synonymsForAllergy(allergy).any { keyword ->
                val normKeyword = normalizeText(keyword)
                Regex("""(?:^|[^a-z0-9])${Regex.escape(normKeyword)}(?:$|[^a-z0-9])""")
                    .containsMatchIn(combinedNames)
            }
        }
    }

    /** Associe à chaque allergie FR ses synonymes bilingues FR/EN Open Food Facts. */
    private fun synonymsForAllergy(allergy: String): List<String> {
        val norm = normalizeText(allergy)
        return when {
            norm.contains("gluten") -> listOf(
                "gluten", "ble", "wheat", "seigle", "rye", "orge", "barley", "avoine", "oat", "oats", "epeautre", "spelt"
            )
            norm.contains("lactose") || norm.contains("lait") -> listOf(
                "lactose", "lait", "milk", "dairy", "lactoserum", "whey", "caseine", "casein", "creme", "cream", "beurre", "butter", "fromage", "cheese", "yaourt", "yogurt"
            )
            norm.contains("arachide") -> listOf(
                "arachide", "arachides", "peanut", "peanuts", "cacahuete", "cacahuetes"
            )
            norm.contains("coque") -> listOf(
                "fruits a coque", "nuts", "tree nuts", "treenuts", "noisette", "noisettes", "hazelnut", "hazelnuts",
                "amande", "amandes", "almond", "almonds", "noix", "walnut", "walnuts",
                "cajou", "cashew", "pistache", "pistachio", "pecan", "macadamia"
            )
            norm.contains("oeuf") || norm.contains("œuf") -> listOf(
                "oeuf", "oeufs", "egg", "eggs", "albumine", "albumin"
            )
            norm.contains("soja") -> listOf(
                "soja", "soy", "soya", "soybean", "soybeans"
            )
            norm.contains("poisson") -> listOf(
                "poisson", "poissons", "fish", "fishes", "thon", "saumon", "cabillaud", "morue"
            )
            norm.contains("crustace") -> listOf(
                "crustace", "crustaces", "crustacean", "crustaceans", "crevette", "crevettes", "shrimp", "crabe", "crab", "homard", "lobster"
            )
            norm.contains("sesame") -> listOf(
                "sesame", "sesame-seeds", "graines de sesame"
            )
            norm.contains("moutarde") -> listOf(
                "moutarde", "mustard"
            )
            else -> listOf(allergy)
        }
    }

    /** Supprime accents et ligatures (œ/æ) pour comparer de façon fiable. */
    private fun normalizeText(input: String): String {
        val replacedLigatures = input
            .replace("œ", "oe")
            .replace("Œ", "OE")
            .replace("æ", "ae")
            .replace("Æ", "AE")
        val decomposed = Normalizer.normalize(replacedLigatures, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().trim()
    }
}
