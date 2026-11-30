package com.example.nutriscan.ui.profile.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Constants
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.use_cases.GetNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.ObserveLanguageUseCase
import com.example.nutriscan.domain.use_cases.ObserveProfilePhotoUseCase
import com.example.nutriscan.domain.use_cases.SaveNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.SetLanguageUseCase
import com.example.nutriscan.domain.use_cases.SuggestNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.UpdateProfilePhotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel gérant le profil, le calcul scientifique des besoins caloriques (Mifflin-St Jeor),
 * les objectifs de macronutriments, la langue, la photo de profil et la gestion des allergies alimentaires.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getNutritionGoalUseCase: GetNutritionGoalUseCase,
    private val saveNutritionGoalUseCase: SaveNutritionGoalUseCase,
    private val suggestNutritionGoalUseCase: SuggestNutritionGoalUseCase,
    private val observeLanguageUseCase: ObserveLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase,
    private val observeProfilePhotoUseCase: ObserveProfilePhotoUseCase,
    private val updateProfilePhotoUseCase: UpdateProfilePhotoUseCase
) : ViewModel() {

    private val _state = mutableStateOf(ProfileState())
    val state: State<ProfileState> = _state

    init {
        loadGoal()
        observeLanguage()
        observeProfilePhoto()
    }

    private fun observeProfilePhoto() {
        observeProfilePhotoUseCase().onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    avatarUri = result.data,
                    avatarVersion = System.currentTimeMillis()
                )
            }
        }.launchIn(viewModelScope)
    }

    fun updateProfilePhoto(sourceUriString: String?) {
        updateProfilePhotoUseCase(sourceUriString).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isUpdatingPhoto = true)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isUpdatingPhoto = false,
                        avatarUri = result.data,
                        avatarVersion = System.currentTimeMillis(),
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isUpdatingPhoto = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun removeProfilePhoto() {
        updateProfilePhoto(null)
    }

    private fun observeLanguage() {
        observeLanguageUseCase().onEach { result ->
            if (result is Resource.Success) {
                val code = result.data ?: "fr"
                _state.value = _state.value.copy(languageCode = code)
            }
        }.launchIn(viewModelScope)
    }

    fun selectLanguage(languageCode: String) {
        _state.value = _state.value.copy(languageCode = languageCode)
        setLanguageUseCase(languageCode).onEach { result ->
            if (result is Resource.Error) {
                _state.value = _state.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    fun loadGoal() {
        getNutritionGoalUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
                is Resource.Success -> {
                    val goal = result.data ?: NutritionGoal()
                    _state.value = _state.value.copy(
                        isLoading = false,
                        goal = goal,
                        userName = goal.userName,
                        weightKg = goal.weightKg.toInt().toString(),
                        heightCm = goal.heightCm.toInt().toString(),
                        age = goal.age.toString(),
                        gender = goal.gender,
                        activityLevel = goal.activityLevel,
                        goalType = goal.goalType,
                        dailyCalories = goal.dailyCalories.toString(),
                        dailyProteins = goal.dailyProteinsGrams.toString(),
                        dailyCarbs = goal.dailyCarbsGrams.toString(),
                        dailyFat = goal.dailyFatGrams.toString(),
                        allergies = goal.allergies,
                        notificationsEnabled = goal.notificationsEnabled,
                        darkModeEnabled = goal.darkModeEnabled,
                        languageCode = goal.languageCode,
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

    fun updateUserName(name: String) {
        _state.value = _state.value.copy(userName = name)
    }

    fun updateWeight(weight: String) {
        _state.value = _state.value.copy(weightKg = weight)
    }

    fun updateHeight(height: String) {
        _state.value = _state.value.copy(heightCm = height)
    }

    fun updateAge(age: String) {
        _state.value = _state.value.copy(age = age)
    }

    fun updateGender(gender: String) {
        _state.value = _state.value.copy(gender = gender)
    }

    fun updateActivityLevel(level: String) {
        _state.value = _state.value.copy(activityLevel = level)
    }

    fun updateGoalType(type: String) {
        _state.value = _state.value.copy(goalType = type)
    }

    fun updateCalories(calories: String) {
        _state.value = _state.value.copy(dailyCalories = calories)
    }

    fun updateProteins(proteins: String) {
        _state.value = _state.value.copy(dailyProteins = proteins)
    }

    fun updateCarbs(carbs: String) {
        _state.value = _state.value.copy(dailyCarbs = carbs)
    }

    fun updateFat(fat: String) {
        _state.value = _state.value.copy(dailyFat = fat)
    }

    fun toggleAllergy(allergy: String) {
        val current = _state.value.allergies.toMutableList()
        if (current.contains(allergy)) {
            current.remove(allergy)
        } else {
            current.add(allergy)
        }
        _state.value = _state.value.copy(allergies = current)
    }

    fun toggleNotifications(enabled: Boolean) {
        val baseGoal = _state.value.goal ?: buildGoalFromState()
        val updatedGoal = baseGoal.copy(notificationsEnabled = enabled)
        _state.value = _state.value.copy(
            notificationsEnabled = enabled,
            goal = updatedGoal
        )
        persistPreferences(updatedGoal)
    }

    fun toggleDarkMode(enabled: Boolean) {
        val baseGoal = _state.value.goal ?: buildGoalFromState()
        val updatedGoal = baseGoal.copy(darkModeEnabled = enabled)
        _state.value = _state.value.copy(
            darkModeEnabled = enabled,
            goal = updatedGoal
        )
        persistPreferences(updatedGoal)
    }

    private fun persistPreferences(goalToSave: NutritionGoal) {
        saveNutritionGoalUseCase(goalToSave).onEach { result ->
            if (result is Resource.Error) {
                _state.value = _state.value.copy(error = result.message)
            }
        }.launchIn(viewModelScope)
    }

    private fun buildGoalFromState(): NutritionGoal {
        return NutritionGoal(
            id = 1,
            userName = _state.value.userName.trim().ifBlank { "Utilisateur NutriScan" },
            dailyCalories = _state.value.dailyCalories.toIntOrNull() ?: 2000,
            dailyProteinsGrams = _state.value.dailyProteins.toIntOrNull() ?: 130,
            dailyCarbsGrams = _state.value.dailyCarbs.toIntOrNull() ?: 220,
            dailyFatGrams = _state.value.dailyFat.toIntOrNull() ?: 65,
            allergies = _state.value.allergies,
            weightKg = _state.value.weightKg.replace(',', '.').toDoubleOrNull() ?: 70.0,
            heightCm = _state.value.heightCm.replace(',', '.').toDoubleOrNull() ?: 175.0,
            age = _state.value.age.toIntOrNull() ?: 25,
            gender = _state.value.gender,
            activityLevel = _state.value.activityLevel,
            goalType = _state.value.goalType,
            notificationsEnabled = _state.value.notificationsEnabled,
            darkModeEnabled = _state.value.darkModeEnabled,
            languageCode = _state.value.languageCode,
            userId = _state.value.goal?.userId ?: Constants.GUEST_USER_ID
        )
    }

    /**
     * Calcule automatiquement la dépense énergétique journalière (TDEE) et la répartition
     * des macros selon la formule de Mifflin-St Jeor.
     */
    fun calculateWithMifflinStJeor() {
        val weight = _state.value.weightKg.replace(',', '.').toDoubleOrNull() ?: 70.0
        val height = _state.value.heightCm.replace(',', '.').toDoubleOrNull() ?: 175.0
        val age = _state.value.age.toIntOrNull() ?: 25

        val suggestion = suggestNutritionGoalUseCase(
            weightKg = weight,
            heightCm = height,
            age = age,
            gender = _state.value.gender,
            activityLevel = _state.value.activityLevel,
            goalType = _state.value.goalType,
            allergies = _state.value.allergies
        )

        _state.value = _state.value.copy(
            dailyCalories = suggestion.dailyCalories.toString(),
            dailyProteins = suggestion.dailyProteinsGrams.toString(),
            dailyCarbs = suggestion.dailyCarbsGrams.toString(),
            dailyFat = suggestion.dailyFatGrams.toString()
        )
    }

    /**
     * Sauvegarde les objectifs et préférences dans la base locale Room.
     */
    fun saveGoal(onComplete: () -> Unit) {
        val weight = _state.value.weightKg.replace(',', '.').toDoubleOrNull() ?: 70.0
        val height = _state.value.heightCm.replace(',', '.').toDoubleOrNull() ?: 175.0
        val age = _state.value.age.toIntOrNull() ?: 25
        val calories = _state.value.dailyCalories.toIntOrNull() ?: 2000
        val proteins = _state.value.dailyProteins.toIntOrNull() ?: 130
        val carbs = _state.value.dailyCarbs.toIntOrNull() ?: 220
        val fat = _state.value.dailyFat.toIntOrNull() ?: 65

        val goalToSave = NutritionGoal(
            id = 1,
            userName = _state.value.userName.trim().ifBlank { "Utilisateur NutriScan" },
            dailyCalories = calories,
            dailyProteinsGrams = proteins,
            dailyCarbsGrams = carbs,
            dailyFatGrams = fat,
            allergies = _state.value.allergies,
            weightKg = weight,
            heightCm = height,
            age = age,
            gender = _state.value.gender,
            activityLevel = _state.value.activityLevel,
            goalType = _state.value.goalType,
            notificationsEnabled = _state.value.notificationsEnabled,
            darkModeEnabled = _state.value.darkModeEnabled,
            languageCode = _state.value.languageCode,
            userId = _state.value.goal?.userId ?: Constants.GUEST_USER_ID
        )

        saveNutritionGoalUseCase(goalToSave).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        goal = goalToSave,
                        isSaved = true,
                        error = null
                    )
                    onComplete()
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
}
