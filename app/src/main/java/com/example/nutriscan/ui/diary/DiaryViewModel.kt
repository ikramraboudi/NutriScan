package com.example.nutriscan.ui.diary

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.use_cases.DeleteMealEntryUseCase
import com.example.nutriscan.domain.use_cases.GetDailySummaryUseCase
import com.example.nutriscan.domain.use_cases.GetRecommendationsUseCase
import com.example.nutriscan.domain.use_cases.GetWeeklyStatsUseCase
import com.example.nutriscan.ui.components.DayStreakInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.text.SimpleDateFormat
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
    private val deleteMealEntryUseCase: DeleteMealEntryUseCase,
    private val getRecommendationsUseCase: GetRecommendationsUseCase,
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase
) : ViewModel() {

    private val _state = mutableStateOf(DiaryState())
    val state: State<DiaryState> = _state

    init {
        observeDailyData(_state.value.selectedDate)
        observeWeeklyStats()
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
     * Supprime une entrée de repas du journal.
     */
    fun deleteMeal(mealId: Long) {
        deleteMealEntryUseCase(mealId).onEach { result ->
            if (result is Resource.Error) {
                _state.value = _state.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    private fun observeDailyData(date: String) {
        // 1. Observation du résumé nutritionnel (repas + objectifs)
        getDailySummaryUseCase(date).onEach { result ->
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

        // 2. Observation des recommandations intelligentes
        getRecommendationsUseCase(date).onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    recommendations = result.data ?: emptyList()
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun observeWeeklyStats() {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        getWeeklyStatsUseCase().onEach { result ->
            if (result is Resource.Success) {
                val stats = result.data
                val streakInfoList = stats?.days?.map { day ->
                    DayStreakInfo(
                        dayLetter = day.dayLabel.take(1).uppercase(),
                        isCompleted = day.isGoalMet,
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
