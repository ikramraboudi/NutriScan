package com.example.nutriscan.di

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.NutriScanLocalDB
import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module Hilt fournissant la base locale Room, les DAOs et le cache mémoire.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE nutrition_goals ADD COLUMN userName TEXT NOT NULL DEFAULT 'Utilisateur NutriScan'"
            )
            db.execSQL(
                "ALTER TABLE products ADD COLUMN isScanned INTEGER NOT NULL DEFAULT 1"
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE nutrition_goals ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'fr'"
            )
        }
    }

    @Provides
    @Singleton
    fun provideDatabase(app: Application): NutriScanLocalDB {
        return Room.databaseBuilder(
            app,
            NutriScanLocalDB::class.java,
            Constants.DATABASE_NAME
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideProductDao(db: NutriScanLocalDB): ProductDao {
        return db.productDao
    }

    @Provides
    @Singleton
    fun provideMealEntryDao(db: NutriScanLocalDB): MealEntryDao {
        return db.mealEntryDao
    }

    @Provides
    @Singleton
    fun provideNutritionGoalDao(db: NutriScanLocalDB): NutritionGoalDao {
        return db.nutritionGoalDao
    }

    @Provides
    @Singleton
    fun provideProductMemoryCache(): ProductMemoryCache {
        return ProductMemoryCache()
    }
}
