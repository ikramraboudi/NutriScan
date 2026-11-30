package com.example.nutriscan.ui.scan.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.domain.models.Product
import com.example.nutriscan.domain.use_cases.AddMealEntryUseCase
import com.example.nutriscan.domain.use_cases.AnalyzeMealPhotoUseCase
import com.example.nutriscan.domain.use_cases.DeleteScanHistoryItemUseCase
import com.example.nutriscan.domain.use_cases.EvaluateHealthConditionAlertsUseCase
import com.example.nutriscan.domain.use_cases.GetAlternativesUseCase
import com.example.nutriscan.domain.use_cases.GetNutritionGoalUseCase
import com.example.nutriscan.domain.use_cases.GetProductByBarcodeUseCase
import com.example.nutriscan.domain.use_cases.GetScanHistoryUseCase
import com.example.nutriscan.domain.use_cases.MatchAllergensUseCase
import com.example.nutriscan.domain.use_cases.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel gérant l'état et la logique métier de l'ensemble du module de Scan,
 * de recherche et d'analyse IA de repas.
 * Respecte à la lettre l'architecture MVVM réactive du projet de référence Crypto.
 */
@HiltViewModel
class ScanViewModel @Inject constructor(
    private val getProductByBarcodeUseCase: GetProductByBarcodeUseCase,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val getAlternativesUseCase: GetAlternativesUseCase,
    private val analyzeMealPhotoUseCase: AnalyzeMealPhotoUseCase,
    private val getNutritionGoalUseCase: GetNutritionGoalUseCase,
    private val addMealEntryUseCase: AddMealEntryUseCase,
    private val getScanHistoryUseCase: GetScanHistoryUseCase,
    private val deleteScanHistoryItemUseCase: DeleteScanHistoryItemUseCase,
    private val matchAllergensUseCase: MatchAllergensUseCase,
    private val evaluateHealthConditionAlertsUseCase: EvaluateHealthConditionAlertsUseCase
) : ViewModel() {

    private val _state = mutableStateOf(ScanState())
    val state: State<ScanState> = _state

    private var userAllergies: List<String> = emptyList()
    private var userHealthConditions: List<HealthCondition> = emptyList()
    private var searchJob: Job? = null
    private var loadProductJob: Job? = null

    init {
        observeUserPreferences()
        observeScanHistory()
    }

    /** Observe les allergies et conditions de santé du profil et met à jour les alertes produit. */
    private fun observeUserPreferences() {
        getNutritionGoalUseCase().onEach { result ->
            if (result is Resource.Success) {
                userAllergies = result.data?.allergies ?: emptyList()
                userHealthConditions = result.data?.healthConditions ?: emptyList()
                val current = _state.value
                _state.value = current.copy(
                    userAllergies = userAllergies,
                    allergenAlerts = matchAllergensUseCase(current.product, userAllergies),
                    userHealthConditions = userHealthConditions,
                    healthConditionAlerts = evaluateHealthConditionAlertsUseCase(
                        current.product,
                        userHealthConditions
                    ),
                    mealAllergenAlerts = matchAllergensUseCase(current.detectedFoods, userAllergies),
                    searchAllergenAlertsByBarcode = computeAllergensByBarcode(current.searchResults),
                    historyAllergenAlertsByBarcode = computeAllergensByBarcode(current.scanHistory)
                )
            }
        }.launchIn(viewModelScope)
    }

    /** Observe en temps réel l'historique des produits scannés dans Room. */
    private fun observeScanHistory() {
        getScanHistoryUseCase().onEach { result ->
            if (result is Resource.Success) {
                val history = result.data ?: emptyList()
                _state.value = _state.value.copy(
                    scanHistory = history,
                    historyAllergenAlertsByBarcode = computeAllergensByBarcode(history)
                )
            }
        }.launchIn(viewModelScope)
    }

    /** Associe chaque code-barres d'une liste de produits aux allergènes détectés pour le profil. */
    private fun computeAllergensByBarcode(products: List<Product>): Map<String, List<String>> {
        if (products.isEmpty() || userAllergies.isEmpty()) return emptyMap()
        return products.associate { product ->
            product.barcode to matchAllergensUseCase(product, userAllergies)
        }.filterValues { it.isNotEmpty() }
    }

    /** Supprime un produit de l'historique des scans et du cache RAM. */
    fun deleteScanHistoryItem(barcode: String) {
        viewModelScope.launch {
            deleteScanHistoryItemUseCase(barcode)
        }
    }

    /**
     * Détection d'un code-barres par l'analyseur CameraX.
     */
    fun onBarcodeScanned(barcode: String) {
        _state.value = _state.value.copy(scannedBarcode = barcode)
        loadProduct(barcode, isScanned = true)
    }

    /**
     * Récupération d'un produit par son code-barres avec stratégie offline-first.
     */
    fun loadProduct(barcode: String, isScanned: Boolean = false) {
        if (_state.value.product?.barcode != barcode) {
            _state.value = _state.value.copy(
                scannedBarcode = barcode,
                isLoading = true,
                product = null,
                isProductFromOfflineCache = false,
                alternatives = emptyList(),
                allergenAlerts = emptyList(),
                healthConditionAlerts = emptyList(),
                error = null
            )
        } else {
            _state.value = _state.value.copy(
                scannedBarcode = barcode,
                error = null
            )
        }
        loadProductJob?.cancel()
        loadProductJob = getProductByBarcodeUseCase(barcode, isScanned = isScanned).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isLoading = result.data == null,
                        product = result.data ?: _state.value.product,
                        error = null
                    )
                }
                is Resource.Success -> {
                    val product = result.data
                    val alerts = matchAllergensUseCase(product, userAllergies)
                    val conditionAlerts = evaluateHealthConditionAlertsUseCase(
                        product,
                        userHealthConditions
                    )
                    val isOfflineCache = result.message == GetProductByBarcodeUseCase.CACHE_OFFLINE_MESSAGE
                    _state.value = _state.value.copy(
                        isLoading = false,
                        product = product,
                        isProductFromOfflineCache = isOfflineCache,
                        allergenAlerts = alerts,
                        healthConditionAlerts = conditionAlerts,
                        error = null
                    )
                    product?.let { loadAlternatives(it) }
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isProductFromOfflineCache = false,
                        error = result.message ?: "Produit introuvable"
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Recherche d'alternatives plus saines pour le produit courant.
     */
    fun loadAlternatives(product: Product) {
        val category = product.categories.firstOrNull() ?: ""
        val currentNutriScore = product.nutriScore.name
        getAlternativesUseCase(
            category = category,
            currentNutriScore = currentNutriScore,
            currentBarcode = product.barcode
        ).onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    alternatives = result.data ?: emptyList()
                )
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Recherche textuelle manuelle de produits dans Open Food Facts.
     */
    fun searchProducts(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.value = _state.value.copy(
                searchResults = emptyList(),
                searchAllergenAlertsByBarcode = emptyMap(),
                isSearching = false,
                error = null
            )
            return
        }

        searchJob = searchProductsUseCase(query).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isSearching = true, error = null)
                }
                is Resource.Success -> {
                    val results = result.data ?: emptyList()
                    _state.value = _state.value.copy(
                        isSearching = false,
                        searchResults = results,
                        searchAllergenAlertsByBarcode = computeAllergensByBarcode(results),
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isSearching = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Analyse IA d'une photo de plat via l'API Gemini / FoodRecognition.
     */
    fun analyzeMealPhoto(imageBytes: ByteArray, imageUri: String? = null) {
        _state.value = _state.value.copy(
            isAnalyzingMeal = true,
            mealImageUri = imageUri,
            detectedFoods = emptyList(),
            mealAllergenAlerts = emptyList(),
            error = null
        )

        analyzeMealPhotoUseCase(imageBytes).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isAnalyzingMeal = true)
                }
                is Resource.Success -> {
                    val foods = result.data ?: emptyList()
                    _state.value = _state.value.copy(
                        isAnalyzingMeal = false,
                        detectedFoods = foods,
                        mealAllergenAlerts = matchAllergensUseCase(foods, userAllergies),
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isAnalyzingMeal = false,
                        error = result.message ?: "Impossible d'analyser la photo du plat"
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Ajuste la portion en grammes d'un aliment détecté et recalcule ses macronutriments proportionnellement.
     */
    fun updateDetectedFoodGrams(index: Int, newGrams: Double) {
        val currentFoods = _state.value.detectedFoods.toMutableList()
        if (index in currentFoods.indices) {
            val old = currentFoods[index]
            val safeGrams = newGrams.coerceAtLeast(1.0)
            val ratio = if (old.grams > 0) safeGrams / old.grams else 1.0
            val updated = old.copy(
                grams = safeGrams,
                calories = old.calories * ratio,
                proteins = old.proteins * ratio,
                carbs = old.carbs * ratio,
                fat = old.fat * ratio
            )
            currentFoods[index] = updated
            _state.value = _state.value.copy(detectedFoods = currentFoods)
        }
    }

    /**
     * Supprime un aliment de la liste détectée sur la photo IA.
     */
    fun removeDetectedFood(index: Int) {
        val currentFoods = _state.value.detectedFoods.toMutableList()
        if (index in currentFoods.indices) {
            currentFoods.removeAt(index)
            _state.value = _state.value.copy(
                detectedFoods = currentFoods,
                mealAllergenAlerts = matchAllergensUseCase(currentFoods, userAllergies)
            )
        }
    }

    /**
     * Renomme et ajuste le grammage d'un aliment détecté sur la photo IA.
     */
    fun updateDetectedFood(index: Int, newName: String, newGrams: Double) {
        val currentFoods = _state.value.detectedFoods.toMutableList()
        if (index in currentFoods.indices) {
            val old = currentFoods[index]
            val safeGrams = newGrams.coerceAtLeast(1.0)
            val ratio = if (old.grams > 0) safeGrams / old.grams else 1.0
            currentFoods[index] = old.copy(
                name = newName.trim().ifBlank { old.name },
                grams = safeGrams,
                calories = old.calories * ratio,
                proteins = old.proteins * ratio,
                carbs = old.carbs * ratio,
                fat = old.fat * ratio
            )
            _state.value = _state.value.copy(
                detectedFoods = currentFoods,
                mealAllergenAlerts = matchAllergensUseCase(currentFoods, userAllergies)
            )
        }
    }

    /**
     * Ajoute l'ensemble des aliments détectés au journal quotidien.
     */
    fun logDetectedMeal(mealType: MealType, date: String, onComplete: () -> Unit) {
        val foods = _state.value.detectedFoods
        if (foods.isEmpty()) return

        foods.forEach { food ->
            val entry = MealEntry(
                foodName = food.name,
                mealType = mealType,
                grams = food.grams,
                calories = food.calories,
                proteins = food.proteins,
                carbs = food.carbs,
                fat = food.fat,
                date = date,
                imageUrl = _state.value.mealImageUri
            )
            addMealEntryUseCase(entry).launchIn(viewModelScope)
        }
        onComplete()
    }

    /**
     * Ajoute un produit scanné ou recherché au journal quotidien avec portion personnalisée.
     */
    fun addProductToDiary(
        product: Product,
        grams: Double,
        mealType: MealType,
        date: String,
        onComplete: () -> Unit
    ) {
        val ratio = (grams / 100.0).coerceAtLeast(0.01)
        val entry = MealEntry(
            foodName = product.name,
            mealType = mealType,
            grams = grams,
            calories = product.nutriments.calories * ratio,
            proteins = product.nutriments.proteins * ratio,
            carbs = product.nutriments.carbs * ratio,
            fat = product.nutriments.fat * ratio,
            date = date,
            imageUrl = product.imageUrl ?: product.thumbnailSmallUrl
        )
        addMealEntryUseCase(entry).onEach { result ->
            if (result is Resource.Success) {
                onComplete()
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Bascule le mode actif du scanner (code-barres ou OCR tableau nutritionnel).
     */
    fun setScanMode(mode: ScanMode) {
        _state.value = _state.value.copy(scanMode = mode)
    }

    /**
     * Traitement du résultat de l'analyse OCR d'un tableau nutritionnel.
     */
    fun onNutritionOcrDetected(nutriments: Nutriments, rawText: String) {
        _state.value = _state.value.copy(
            ocrNutriments = nutriments,
            ocrRawText = rawText
        )
    }

    /**
     * Réinitialise le résultat de l'OCR pour reprendre le scan.
     */
    fun clearOcrResult() {
        _state.value = _state.value.copy(
            ocrNutriments = null,
            ocrRawText = null
        )
    }

    /**
     * Enregistre l'aliment scanné via OCR dans le journal quotidien.
     */
    fun addOcrProductToDiary(
        foodName: String,
        grams: Double,
        mealType: MealType,
        date: String,
        correctedNutriments: Nutriments? = null,
        onComplete: () -> Unit
    ) {
        val nutriments = correctedNutriments ?: _state.value.ocrNutriments ?: return
        val ratio = (grams / 100.0).coerceAtLeast(0.01)
        val entry = MealEntry(
            foodName = foodName.ifBlank { "Aliment scanné (OCR)" },
            mealType = mealType,
            grams = grams,
            calories = Math.round(nutriments.calories * ratio * 10.0) / 10.0,
            proteins = Math.round(nutriments.proteins * ratio * 10.0) / 10.0,
            carbs = Math.round(nutriments.carbs * ratio * 10.0) / 10.0,
            fat = Math.round(nutriments.fat * ratio * 10.0) / 10.0,
            date = date
        )
        addMealEntryUseCase(entry).onEach { result ->
            if (result is Resource.Success) {
                clearOcrResult()
                onComplete()
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Bascule l'état de la lampe torche.
     */
    fun toggleTorch() {
        _state.value = _state.value.copy(isTorchEnabled = !_state.value.isTorchEnabled)
    }

    /**
     * Réinitialise l'état de scan pour un nouveau produit.
     */
    fun resetScanState() {
        _state.value = _state.value.copy(
            scannedBarcode = null,
            product = null,
            isProductFromOfflineCache = false,
            alternatives = emptyList(),
            error = null
        )
    }
}
