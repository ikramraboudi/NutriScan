package com.example.nutriscan.di

import android.app.Application
import androidx.room.Room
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

    @Provides
    @Singleton
    fun provideDatabase(app: Application): NutriScanLocalDB {
        return Room.databaseBuilder(
            app,
            NutriScanLocalDB::class.java,
            Constants.DATABASE_NAME
        ).fallbackToDestructiveMigration()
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
