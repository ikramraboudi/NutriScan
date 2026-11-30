package com.example.nutriscan.ui.diary.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.use_cases.AddMealEntryUseCase
import com.example.nutriscan.domain.use_cases.DeleteMealEntryUseCase
import com.example.nutriscan.domain.use_cases.GetDailySummaryUseCase
import com.example.nutriscan.domain.use_cases.GetMealEntryByIdUseCase
import com.example.nutriscan.domain.use_cases.GetNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.GetRecommendationsUseCase
import com.example.nutriscan.domain.use_cases.GetWeeklyStatsUseCase
import com.example.nutriscan.domain.use_cases.ObserveWaterIntakeUseCase
import com.example.nutriscan.domain.use_cases.UpdateWaterIntakeUseCase
import com.example.nutriscan.ui.components.DayStreakInfo
import com.example.nutriscan.ui.components.shortDayAbbreviation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel gérant le journal alimentaire quotidien et le tableau de bord d'accueil.
 * Fournit l'état réactif via State<DiaryState> selon le pattern Crypto.
 */
@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val getDailySummaryUseCase: GetDailySummaryUseCase,
    private val addMealEntryUseCase: AddMealEntryUseCase,
    private val deleteMealEntryUseCase: DeleteMealEntryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase,
    private val getNutritionGoalUseCase: GetNutritionGoalUseCase,
    private val getMealEntryByIdUseCase: GetMealEntryByIdUseCase,
    private val observeWaterIntakeUseCase: ObserveWaterIntakeUseCase,
    private val updateWaterIntakeUseCase: UpdateWaterIntakeUseCase
) : ViewModel() {

    private val _state = mutableStateOf(DiaryState())
    val state: State<DiaryState> = _state

    private var summaryJob: Job? = null
    private var recommendationsJob: Job? = null

    init {
        observeUserGoal()
        observeTodayWater()
        observeDailyData(_state.value.selectedDate)
        observeWeeklyStats()
    }

    /** Observe le nom d'affichage configuré dans le profil. */
    private fun observeUserGoal() {
        getNutritionGoalUseCase().onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    userName = result.data?.userName ?: "Utilisateur NutriScan"
                )
            }
        }.launchIn(viewModelScope)
    }

    /** Observe en temps réel l'hydratation d'aujourd'hui en ml. */
    private fun observeTodayWater() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        observeWaterIntakeUseCase(todayStr).onEach { ml ->
            _state.value = _state.value.copy(waterMl = ml)
        }.launchIn(viewModelScope)
    }

    /** Ajoute ou retire une quantité d'eau (ml) pour aujourd'hui. */
    fun addWaterMl(deltaMl: Int) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            updateWaterIntakeUseCase(todayStr, deltaMl)
        }
    }

    /** Charge un repas existant dans l'état pour le formulaire de modification. */
    fun loadMealForEdit(mealId: Long?) {
        if (mealId == null || mealId <= 0L) {
            _state.value = _state.value.copy(editingMeal = null)
            return
        }
        viewModelScope.launch {
            val existing = getMealEntryByIdUseCase(mealId)
            _state.value = _state.value.copy(editingMeal = existing)
        }
    }

    /**
     * Sélectionne une date spécifique pour afficher le journal de ce jour.
     */
    fun selectDate(newDate: String) {
        if (_state.value.selectedDate != newDate) {
            _state.value = _state.value.copy(selectedDate = newDate)
            observeDailyData(newDate)
        }
    }

    /**
     * Décale la date sélectionnée de +/- N jours (ex: hier / demain).
     */
    fun changeDateBy(offset: Int) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        try {
            sdf.parse(_state.value.selectedDate)?.let { cal.time = it }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        cal.add(Calendar.DAY_OF_YEAR, offset)
        val newDateStr = sdf.format(cal.time)
        selectDate(newDateStr)
    }

    /**
     * Revient instantanément à la date d'aujourd'hui.
     */
    fun goToToday() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        selectDate(todayStr)
    }

    /**
     * Ajoute un repas manuel personnalisé au journal.
     */
    fun addCustomMeal(
        foodName: String,
        mealType: MealType,
        grams: Double,
        calories: Double,
        proteins: Double,
        carbs: Double,
        fat: Double,
        date: String,
        onComplete: () -> Unit
    ) {
        val entry = MealEntry(
            foodName = foodName,
            mealType = mealType,
            grams = grams,
            calories = calories,
            proteins = proteins,
            carbs = carbs,
            fat = fat,
            date = date
        )
        addMealEntryUseCase(entry).onEach { result ->
            if (result is Resource.Success) {
                onComplete()
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Met à jour une entrée de repas existante dans le journal.
     */
    fun updateCustomMeal(
        mealId: Long,
        foodName: String,
        mealType: MealType,
        grams: Double,
        calories: Double,
        proteins: Double,
        carbs: Double,
        fat: Double,
        date: String,
        onComplete: () -> Unit
    ) {
        val existing = _state.value.editingMeal
        val entry = MealEntry(
            id = mealId,
            foodName = foodName,
            mealType = mealType,
            grams = grams,
            calories = calories,
            proteins = proteins,
            carbs = carbs,
            fat = fat,
            date = date,
            timestamp = existing?.timestamp ?: System.currentTimeMillis(),
            imageUrl = existing?.imageUrl
        )
        addMealEntryUseCase(entry).onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(editingMeal = null)
                onComplete()
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Supprime une entrée de repas du journal.
     */
    fun deleteMeal(mealId: Long) {
        deleteMealEntryUseCase(mealId).onEach { result ->
            if (result is Resource.Error) {
                _state.value = _state.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    /** Observe le résumé nutritionnel et les conseils d'une date (annule les collectes précédentes). */
    private fun observeDailyData(date: String) {
        summaryJob?.cancel()
        // 1. Observation du résumé nutritionnel (repas + objectifs)
        summaryJob = getDailySummaryUseCase(date).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isLoading = result.data == null,
                        dailySummary = result.data ?: _state.value.dailySummary
                    )
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        dailySummary = result.data,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)

        recommendationsJob?.cancel()
        // 2. Observation des recommandations intelligentes
        recommendationsJob = getRecommendationsUseCase(date).onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    recommendations = result.data ?: emptyList()
                )
            }
        }.launchIn(viewModelScope)
    }

    /** Observe la série de jours consécutifs (streak) et les 7 pastilles de la semaine. */
    private fun observeWeeklyStats() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        getWeeklyStatsUseCase().onEach { result ->
            if (result is Resource.Success) {
                val stats = result.data
                val streakInfoList = stats?.days?.map { day ->
                    DayStreakInfo(
                        dayLetter = shortDayAbbreviation(day.dayLabel),
                        isCompleted = day.isGoalMet,
                        hasMeals = day.calories > 0,
                        isToday = day.date == todayStr
                    )
                } ?: emptyList()

                _state.value = _state.value.copy(
                    streakDays = stats?.streakDays ?: 0,
                    weeklyDays = streakInfoList
                )
            }
        }.launchIn(viewModelScope)
    }
}
