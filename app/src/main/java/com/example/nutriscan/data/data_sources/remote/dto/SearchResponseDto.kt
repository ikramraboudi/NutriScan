package com.example.nutriscan.data.data_sources.remote.dto

/**
 * DTO distant représentant la réponse de recherche textuelle ou par catégorie d'Open Food Facts.
 */
data class SearchResponseDto(
    val count: Int? = null,
    val page: Int? = null,
    val page_count: Int? = null,
    val page_size: Int? = null,
    val products: List<ProductDto>? = emptyList()
)
