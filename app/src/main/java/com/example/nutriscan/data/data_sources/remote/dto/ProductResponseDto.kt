package com.example.nutriscan.data.data_sources.remote.dto

/**
 * DTO distant représentant la réponse enveloppe lors de la requête produit par code-barres.
 */
data class ProductResponseDto(
    val code: String? = null,
    val status: Int? = null,
    val status_verbose: String? = null,
    val product: ProductDto? = null
)
