package com.example.nutriscan.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.nutriscan.data.data_sources.local.converters.Converters
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.local.dto.HydrationEntity
import com.example.nutriscan.data.data_sources.local.dto.MealEntryEntity
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.ProductEntity
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import com.example.nutriscan.data.data_sources.local.dto.UserEntity

/**
 * Base de données locale Room pour NutriScan (équivalent de CoinLocalDB dans Crypto).
 * Sert de Single Source of Truth (SSOT) pour le mode offline-first et l'isolation par utilisateur.
 */
@Database(
    entities = [
        ProductEntity::class,
        MealEntryEntity::class,
        NutritionGoalEntity::class,
        UserEntity::class,
        SessionEntity::class,
        HydrationEntity::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NutriScanLocalDB : RoomDatabase() {
    abstract val productDao: ProductDao
    abstract val mealEntryDao: MealEntryDao
    abstract val nutritionGoalDao: NutritionGoalDao
    abstract val userDao: UserDao
    abstract val sessionDao: SessionDao
    abstract val hydrationDao: HydrationDao
}
