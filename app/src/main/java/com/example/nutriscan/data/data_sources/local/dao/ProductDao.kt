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

    @Query("SELECT * FROM products WHERE userId = :userId AND barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(userId: String, barcode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProductsIfAbsent(products: List<ProductEntity>)

    @Query("SELECT * FROM products WHERE userId = :userId AND isScanned = 1 ORDER BY scannedAt DESC")
    fun observeScanHistory(userId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE userId = :userId AND (name LIKE '%' || :query || '%' OR brands LIKE '%' || :query || '%') ORDER BY scannedAt DESC LIMIT 30")
    suspend fun searchLocalProducts(userId: String, query: String): List<ProductEntity>

    @Query("DELETE FROM products WHERE userId = :userId AND barcode = :barcode")
    suspend fun deleteProduct(userId: String, barcode: String)

    @Query("DELETE FROM products WHERE userId = :userId")
    suspend fun clearAllProducts(userId: String)
}
