package com.example.nutriscan.data.data_sources.local

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.repositories.models.ProductData
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cache mémoire (In-Memory Cache) pour un accès ultra-rapide (niveau 1 de la stratégie de cache offline-first).
 * Stocke les derniers produits consultés en mémoire vive via une table LRU thread-safe.
 */
@Singleton
class ProductMemoryCache @Inject constructor() {

    private val cache = object : LinkedHashMap<String, ProductData>(16, 0.75f, true) {
        // Évince l'entrée la moins récemment utilisée au-delà de la capacité max
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ProductData>?): Boolean {
            return size > Constants.PRODUCT_CACHE_SIZE
        }
    }

    /**
     * Récupère un produit depuis le cache mémoire par son code-barres.
     */
    fun get(barcode: String): ProductData? {
        if (barcode.isBlank()) return null
        return synchronized(cache) {
            cache[barcode]
        }
    }

    /**
     * Enregistre ou met à jour un produit dans le cache mémoire.
     */
    fun put(barcode: String, product: ProductData) {
        if (barcode.isNotBlank()) {
            synchronized(cache) {
                cache[barcode] = product
            }
        }
    }

    /**
     * Supprime un produit spécifique du cache mémoire.
     */
    fun remove(barcode: String) {
        if (barcode.isNotBlank()) {
            synchronized(cache) {
                cache.remove(barcode)
            }
        }
    }

    /**
     * Vide intégralement le cache mémoire.
     */
    fun clear() {
        synchronized(cache) {
            cache.clear()
        }
    }

    /**
     * Supprime du cache mémoire toutes les clés correspondant à un utilisateur donné.
     */
    fun removeByPrefix(prefix: String) {
        if (prefix.isBlank()) return
        synchronized(cache) {
            cache.keys.removeAll { it.startsWith(prefix) }
        }
    }

    /**
     * Retourne le nombre d'éléments actuellement présents dans le cache mémoire.
     */
    fun size(): Int {
        return synchronized(cache) {
            cache.size
        }
    }
}
