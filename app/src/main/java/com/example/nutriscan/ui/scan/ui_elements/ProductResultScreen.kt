package com.example.nutriscan.ui.scan.ui_elements

import com.example.nutriscan.ui.scan.state_holder.ScanState

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.nutriscan.R
import com.example.nutriscan.common.sanitizeDecimalInput
import com.example.nutriscan.domain.models.HealthConditionAlert
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.domain.models.Product
import com.example.nutriscan.ui.components.AlertBanner
import com.example.nutriscan.ui.components.AlertType
import com.example.nutriscan.ui.components.AllergenSurveillanceCard
import com.example.nutriscan.ui.components.ErrorView
import com.example.nutriscan.ui.components.FullNutriScoreBanner
import com.example.nutriscan.ui.components.HealthConditionVigilanceCard
import com.example.nutriscan.ui.components.HealthScoreGauge
import com.example.nutriscan.ui.components.ProductCard
import com.example.nutriscan.ui.components.ProductDetailSkeleton
import com.example.nutriscan.ui.components.localizedAllergyLabel
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedDarkBorder
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.WarningAmber
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Écran complet de détail d'un produit alimentaire scanné ou recherché.
 * Affiche le score santé (Health Score), les points forts/faibles, le Nutri-Score officiel,
 * le groupe NOVA, les alertes d'allergènes et les alternatives plus saines.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductResultScreen(
    barcode: String,
    state: ScanState,
    onLoadProduct: (String, Boolean) -> Unit,
    onAddProductToDiary: (Product, Double, MealType, String, () -> Unit) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToAlternative: (String) -> Unit,
    modifier: Modifier = Modifier,
    isScanned: Boolean = false
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddToDiaryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(barcode, isScanned) {
        if (state.product?.barcode != barcode && !(state.isLoading && state.scannedBarcode == barcode)) {
            onLoadProduct(barcode, isScanned)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.product_detail_title),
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
            if (state.product != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = { showAddToDiaryDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.add_to_diary_btn),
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
                state.isLoading -> {
                    ProductDetailSkeleton()
                }
                state.error != null && state.product == null -> {
                    ErrorView(
                        message = state.error,
                        onRetry = { onLoadProduct(barcode, isScanned) }
                    )
                }
                state.product != null -> {
                    val product = state.product
                    ProductDetailContent(
                        product = product,
                        allergenAlerts = state.allergenAlerts,
                        userAllergies = state.userAllergies,
                        healthConditionAlerts = state.healthConditionAlerts,
                        alternatives = state.alternatives,
                        isCachedOffline = state.isProductFromOfflineCache,
                        onAlternativeClick = onNavigateToAlternative
                    )
                }
            }
        }

        // Dialogue d'ajout au journal
        if (showAddToDiaryDialog && state.product != null) {
            AddToDiaryDialog(
                product = state.product,
                allergenAlerts = state.allergenAlerts,
                onDismiss = { showAddToDiaryDialog = false },
                onConfirm = { grams, mealType ->
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    onAddProductToDiary(
                        state.product,
                        grams,
                        mealType,
                        today
                    ) {
                        showAddToDiaryDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Produit ajouté à votre journal !")
                        }
                    }
                }
            )
        }
    }
}

/** Contenu détaillé du produit (image, allergènes, HealthScore, Nutri-Score, macros, alternatives). */
@Composable
private fun ProductDetailContent(
    product: Product,
    allergenAlerts: List<String>,
    userAllergies: List<String> = emptyList(),
    healthConditionAlerts: List<HealthConditionAlert> = emptyList(),
    alternatives: List<Product>,
    isCachedOffline: Boolean = false,
    onAlternativeClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val localizedAlerts = allergenAlerts.map { localizedAllergyLabel(it) }
    val alertsSummary = localizedAlerts.joinToString(", ")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Alerte mode hors ligne si produit servi du cache
        if (isCachedOffline) {
            AlertBanner(
                title = stringResource(R.string.offline_data_title),
                message = stringResource(R.string.offline_data_msg),
                type = AlertType.WARNING
            )
        }
        // En-tête : Image et nom du produit
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                if (!product.imageUrl.isNullOrBlank() || !product.thumbnailSmallUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl ?: product.thumbnailSmallUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(96.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Fastfood,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!product.brands.isNullOrBlank()) {
                    Text(
                        text = product.brands,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!product.quantity.isNullOrBlank()) {
                    Text(
                        text = product.quantity,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Bloc « Surveillance allergènes » : rouge vif avec répétition du danger si détecté, neutre/rassurant sinon
        AllergenSurveillanceCard(
            matchedAllergens = allergenAlerts,
            userAllergies = userAllergies,
            dangerMessage = stringResource(R.string.allergen_danger_repeat_msg, alertsSummary)
        )

        // Carte ambre de vigilance nutritionnelle (Diabète / Hypertension / Cholestérol) si seuils dépassés
        if (healthConditionAlerts.isNotEmpty()) {
            HealthConditionVigilanceCard(alerts = healthConditionAlerts)
        }

        // Jauge et analyse du Score Santé NutriScan
        product.healthScore?.let { health ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.health_score_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HealthScoreGauge(
                            score = health.score,
                            label = health.label,
                            size = 120.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Points positifs
                            health.positivePoints.take(2).forEach { point ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Points négatifs
                            health.negativePoints.take(2).forEach { point ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bannières Nutri-Score & NOVA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.official_classifications),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FullNutriScoreBanner(nutriScore = product.nutriScore)

                    product.novaGroup?.let { nova ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.nova_group_label, nova),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Tableau des valeurs nutritionnelles (pour 100g)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.nutritional_values_100g),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(12.dp))

                val nutriments = product.nutriments
                NutrientRow(stringResource(R.string.calories_kcal), "${nutriments.calories.toInt()} kcal", bold = true)
                NutrientRow(stringResource(R.string.protein), "${nutriments.proteins} g")
                NutrientRow(stringResource(R.string.carbs), "${nutriments.carbs} g")
                NutrientRow(stringResource(R.string.nutrients_sugars), "${nutriments.sugars} g", indent = true)
                NutrientRow(stringResource(R.string.fat), "${nutriments.fat} g")
                NutrientRow(stringResource(R.string.nutrients_saturated), "${nutriments.saturatedFat} g", indent = true)
                NutrientRow(stringResource(R.string.nutrients_fibers), "${nutriments.fiber} g")
                NutrientRow(stringResource(R.string.nutrients_salt), "${nutriments.salt} g")
            }
        }

        // Ingrédients
        if (!product.ingredientsText.isNullOrBlank()) {
            val dangerBorder = if (allergenAlerts.isNotEmpty()) {
                BorderStroke(1.5.dp, if (isDark) AlertRedDarkBorder else AlertRed)
            } else null
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = dangerBorder,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ingredients_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        if (allergenAlerts.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = AlertRed
                            ) {
                                Text(
                                    text = stringResource(R.string.allergen_danger_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = product.ingredientsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Alternatives plus saines
        if (alternatives.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.healthier_alternatives),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(alternatives) { alt ->
                        ProductCard(
                            product = alt,
                            onClick = { onAlternativeClick(alt.barcode) },
                            modifier = Modifier.width(260.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

/** Ligne du tableau des valeurs nutritionnelles pour 100g. */
@Composable
private fun NutrientRow(name: String, value: String, bold: Boolean = false, indent: Boolean = false) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                else MaterialTheme.typography.bodyMedium,
                color = if (indent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = if (bold) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                else MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    }
}

/** Dialogue de sélection de portion (g) et de moment du repas pour ajouter au journal. */
@Composable
private fun AddToDiaryDialog(
    product: Product,
    allergenAlerts: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (grams: Double, mealType: MealType) -> Unit
) {
    var gramsText by remember { mutableStateOf("100") }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.add_to_diary_btn),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                if (allergenAlerts.isNotEmpty()) {
                    val localized = allergenAlerts.map { localizedAllergyLabel(it) }.joinToString(", ")
                    AlertBanner(
                        title = stringResource(R.string.allergen_alert_title),
                        message = stringResource(R.string.allergen_confirm_add_warning, localized),
                        type = AlertType.ALLERGEN
                    )
                }

                // Sélecteur de repas
                Text(
                    text = stringResource(R.string.meal_moment_label),
                    style = MaterialTheme.typography.labelMedium
                )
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
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen.copy(alpha = 0.2f),
                                selectedLabelColor = PrimaryGreen
                            )
                        )
                    }
                }

                // Saisie des grammes
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = sanitizeDecimalInput(it) },
                    label = { Text(stringResource(R.string.portion_g)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                val grams = gramsText.toDoubleOrNull() ?: 0.0
                val ratio = grams / 100.0
                Text(
                    text = "≈ ${(product.nutriments.calories * ratio).toInt()} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryGreen
                )
            }
        },
        confirmButton = {
            val validGrams = gramsText.toDoubleOrNull()
            Button(
                onClick = {
                    val grams = (validGrams ?: 100.0).coerceAtLeast(0.1)
                    onConfirm(grams, selectedMealType)
                },
                enabled = validGrams != null && validGrams > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
