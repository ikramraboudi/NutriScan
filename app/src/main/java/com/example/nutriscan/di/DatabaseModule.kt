package com.example.nutriscan.di

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.NutriScanLocalDB
import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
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
        // Ajoute les colonnes userName et isScanned (v1 -> v2)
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
        // Ajoute la préférence de langue dans les objectifs (v2 -> v3)
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE nutrition_goals ADD COLUMN languageCode TEXT NOT NULL DEFAULT 'fr'"
            )
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        // Active le multi-utilisateurs (users, sessions, hydrations + isolation par userId)
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `users` (
                    `userId` TEXT NOT NULL,
                    `fullName` TEXT NOT NULL,
                    `username` TEXT NOT NULL,
                    `email` TEXT NOT NULL,
                    `passwordHash` TEXT NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`userId`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `sessions` (
                    `id` INTEGER NOT NULL,
                    `activeUserId` TEXT,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `hydrations` (
                    `userId` TEXT NOT NULL,
                    `date` TEXT NOT NULL,
                    `waterMl` INTEGER NOT NULL,
                    PRIMARY KEY(`userId`, `date`)
                )
                """.trimIndent()
            )

            db.execSQL(
                "ALTER TABLE `meal_entries` ADD COLUMN `userId` TEXT NOT NULL DEFAULT 'guest'"
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `nutrition_goals_new` (
                    `userId` TEXT NOT NULL,
                    `id` INTEGER NOT NULL,
                    `userName` TEXT NOT NULL,
                    `dailyCalories` INTEGER NOT NULL,
                    `dailyProteinsGrams` INTEGER NOT NULL,
                    `dailyCarbsGrams` INTEGER NOT NULL,
                    `dailyFatGrams` INTEGER NOT NULL,
                    `allergies` TEXT NOT NULL,
                    `weightKg` REAL NOT NULL,
                    `heightCm` REAL NOT NULL,
                    `age` INTEGER NOT NULL,
                    `gender` TEXT NOT NULL,
                    `activityLevel` TEXT NOT NULL,
                    `goalType` TEXT NOT NULL,
                    `notificationsEnabled` INTEGER NOT NULL,
                    `darkModeEnabled` INTEGER NOT NULL,
                    `languageCode` TEXT NOT NULL,
                    PRIMARY KEY(`userId`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `nutrition_goals_new` (
                    `userId`, `id`, `userName`, `dailyCalories`, `dailyProteinsGrams`,
                    `dailyCarbsGrams`, `dailyFatGrams`, `allergies`, `weightKg`, `heightCm`,
                    `age`, `gender`, `activityLevel`, `goalType`, `notificationsEnabled`,
                    `darkModeEnabled`, `languageCode`
                )
                SELECT
                    'guest', `id`, `userName`, `dailyCalories`, `dailyProteinsGrams`,
                    `dailyCarbsGrams`, `dailyFatGrams`, `allergies`, `weightKg`, `heightCm`,
                    `age`, `gender`, `activityLevel`, `goalType`, `notificationsEnabled`,
                    `darkModeEnabled`, `languageCode`
                FROM `nutrition_goals`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `nutrition_goals`")
            db.execSQL("ALTER TABLE `nutrition_goals_new` RENAME TO `nutrition_goals`")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `products_new` (
                    `userId` TEXT NOT NULL,
                    `barcode` TEXT NOT NULL,
                    `name` TEXT NOT NULL,
                    `brands` TEXT NOT NULL,
                    `imageUrl` TEXT,
                    `thumbnailSmallUrl` TEXT,
                    `quantity` TEXT NOT NULL,
                    `servingSize` TEXT NOT NULL,
                    `nutriScoreGrade` TEXT NOT NULL,
                    `novaGroup` INTEGER,
                    `ingredientsText` TEXT NOT NULL,
                    `allergens` TEXT NOT NULL,
                    `categories` TEXT NOT NULL,
                    `calories` REAL NOT NULL,
                    `proteins` REAL NOT NULL,
                    `carbs` REAL NOT NULL,
                    `sugars` REAL NOT NULL,
                    `fat` REAL NOT NULL,
                    `saturatedFat` REAL NOT NULL,
                    `fiber` REAL NOT NULL,
                    `salt` REAL NOT NULL,
                    `scannedAt` INTEGER NOT NULL,
                    `isScanned` INTEGER NOT NULL,
                    PRIMARY KEY(`userId`, `barcode`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `products_new` (
                    `userId`, `barcode`, `name`, `brands`, `imageUrl`, `thumbnailSmallUrl`,
                    `quantity`, `servingSize`, `nutriScoreGrade`, `novaGroup`, `ingredientsText`,
                    `allergens`, `categories`, `calories`, `proteins`, `carbs`, `sugars`,
                    `fat`, `saturatedFat`, `fiber`, `salt`, `scannedAt`, `isScanned`
                )
                SELECT
                    'guest', `barcode`, `name`, `brands`, `imageUrl`, `thumbnailSmallUrl`,
                    `quantity`, `servingSize`, `nutriScoreGrade`, `novaGroup`, `ingredientsText`,
                    `allergens`, `categories`, `calories`, `proteins`, `carbs`, `sugars`,
                    `fat`, `saturatedFat`, `fiber`, `salt`, `scannedAt`, `isScanned`
                FROM `products`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `products`")
            db.execSQL("ALTER TABLE `products_new` RENAME TO `products`")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        // Ajoute l'URI locale de la photo de profil sur la table users (v4 -> v5)
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `users` ADD COLUMN `avatarUri` TEXT")
        }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
        // Ajoute les préférences de rappels marche et hydratation sur nutrition_goals (v5 -> v6)
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE `nutrition_goals` ADD COLUMN `walkRemindersEnabled` INTEGER NOT NULL DEFAULT 1"
            )
            db.execSQL(
                "ALTER TABLE `nutrition_goals` ADD COLUMN `waterRemindersEnabled` INTEGER NOT NULL DEFAULT 1"
            )
        }
    }

    internal const val MIGRATION_6_7_SQL =
        "ALTER TABLE `nutrition_goals` ADD COLUMN `healthConditions` TEXT NOT NULL DEFAULT '[]'"

    internal val MIGRATION_6_7 = object : Migration(6, 7) {
        // Ajoute la liste JSON des conditions de santé nutritionnelles sans perte de données (v6 -> v7)
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(MIGRATION_6_7_SQL)
        }
    }

    /** Construit l'instance unique de la base Room avec toutes ses migrations. */
    @Provides
    @Singleton
    fun provideDatabase(app: Application): NutriScanLocalDB {
        return Room.databaseBuilder(
            app,
            NutriScanLocalDB::class.java,
            Constants.DATABASE_NAME
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .fallbackToDestructiveMigration()
            .build()
    }

    /** Fournit le DAO des produits alimentaires. */
    @Provides
    @Singleton
    fun provideProductDao(db: NutriScanLocalDB): ProductDao {
        return db.productDao
    }

    /** Fournit le DAO du journal des repas. */
    @Provides
    @Singleton
    fun provideMealEntryDao(db: NutriScanLocalDB): MealEntryDao {
        return db.mealEntryDao
    }

    /** Fournit le DAO des objectifs et préférences. */
    @Provides
    @Singleton
    fun provideNutritionGoalDao(db: NutriScanLocalDB): NutritionGoalDao {
        return db.nutritionGoalDao
    }

    /** Fournit le DAO des comptes utilisateurs. */
    @Provides
    @Singleton
    fun provideUserDao(db: NutriScanLocalDB): UserDao {
        return db.userDao
    }

    /** Fournit le DAO de session active. */
    @Provides
    @Singleton
    fun provideSessionDao(db: NutriScanLocalDB): SessionDao {
        return db.sessionDao
    }

    /** Fournit le DAO de suivi quotidien d'hydratation. */
    @Provides
    @Singleton
    fun provideHydrationDao(db: NutriScanLocalDB): HydrationDao {
        return db.hydrationDao
    }

    /** Fournit le cache mémoire LRU niveau 1 pour les produits. */
    @Provides
    @Singleton
    fun provideProductMemoryCache(): ProductMemoryCache {
        return ProductMemoryCache()
    }
}
