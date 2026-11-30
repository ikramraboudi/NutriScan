package com.example.nutriscan.ui.scan.ui_elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nutriscan.R
import com.example.nutriscan.common.sanitizeDecimalInput
import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.components.AlertBanner
import com.example.nutriscan.ui.components.AlertType
import com.example.nutriscan.ui.components.AllergenSurveillanceCard
import com.example.nutriscan.ui.components.EmptyView
import com.example.nutriscan.ui.components.ErrorView
import com.example.nutriscan.ui.components.localizedAllergyLabel
import com.example.nutriscan.ui.scan.state_holder.ScanState
import com.example.nutriscan.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran d'analyse visuelle IA et de validation du « Nouveau repas ».
 * Affiche l'animation d'analyse sur la photo, les repères d'ingrédients,
 * le compteur total de calories/macros, le curseur d'ajustement de portion
 * et les actions d'édition/suppression reliées au ViewModel existant.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealResultScreen(
    state: ScanState,
    onUpdateDetectedFoodGrams: (Int, Double) -> Unit,
    onLogDetectedMeal: (MealType, String, () -> Unit) -> Unit,
    onNavigateToDiary: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onUpdateDetectedFood: (Int, String, Double) -> Unit = { idx, _, g -> onUpdateDetectedFoodGrams(idx, g) },
    onRemoveDetectedFood: (Int) -> Unit = {}
) {
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var editingFoodIndex by remember { mutableStateOf<Int?>(null) }
    var selectedFoodIndex by remember { mutableStateOf<Int?>(null) }

    var portionMultiplier by remember { mutableFloatStateOf(1.0f) }
    var baseGramsByIndex by remember { mutableStateOf<List<Double>>(emptyList()) }

    LaunchedEffect(state.isAnalyzingMeal, state.mealImageUri) {
        if (state.isAnalyzingMeal) {
            portionMultiplier = 1.0f
            baseGramsByIndex = emptyList()
            selectedFoodIndex = null
        }
    }

    LaunchedEffect(state.isAnalyzingMeal, state.detectedFoods.size) {
        if (!state.isAnalyzingMeal && state.detectedFoods.isNotEmpty() && baseGramsByIndex.isEmpty()) {
            baseGramsByIndex = state.detectedFoods.map { it.grams.coerceAtLeast(1.0) }
        }
    }

    val screenPhase = when {
        state.isAnalyzingMeal -> "ANALYZING"
        state.error != null && state.detectedFoods.isEmpty() -> "ERROR"
        state.detectedFoods.isEmpty() -> "EMPTY"
        else -> "RESULT"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.isAnalyzingMeal) R.string.identified_foods_title else R.string.new_meal_title
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (!state.isAnalyzingMeal && state.detectedFoods.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 10.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        PortionMultiplierControl(
                            multiplier = portionMultiplier,
                            onMultiplierChange = { rawValue ->
                                val snapped = ((rawValue * 10f).roundToInt() / 10f).coerceIn(0.5f, 2.0f)
                                if (snapped != portionMultiplier) {
                                    val bases = if (baseGramsByIndex.size == state.detectedFoods.size) {
                                        baseGramsByIndex
                                    } else {
                                        state.detectedFoods.map { (it.grams / portionMultiplier).coerceAtLeast(1.0) }
                                            .also { baseGramsByIndex = it }
                                    }
                                    portionMultiplier = snapped
                                    bases.forEachIndexed { idx, baseGrams ->
                                        if (idx in state.detectedFoods.indices) {
                                            onUpdateDetectedFoodGrams(idx, (baseGrams * snapped).coerceAtLeast(1.0))
                                        }
                                    }
                                }
                            }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )

                        if (state.mealAllergenAlerts.isNotEmpty()) {
                            val localizedMealAlerts = state.mealAllergenAlerts
                                .map { localizedAllergyLabel(it) }
                                .joinToString(", ")
                            AlertBanner(
                                title = stringResource(R.string.allergen_alert_title),
                                message = stringResource(R.string.allergen_confirm_add_warning, localizedMealAlerts),
                                type = AlertType.ALLERGEN,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Button(
                            onClick = {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                onLogDetectedMeal(selectedMealType, today, onNavigateToDiary)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.save_meal_btn),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = screenPhase,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "meal_result_phase"
            ) { phase ->
                when (phase) {
                    "ANALYZING" -> {
                        MealAnalyzingOverlayView(imageUri = state.mealImageUri)
                    }
                    "ERROR" -> {
                        ErrorView(
                            message = state.error ?: "",
                            onRetry = onNavigateBack
                        )
                    }
                    "EMPTY" -> {
                        EmptyView(
                            title = stringResource(R.string.no_kept_foods_title),
                            subtitle = stringResource(R.string.no_kept_foods_sub),
                            icon = Icons.Default.CameraAlt
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (!state.mealImageUri.isNullOrBlank()) {
                                item {
                                    MealAnnotatedPhotoHeader(
                                        imageUri = state.mealImageUri,
                                        foods = state.detectedFoods,
                                        selectedIndex = selectedFoodIndex,
                                        onSelectFood = { idx ->
                                            selectedFoodIndex = if (selectedFoodIndex == idx) null else idx
                                        },
                                        onRetakePhoto = onNavigateBack
                                    )
                                }
                            }

                            item {
                                MealSummaryHeroCard(
                                    foods = state.detectedFoods,
                                    mealImageUri = state.mealImageUri,
                                    portionMultiplier = portionMultiplier
                                )
                            }

                            item {
                                val localizedMealAlerts = state.mealAllergenAlerts
                                    .map { localizedAllergyLabel(it) }
                                    .joinToString(", ")
                                AllergenSurveillanceCard(
                                    matchedAllergens = state.mealAllergenAlerts,
                                    userAllergies = state.userAllergies,
                                    dangerMessage = stringResource(
                                        R.string.allergen_meal_danger_repeat_msg,
                                        localizedMealAlerts
                                    )
                                )
                            }

                            item {
                                MealMomentChipGroup(
                                    selectedMealType = selectedMealType,
                                    onSelectMealType = { selectedMealType = it }
                                )
                            }

                            item {
                                Text(
                                    text = stringResource(R.string.foods_detail_count, state.detectedFoods.size),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            itemsIndexed(state.detectedFoods) { index, food ->
                                DetectedFoodRowCard(
                                    food = food,
                                    isSelected = selectedFoodIndex == index,
                                    onSelectClick = {
                                        selectedFoodIndex = if (selectedFoodIndex == index) null else index
                                    },
                                    onGramsChanged = { newGrams ->
                                        val safeGrams = newGrams.coerceAtLeast(1.0)
                                        if (index in baseGramsByIndex.indices) {
                                            baseGramsByIndex = baseGramsByIndex.toMutableList().apply {
                                                this[index] = (safeGrams / portionMultiplier).coerceAtLeast(1.0)
                                            }
                                        }
                                        onUpdateDetectedFoodGrams(index, safeGrams)
                                    },
                                    onEditClick = { editingFoodIndex = index },
                                    onDeleteClick = {
                                        if (index in baseGramsByIndex.indices) {
                                            baseGramsByIndex = baseGramsByIndex.toMutableList().apply {
                                                removeAt(index)
                                            }
                                        }
                                        selectedFoodIndex = when {
                                            selectedFoodIndex == index -> null
                                            selectedFoodIndex != null && selectedFoodIndex!! > index -> selectedFoodIndex!! - 1
                                            else -> selectedFoodIndex
                                        }
                                        onRemoveDetectedFood(index)
                                    }
                                )
                            }

                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }

        val currentIdx = editingFoodIndex
        val editingFood = if (currentIdx != null && currentIdx in state.detectedFoods.indices) {
            state.detectedFoods[currentIdx]
        } else null
        if (editingFood != null && currentIdx != null) {
            EditDetectedFoodDialog(
                food = editingFood,
                onDismiss = { editingFoodIndex = null },
                onConfirm = { newName, newGrams ->
                    val safeGrams = newGrams.coerceAtLeast(1.0)
                    if (currentIdx in baseGramsByIndex.indices) {
                        baseGramsByIndex = baseGramsByIndex.toMutableList().apply {
                            this[currentIdx] = (safeGrams / portionMultiplier).coerceAtLeast(1.0)
                        }
                    }
                    onUpdateDetectedFood(currentIdx, newName, safeGrams)
                    editingFoodIndex = null
                }
            )
        }
    }
}

/** Boîte de dialogue modale permettant de renommer et ajuster le grammage d'un aliment IA. */
@Composable
private fun EditDetectedFoodDialog(
    food: DetectedFood,
    onDismiss: () -> Unit,
    onConfirm: (name: String, grams: Double) -> Unit
) {
    var nameText by remember(food) { mutableStateOf(food.name) }
    var gramsText by remember(food) { mutableStateOf(food.grams.roundToInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.edit_food_dialog_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text(stringResource(R.string.food_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = sanitizeDecimalInput(it) },
                    label = { Text(stringResource(R.string.portion_g)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val validGrams = gramsText.toDoubleOrNull()
            Button(
                onClick = {
                    val g = (validGrams ?: food.grams).coerceAtLeast(1.0)
                    onConfirm(nameText.trim().ifBlank { food.name }, g)
                },
                enabled = nameText.isNotBlank() && validGrams != null && validGrams > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(stringResource(R.string.validate))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
