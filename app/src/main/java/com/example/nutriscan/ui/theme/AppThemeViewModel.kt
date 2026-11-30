package com.example.nutriscan.ui.theme

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.use_cases.GetNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.ObserveLanguageUseCase
import com.example.nutriscan.domain.use_cases.SyncRemindersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel racine observant en temps réel la préférence de thème sombre et la langue
 * sauvegardées dans Room via les Use Cases, dans le strict respect de la Clean Architecture.
 */
@HiltViewModel
class AppThemeViewModel @Inject constructor(
    getNutritionGoalUseCase: GetNutritionGoalUseCase,
    observeLanguageUseCase: ObserveLanguageUseCase,
    private val syncRemindersUseCase: SyncRemindersUseCase
) : ViewModel() {

    private val _isDarkMode = mutableStateOf(false)
    val isDarkMode: State<Boolean> = _isDarkMode

    private val _languageCode = mutableStateOf<String?>(null)
    val languageCode: State<String?> = _languageCode

    init {
        getNutritionGoalUseCase().onEach { result ->
            if (result is Resource.Success) {
                val goal = result.data
                _isDarkMode.value = goal?.darkModeEnabled ?: false
                if (goal != null) {
                    viewModelScope.launch {
                        syncRemindersUseCase(goal)
                    }
                }
            }
        }.launchIn(viewModelScope)

        observeLanguageUseCase().onEach { result ->
            if (result is Resource.Success) {
                _languageCode.value = result.data ?: "fr"
            }
        }.launchIn(viewModelScope)
    }
}
