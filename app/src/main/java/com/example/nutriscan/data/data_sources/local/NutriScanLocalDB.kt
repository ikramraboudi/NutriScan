package com.example.nutriscan.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.nutriscan.data.data_sources.local.converters.Converters
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dto.MealEntryEntity
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.ProductEntity

/**
 * Base de données locale Room pour NutriScan (équivalent de CoinLocalDB dans Crypto).
 * Sert de Single Source of Truth (SSOT) pour le mode offline-first.
 */
@Database(
    entities = [
        ProductEntity::class,
        MealEntryEntity::class,
        NutritionGoalEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NutriScanLocalDB : RoomDatabase() {
    abstract val productDao: ProductDao
    abstract val mealEntryDao: MealEntryDao
    abstract val nutritionGoalDao: NutritionGoalDao
}
