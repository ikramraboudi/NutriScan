package com.example.nutriscan.data.data_sources.remote

import com.example.nutriscan.data.data_sources.remote.dto.ProductResponseDto
import com.example.nutriscan.data.data_sources.remote.dto.SearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface Retrofit pour l'API Open Food Facts (équivalent de CoinPaprikaApi dans Crypto).
 */
interface OpenFoodFactsApi {

    companion object {
        const val DEFAULT_FIELDS = "code,product_name,brands,image_url,image_front_small_url,quantity,serving_size,nutriscore_grade,nova_group,ingredients_text,allergens_tags,categories_tags,nutriments"
    }

    /**
     * Récupère les informations détaillées d'un produit alimentaire par son code-barres.
     */
    @GET("api/v2/product/{barcode}")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): ProductResponseDto

    /**
     * Recherche textuelle d'aliments par mot-clé.
     */
    @GET("cgi/search.pl")
    suspend fun searchProducts(
        @Query("search_terms") searchTerms: String,
        @Query("search_simple") searchSimple: Int = 1,
        @Query("action") action: String = "process",
        @Query("json") json: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): SearchResponseDto

    /**
     * Recherche d'alternatives plus saines dans la même catégorie avec un meilleur Nutri-Score.
     */
    @GET("api/v2/search")
    suspend fun getAlternatives(
        @Query("categories_tags_en") categoriesTagsEn: String,
        @Query("nutrition_grades_tags") nutritionGradesTags: String? = null,
        @Query("page_size") pageSize: Int = 10,
        @Query("fields") fields: String = DEFAULT_FIELDS
    ): SearchResponseDto
}
