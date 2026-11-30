package com.example.nutriscan.ui.progress.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.models.ReportPeriod
import com.example.nutriscan.domain.use_cases.DeleteMealEntryUseCase
import com.example.nutriscan.domain.use_cases.GenerateNutritionPdfReportUseCase
import com.example.nutriscan.domain.use_cases.GetHistoryUseCase
import com.example.nutriscan.domain.use_cases.GetWeeklyStatsUseCase
import com.example.nutriscan.domain.use_cases.SavePdfReportToDownloadsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel responsable des métriques de progression, des graphiques hebdomadaires,
 * de l'export PDF et de l'historique complet des repas.
 * Conforme au pattern MVVM réactif de l'application de référence Crypto.
 */
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val deleteMealEntryUseCase: DeleteMealEntryUseCase,
    private val generateNutritionPdfReportUseCase: GenerateNutritionPdfReportUseCase,
    private val savePdfReportToDownloadsUseCase: SavePdfReportToDownloadsUseCase
) : ViewModel() {

    private val _state = mutableStateOf(ProgressState())
    val state: State<ProgressState> = _state

    init {
        loadWeeklyStats()
        loadHistory()
    }

    /** Observe les statistiques des 7 derniers jours (moyenne, streak, BMR/TDEE). */
    fun loadWeeklyStats() {
        getWeeklyStatsUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isLoading = result.data == null,
                        weeklyStats = result.data ?: _state.value.weeklyStats
                    )
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        weeklyStats = result.data,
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
    }

    /** Observe l'historique complet des repas classé chronologiquement. */
    fun loadHistory() {
        getHistoryUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    // Maintient l'état précédent pendant le chargement
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        historyEntries = result.data ?: emptyList(),
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Supprime un repas depuis l'historique et propage les erreurs éventuelles. */
    fun deleteMeal(mealId: Long) {
        deleteMealEntryUseCase(mealId).onEach { result ->
            if (result is Resource.Error) {
                _state.value = _state.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    /** Déclenche la génération du rapport PDF (Jour ou Semaine) via le Use Case. */
    fun exportPdfReport(period: ReportPeriod) {
        generateNutritionPdfReportUseCase(period).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isExportingPdf = true,
                        exportedPdfUri = null,
                        downloadedPdfFileName = null,
                        error = null
                    )
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isExportingPdf = false,
                        exportedPdfUri = result.data,
                        downloadedPdfFileName = null,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isExportingPdf = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Enregistre le bilan PDF affiché dans le dossier Téléchargements/NutriScan. */
    fun downloadExportedPdf(sourceUri: String) {
        savePdfReportToDownloadsUseCase(sourceUri).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isDownloadingPdf = true,
                        downloadedPdfFileName = null,
                        error = null
                    )
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isDownloadingPdf = false,
                        downloadedPdfFileName = result.data,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isDownloadingPdf = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Réinitialise l'état de l'aperçu PDF à la fermeture de la feuille de bilan. */
    fun clearExportedPdf() {
        _state.value = _state.value.copy(
            exportedPdfUri = null,
            downloadedPdfFileName = null
        )
    }
}
