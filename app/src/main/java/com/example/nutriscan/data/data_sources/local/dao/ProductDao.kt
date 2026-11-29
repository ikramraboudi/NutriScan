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

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProductsIfAbsent(products: List<ProductEntity>)

    @Query("SELECT * FROM products WHERE isScanned = 1 ORDER BY scannedAt DESC")
    fun observeScanHistory(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR brands LIKE '%' || :query || '%' ORDER BY scannedAt DESC LIMIT 30")
    suspend fun searchLocalProducts(query: String): List<ProductEntity>

    @Query("DELETE FROM products WHERE barcode = :barcode")
    suspend fun deleteProduct(barcode: String)

    @Query("DELETE FROM products")
    suspend fun clearAllProducts()
}
