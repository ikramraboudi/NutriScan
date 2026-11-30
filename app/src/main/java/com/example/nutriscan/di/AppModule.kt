package com.example.nutriscan.di

import android.app.Application
import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.remote.FoodRecognitionApi
import com.example.nutriscan.data.data_sources.remote.OpenFoodFactsApi
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.AuthRepositoryImpl
import com.example.nutriscan.data.repositories.FoodAnalysisRepository
import com.example.nutriscan.data.repositories.FoodAnalysisRepositoryImpl
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.GoalRepositoryImpl
import com.example.nutriscan.data.repositories.HydrationRepository
import com.example.nutriscan.data.repositories.HydrationRepositoryImpl
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.MealRepositoryImpl
import com.example.nutriscan.data.repositories.ProductRepository
import com.example.nutriscan.data.repositories.ProductRepositoryImpl
import com.example.nutriscan.data.repositories.ProfileRepository
import com.example.nutriscan.data.repositories.ProfileRepositoryImpl
import com.example.nutriscan.data.repositories.ReportExportRepository
import com.example.nutriscan.data.repositories.ReportExportRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Module principal Hilt fournissant le client réseau, les APIs Retrofit et les Repositories.
 * Identique à la structure de référence de Crypto (étendu avec base locale et IA).
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", Constants.OPEN_FOOD_FACTS_USER_AGENT)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenFoodFactsApi(okHttpClient: OkHttpClient): OpenFoodFactsApi {
        return Retrofit.Builder()
            .baseUrl(Constants.OPEN_FOOD_FACTS_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFoodRecognitionApi(okHttpClient: OkHttpClient): FoodRecognitionApi {
        return Retrofit.Builder()
            .baseUrl(Constants.GEMINI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FoodRecognitionApi::class.java)
    }

    @Provides
    @Singleton
    fun provideProductRepository(
        api: OpenFoodFactsApi,
        productDao: ProductDao,
        memoryCache: ProductMemoryCache,
        sessionDao: SessionDao
    ): ProductRepository {
        return ProductRepositoryImpl(api, productDao, memoryCache, sessionDao)
    }

    @Provides
    @Singleton
    fun provideMealRepository(
        mealEntryDao: MealEntryDao,
        sessionDao: SessionDao
    ): MealRepository {
        return MealRepositoryImpl(mealEntryDao, sessionDao)
    }

    @Provides
    @Singleton
    fun provideGoalRepository(
        nutritionGoalDao: NutritionGoalDao,
        sessionDao: SessionDao
    ): GoalRepository {
        return GoalRepositoryImpl(nutritionGoalDao, sessionDao)
    }

    @Provides
    @Singleton
    fun provideFoodAnalysisRepository(
        api: FoodRecognitionApi
    ): FoodAnalysisRepository {
        return FoodAnalysisRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideHydrationRepository(
        hydrationDao: HydrationDao,
        sessionDao: SessionDao
    ): HydrationRepository {
        return HydrationRepositoryImpl(hydrationDao, sessionDao)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        nutritionGoalDao: NutritionGoalDao,
        userDao: UserDao,
        sessionDao: SessionDao,
        app: Application
    ): ProfileRepository {
        return ProfileRepositoryImpl(nutritionGoalDao, userDao, sessionDao, app)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        userDao: UserDao,
        sessionDao: SessionDao,
        nutritionGoalDao: NutritionGoalDao
    ): AuthRepository {
        return AuthRepositoryImpl(userDao, sessionDao, nutritionGoalDao)
    }

    @Provides
    @Singleton
    fun provideReportExportRepository(
        app: Application
    ): ReportExportRepository {
        return ReportExportRepositoryImpl(app)
    }
}
