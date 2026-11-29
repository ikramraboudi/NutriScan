package com.example.nutriscan.ui.scan.ui_elements

import com.example.nutriscan.ui.scan.state_holder.ScanState

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.nutriscan.R
import com.example.nutriscan.common.sanitizeDecimalInput
import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.components.ConfidenceChip
import com.example.nutriscan.ui.components.EmptyView
import com.example.nutriscan.ui.components.ErrorView
import com.example.nutriscan.ui.components.LoadingView
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran d'affichage des aliments détectés sur une photo de plat par l'IA.
 * Permet l'ajustement du grammage de chaque aliment et la validation dans le journal.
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.identified_foods_title),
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
            if (state.detectedFoods.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = {
                                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                onLogDetectedMeal(selectedMealType, today, onNavigateToDiary)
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
            when {
                state.isAnalyzingMeal -> {
                    LoadingView(message = stringResource(R.string.analyzing_meal_msg))
                }
                state.error != null && state.detectedFoods.isEmpty() -> {
                    ErrorView(
                        message = state.error,
                        onRetry = onNavigateBack
                    )
                }
                state.detectedFoods.isEmpty() -> {
                    EmptyView(
                        title = stringResource(R.string.no_kept_foods_title),
                        subtitle = stringResource(R.string.no_kept_foods_sub),
                        icon = Icons.Default.CameraAlt
                    )
                }
                state.detectedFoods.isNotEmpty() -> {
                    val totalCalories = state.detectedFoods.sumOf { it.calories }
                    val totalProteins = state.detectedFoods.sumOf { it.proteins }
                    val totalCarbs = state.detectedFoods.sumOf { it.carbs }
                    val totalFat = state.detectedFoods.sumOf { it.fat }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Carte Résumé du Repas
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    if (!state.mealImageUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = state.mealImageUri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = stringResource(R.string.estimated_total),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${totalCalories.roundToInt()} kcal",
                                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                                color = PrimaryGreen
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            MacroBadge("P", "${totalProteins.roundToInt()}g", MacroProtein)
                                            MacroBadge("G", "${totalCarbs.roundToInt()}g", MacroCarbs)
                                            MacroBadge("L", "${totalFat.roundToInt()}g", MacroFat)
                                        }
                                    }
                                }
                            }
                        }

                        // Sélecteur du type de repas
                        item {
                            Column {
                                Text(
                                    text = stringResource(R.string.meal_moment_label),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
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

                        // Titre de la liste des aliments
                        item {
                            Text(
                                text = stringResource(R.string.foods_detail_count, state.detectedFoods.size),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        // Éléments détectés avec contrôle de portions
                        itemsIndexed(state.detectedFoods) { index, food ->
                            DetectedFoodItemCard(
                                food = food,
                                onGramsChanged = { newGrams ->
                                    onUpdateDetectedFoodGrams(index, newGrams)
                                },
                                onEditClick = { editingFoodIndex = index },
                                onDeleteClick = { onRemoveDetectedFood(index) }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(60.dp))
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
                    onUpdateDetectedFood(currentIdx, newName, newGrams)
                    editingFoodIndex = null
                }
            )
        }
    }
}

@Composable
private fun DetectedFoodItemCard(
    food: DetectedFood,
    onGramsChanged: (Double) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ConfidenceChip(confidence = food.confidence)
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Modifier l'aliment",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Supprimer l'aliment",
                            tint = AlertRed.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calories & portions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${food.calories.roundToInt()} kcal • P:${food.proteins.roundToInt()}g • G:${food.carbs.roundToInt()}g • L:${food.fat.roundToInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Sélecteur de grammage (+ / -)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { onGramsChanged(food.grams - 25.0) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "-25g", modifier = Modifier.size(16.dp))
                    }

                    Text(
                        text = "${food.grams.roundToInt()}g",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = { onGramsChanged(food.grams + 25.0) },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "+25g", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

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
                text = "Modifier l'aliment détecté",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Nom de l'aliment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = sanitizeDecimalInput(it) },
                    label = { Text("Portion (g)") },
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
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
private fun MacroBadge(letter: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = letter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
