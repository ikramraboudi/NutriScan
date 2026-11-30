package com.example.nutriscan.ui.diary.ui_elements

import com.example.nutriscan.ui.diary.state_holder.DiaryState

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.common.sanitizeDecimalInput
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Écran d'ajout manuel d'un repas ou aliment personnalisé dans le journal nutritionnel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    state: DiaryState,
    onAddCustomMeal: (
        foodName: String,
        mealType: MealType,
        grams: Double,
        calories: Double,
        proteins: Double,
        carbs: Double,
        fat: Double,
        date: String,
        onComplete: () -> Unit
    ) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    mealType: String? = null,
    date: String? = null,
    mealId: Long? = null,
    onLoadMealForEdit: (Long?) -> Unit = {},
    onUpdateCustomMeal: (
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
    ) -> Unit = { _, fn, mt, g, cal, p, c, f, d, done ->
        onAddCustomMeal(fn, mt, g, cal, p, c, f, d, done)
    }
) {
    val isEditMode = mealId != null && mealId > 0L

    LaunchedEffect(mealId) {
        onLoadMealForEdit(mealId)
    }

    val effectiveDate = remember(date, state.selectedDate, state.editingMeal, isEditMode) {
        when {
            isEditMode && state.editingMeal != null -> state.editingMeal.date
            !date.isNullOrBlank() -> date
            state.selectedDate.isNotBlank() -> state.selectedDate
            else -> SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }
    }

    val todayLabel = stringResource(R.string.today)
    val formattedTargetDate = remember(effectiveDate, todayLabel, Locale.getDefault()) {
        formatFrenchDisplayDate(effectiveDate, todayLabel)
    }

    var selectedMealType by remember {
        mutableStateOf(
            mealType?.let { MealType.fromString(it) } ?: MealType.LUNCH
        )
    }

    var foodName by remember { mutableStateOf("") }
    var gramsText by remember { mutableStateOf("150") }
    var caloriesText by remember { mutableStateOf("250") }
    var proteinsText by remember { mutableStateOf("15") }
    var carbsText by remember { mutableStateOf("30") }
    var fatText by remember { mutableStateOf("8") }

    LaunchedEffect(state.editingMeal?.id, isEditMode) {
        val meal = state.editingMeal
        if (isEditMode && meal != null && meal.id == mealId) {
            selectedMealType = meal.mealType
            foodName = meal.foodName
            gramsText = formatNumberInput(meal.grams)
            caloriesText = formatNumberInput(meal.calories)
            proteinsText = formatNumberInput(meal.proteins)
            carbsText = formatNumberInput(meal.carbs)
            fatText = formatNumberInput(meal.fat)
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val emptyFoodErrorText = stringResource(R.string.error_empty_food_name)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) stringResource(R.string.edit_meal_title) else stringResource(R.string.add_meal_title),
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Indication claire de la date cible
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PrimaryLightContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.date_label_format, formattedTargetDate, effectiveDate),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PrimaryGreen
                    )
                }
            }

            // Sélection du moment du repas
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.meal_moment_label),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            MealType.BREAKFAST to stringResource(R.string.meal_chip_morning),
                            MealType.LUNCH to stringResource(R.string.meal_chip_noon),
                            MealType.DINNER to stringResource(R.string.meal_chip_evening),
                            MealType.SNACK to stringResource(R.string.meal_chip_snack)
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = selectedMealType == type,
                                onClick = { selectedMealType = type },
                                label = { Text(label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryGreen.copy(alpha = 0.2f),
                                    selectedLabelColor = PrimaryGreen
                                )
                            )
                        }
                    }
                }
            }

            // Informations principales
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.food_details),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = foodName,
                        onValueChange = { foodName = it },
                        label = { Text(stringResource(R.string.food_name_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = gramsText,
                            onValueChange = { gramsText = sanitizeDecimalInput(it) },
                            label = { Text(stringResource(R.string.portion_g)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = caloriesText,
                            onValueChange = { caloriesText = sanitizeDecimalInput(it) },
                            label = { Text(stringResource(R.string.calories_kcal)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Macronutriments
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.macros_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = proteinsText,
                            onValueChange = { proteinsText = sanitizeDecimalInput(it) },
                            label = { Text(stringResource(R.string.protein_g)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MacroProtein)
                        )

                        OutlinedTextField(
                            value = carbsText,
                            onValueChange = { carbsText = sanitizeDecimalInput(it) },
                            label = { Text(stringResource(R.string.carbs_g)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MacroCarbs)
                        )

                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = sanitizeDecimalInput(it) },
                            label = { Text(stringResource(R.string.fat_g)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MacroFat)
                        )
                    }

                    val p = proteinsText.toDoubleOrNull() ?: 0.0
                    val c = carbsText.toDoubleOrNull() ?: 0.0
                    val f = fatText.toDoubleOrNull() ?: 0.0
                    val atwaterKcal = (p * 4.0) + (c * 4.0) + (f * 9.0)

                    OutlinedButton(
                        onClick = { caloriesText = formatNumberInput(atwaterKcal) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.calculate_atwater_btn, formatNumberInput(atwaterKcal)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bouton de validation
            Button(
                onClick = {
                    if (foodName.isBlank()) {
                        errorMessage = emptyFoodErrorText
                        return@Button
                    }
                    val grams = gramsText.toDoubleOrNull() ?: 100.0
                    val calories = caloriesText.toDoubleOrNull() ?: 0.0
                    val proteins = proteinsText.toDoubleOrNull() ?: 0.0
                    val carbs = carbsText.toDoubleOrNull() ?: 0.0
                    val fat = fatText.toDoubleOrNull() ?: 0.0

                    if (mealId != null && mealId > 0L) {
                        onUpdateCustomMeal(
                            mealId,
                            foodName.trim(),
                            selectedMealType,
                            grams,
                            calories,
                            proteins,
                            carbs,
                            fat,
                            effectiveDate,
                            onNavigateBack
                        )
                    } else {
                        onAddCustomMeal(
                            foodName.trim(),
                            selectedMealType,
                            grams,
                            calories,
                            proteins,
                            carbs,
                            fat,
                            effectiveDate,
                            onNavigateBack
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditMode) stringResource(R.string.update_meal) else stringResource(R.string.save_to_diary),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

/** Formate un nombre décimal proprement sans ".0" inutile pour l'édition. */
private fun formatNumberInput(value: Double): String {
    val rounded = Math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}

/** Formate une date YYYY-MM-DD en libellé lisible localisé (ou "Aujourd'hui"). */
private fun formatFrenchDisplayDate(dateStr: String, todayLabel: String): String {
    return try {
        val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdfInput.format(Date())
        if (dateStr == todayStr) {
            todayLabel
        } else {
            val sdfOutput = SimpleDateFormat("EEEE d MMMM", Locale.getDefault())
            sdfInput.parse(dateStr)?.let {
                sdfOutput.format(it).replaceFirstChar { ch -> ch.uppercase() }
            } ?: dateStr
        }
    } catch (_: Exception) {
        dateStr
    }
}
