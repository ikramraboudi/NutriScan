package com.example.nutriscan.common

/**
 * Enveloppe générique pour propager les états de données (Succès, Erreur, Chargement).
 * Identique à l'implémentation de référence dans Crypto.
 */
sealed class Resource<T>(val data: T? = null, val message: String? = null) {
    class Success<T>(data: T, message: String? = null) : Resource<T>(data, message)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T>(data: T? = null) : Resource<T>(data)
}
