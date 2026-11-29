package com.example.nutriscan.ui.theme

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.use_cases.GetNutritionGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel racine observant en temps réel la préférence de thème sombre sauvegardée dans Room
 * via GetNutritionGoalUseCase dans le strict respect de la Clean Architecture.
 */
@HiltViewModel
class AppThemeViewModel @Inject constructor(
    getNutritionGoalUseCase: GetNutritionGoalUseCase
) : ViewModel() {

    private val _isDarkMode = mutableStateOf(false)
    val isDarkMode: State<Boolean> = _isDarkMode

    init {
        getNutritionGoalUseCase().onEach { result ->
            if (result is Resource.Success) {
                _isDarkMode.value = result.data?.darkModeEnabled ?: false
            }
        }.launchIn(viewModelScope)
    }
}
