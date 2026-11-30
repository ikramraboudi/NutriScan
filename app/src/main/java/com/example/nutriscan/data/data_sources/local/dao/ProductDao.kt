package com.example.nutriscan.data.data_sources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.nutriscan.data.data_sources.local.dto.ProductEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) pour les produits alimentaires (cache disque et historique des scans).
 */
@Dao
interface ProductDao {

    /** Récupère un produit mis en cache disque pour cet utilisateur et code-barres. */
    @Query("SELECT * FROM products WHERE userId = :userId AND barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(userId: String, barcode: String): ProductEntity?

    /** Insère ou remplace un produit consulté dans Room. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    /** Met en cache les résultats de recherche sans écraser les produits déjà scannés. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProductsIfAbsent(products: List<ProductEntity>)

    /** Marque un produit déjà mis en cache comme scanné avec un horodatage actualisé. */
    @Query("UPDATE products SET isScanned = 1, scannedAt = :scannedAt WHERE userId = :userId AND barcode = :barcode")
    suspend fun markProductAsScanned(userId: String, barcode: String, scannedAt: Long)

    /** Observe l'historique des produits scannés par l'utilisateur (les plus récents d'abord). */
    @Query("SELECT * FROM products WHERE userId = :userId AND isScanned = 1 ORDER BY scannedAt DESC")
    fun observeScanHistory(userId: String): Flow<List<ProductEntity>>

    /** Effectue une recherche locale SQL en mode hors-ligne (max 30 résultats). */
    @Query("SELECT * FROM products WHERE userId = :userId AND (name LIKE '%' || :query || '%' OR brands LIKE '%' || :query || '%') ORDER BY scannedAt DESC LIMIT 30")
    suspend fun searchLocalProducts(userId: String, query: String): List<ProductEntity>

    /** Supprime un produit de l'historique local de l'utilisateur. */
    @Query("DELETE FROM products WHERE userId = :userId AND barcode = :barcode")
    suspend fun deleteProduct(userId: String, barcode: String)

    /** Vide tout le cache produits local de l'utilisateur. */
    @Query("DELETE FROM products WHERE userId = :userId")
    suspend fun clearAllProducts(userId: String)
}
