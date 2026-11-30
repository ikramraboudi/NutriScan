package com.example.nutriscan.domain.use_cases

import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.data_sources.local.converters.Converters
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalData
import com.example.nutriscan.data.data_sources.local.dto.toNutritionGoalEntity
import com.example.nutriscan.data.repositories.GoalRepository
import com.example.nutriscan.data.repositories.MealRepository
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import com.example.nutriscan.data.repositories.models.toNutritionGoal
import com.example.nutriscan.data.repositories.models.toNutritionGoalData
import com.example.nutriscan.di.DatabaseModule
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.NutritionGoal
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitaires couvrant la migration Room v6->v7, le mapping bidirectionnel
 * des conditions de santé et la génération des conseils adaptés sur l'accueil.
 */
class HealthConditionsPersistenceAndTipsTest {

    /** Vérifie que la migration 6->7 ajoute la colonne healthConditions sans altérer les données existantes. */
    @Test
    fun `room migration 6 to 7 adds healthConditions column with empty json default cleanly`() {
        val db = mockk<SupportSQLiteDatabase>()
        every { db.execSQL(any<String>()) } just Runs

        assertEquals(6, DatabaseModule.MIGRATION_6_7.startVersion)
        assertEquals(7, DatabaseModule.MIGRATION_6_7.endVersion)

        DatabaseModule.MIGRATION_6_7.migrate(db)

        verify(exactly = 1) { db.execSQL(DatabaseModule.MIGRATION_6_7_SQL) }
        assertTrue(Converters().toStringList("[]").isEmpty())
    }

    /** Vérifie la persistance bidirectionnelle Entity <-> Data <-> Domain et la sérialisation Converters. */
    @Test
    fun `health conditions survive full Entity-Data-Domain conversion and JSON serialization`() {
        val converters = Converters()
        val domainGoal = NutritionGoal(
            userId = "user-42",
            userName = "Amira",
            healthConditions = listOf(HealthCondition.DIABETES, HealthCondition.HYPERTENSION)
        )

        val goalData: NutritionGoalData = domainGoal.toNutritionGoalData()
        assertEquals(listOf("DIABETES", "HYPERTENSION"), goalData.healthConditions)

        val entity: NutritionGoalEntity = goalData.toNutritionGoalEntity()
        val json = converters.fromStringList(entity.healthConditions)
        val restoredList = converters.toStringList(json)
        val restoredDomain = entity.copy(healthConditions = restoredList)
            .toNutritionGoalData()
            .toNutritionGoal()

        assertEquals(
            listOf(HealthCondition.DIABETES, HealthCondition.HYPERTENSION),
            restoredDomain.healthConditions
        )
        assertEquals("user-42", restoredDomain.userId)
    }

    /** Vérifie que GetRecommendationsUseCase génère des conseils dédiés lorsque des conditions sont actives. */
    @Test
    fun `recommendations include targeted health condition advice when active`() = runTest {
        val mealRepository = mockk<MealRepository>()
        val goalRepository = mockk<GoalRepository>()
        every { mealRepository.observeEntriesByDate("2026-11-30") } returns flowOf(emptyList())
        every { goalRepository.observeGoal() } returns flowOf(
            NutritionGoalData(
                healthConditions = listOf("DIABETES", "CHOLESTEROL")
            )
        )

        val useCase = GetRecommendationsUseCase(mealRepository, goalRepository)
        val result = useCase("2026-11-30").first { it is Resource.Success }
        val ids = result.data.orEmpty().map { it.id }

        assertTrue(ids.contains(GetRecommendationsUseCase.REC_HEALTH_DIABETES_ID))
        assertTrue(ids.contains(GetRecommendationsUseCase.REC_HEALTH_CHOLESTEROL_ID))
        assertTrue(!ids.contains(GetRecommendationsUseCase.REC_HEALTH_HYPERTENSION_ID))
    }
}
