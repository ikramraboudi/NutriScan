package com.example.nutriscan.ui.scan.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.nutriscan.R
import com.example.nutriscan.common.sanitizeDecimalInput
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Nutriments
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen

/**
 * Boîte de dialogue affichant les informations extraites par OCR (Text Recognition)
 * d'un tableau nutritionnel pour permettre à l'utilisateur de valider, corriger, nommer et enregistrer
 * l'aliment dans son journal quotidien.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionOcrResultDialog(
    nutriments: Nutriments,
    onDismiss: () -> Unit,
    onSaveToDiary: (name: String, grams: Double, mealType: MealType, correctedNutriments: Nutriments) -> Unit,
    modifier: Modifier = Modifier
) {
    var foodName by remember { mutableStateOf("Aliment scanné") }
    var selectedGrams by remember { mutableDoubleStateOf(100.0) }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var isEditingValues by remember { mutableStateOf(false) }

    var calories100gText by remember(nutriments) { mutableStateOf(formatCleanDecimal(nutriments.calories)) }
    var proteins100gText by remember(nutriments) { mutableStateOf(formatCleanDecimal(nutriments.proteins)) }
    var carbs100gText by remember(nutriments) { mutableStateOf(formatCleanDecimal(nutriments.carbs)) }
    var fat100gText by remember(nutriments) { mutableStateOf(formatCleanDecimal(nutriments.fat)) }

    val scrollState = rememberScrollState()

    val baseCalories = calories100gText.toDoubleOrNull() ?: 0.0
    val baseProteins = proteins100gText.toDoubleOrNull() ?: 0.0
    val baseCarbs = carbs100gText.toDoubleOrNull() ?: 0.0
    val baseFat = fat100gText.toDoubleOrNull() ?: 0.0

    val ratio = selectedGrams / 100.0
    val calculatedCalories = Math.round(baseCalories * ratio)
    val calculatedProteins = Math.round(baseProteins * ratio * 10.0) / 10.0
    val calculatedCarbs = Math.round(baseCarbs * ratio * 10.0) / 10.0
    val calculatedFat = Math.round(baseFat * ratio * 10.0) / 10.0

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                // En-tête
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PrimaryGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.ocr_detected_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = stringResource(R.string.ocr_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Fermer")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nom de l'aliment
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Nom de l'aliment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryGreen,
                        focusedLabelColor = PrimaryGreen
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sélecteur de portion (grammes)
                Text(
                    text = "Portion : ${selectedGrams.toInt()} g",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { if (selectedGrams > 10) selectedGrams -= 10 },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Moins 10g")
                    }

                    // Boutons rapides
                    listOf(50.0, 100.0, 150.0, 200.0).forEach { grams ->
                        Surface(
                            onClick = { selectedGrams = grams },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedGrams == grams) PrimaryGreen else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${grams.toInt()}g",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedGrams == grams) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    IconButton(
                        onClick = { selectedGrams += 10 },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Plus 10g")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Synthèse nutritionnelle calculée
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Calories estimées",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$calculatedCalories kcal",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryDarkGreen
                                )
                                IconButton(
                                    onClick = { isEditingValues = !isEditingValues },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Corriger les valeurs pour 100g",
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        if (isEditingValues) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Corriger les valeurs lues (pour 100g) :",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = calories100gText,
                                    onValueChange = { calories100gText = sanitizeDecimalInput(it) },
                                    label = { Text("kcal", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = proteins100gText,
                                    onValueChange = { proteins100gText = sanitizeDecimalInput(it) },
                                    label = { Text("Prot.", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = carbs100gText,
                                    onValueChange = { carbs100gText = sanitizeDecimalInput(it) },
                                    label = { Text("Gluc.", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fat100gText,
                                    onValueChange = { fat100gText = sanitizeDecimalInput(it) },
                                    label = { Text("Lip.", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OcrMacroItem("Protéines", "$calculatedProteins g", MacroProtein)
                            OcrMacroItem("Glucides", "$calculatedCarbs g", MacroCarbs)
                            OcrMacroItem("Lipides", "$calculatedFat g", MacroFat)
                        }

                        if (nutriments.sugars > 0 || nutriments.salt > 0) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (nutriments.sugars > 0) {
                                    val sugars = Math.round(nutriments.sugars * ratio * 10.0) / 10.0
                                    Text(
                                        text = "dont sucres : $sugars g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (nutriments.salt > 0) {
                                    val salt = Math.round(nutriments.salt * ratio * 10.0) / 10.0
                                    Text(
                                        text = "sel : $salt g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Choix du type de repas
                Text(
                    text = "Ajouter au repas :",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        MealType.BREAKFAST to stringResource(R.string.meal_chip_morning),
                        MealType.LUNCH to stringResource(R.string.meal_chip_noon),
                        MealType.DINNER to stringResource(R.string.meal_chip_evening),
                        MealType.SNACK to stringResource(R.string.meal_chip_snack)
                    ).forEach { (mealType, label) ->
                        val isSelected = selectedMealType == mealType
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMealType = mealType },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryGreen
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Boutons d'action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(stringResource(R.string.rescan))
                    }

                    Button(
                        onClick = {
                            val corrected = nutriments.copy(
                                calories = baseCalories,
                                proteins = baseProteins,
                                carbs = baseCarbs,
                                fat = baseFat
                            )
                            onSaveToDiary(foodName, selectedGrams, selectedMealType, corrected)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        modifier = Modifier.weight(1.5f)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    }
}

/** Formate un décimal sans ".0" inutile pour pré-remplir les champs éditables. */
private fun formatCleanDecimal(value: Double): String {
    val rounded = Math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}

/** Affiche un macronutriment et son grammage dans la carte de synthèse OCR. */
@Composable
private fun OcrMacroItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = color)
        Text(text = value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}
