package com.example.nutriscan.ui.scan.ui_elements

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.DetectedFood
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.components.ConfidenceChip
import com.example.nutriscan.ui.components.drawRoundedCornerBrackets
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.DarkScannerBg
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.roundToInt

private data class PhotoPinAnchor(val xFraction: Float, val yFraction: Float)

private val PHOTO_PIN_SLOTS = listOf(
    PhotoPinAnchor(0.06f, 0.14f),
    PhotoPinAnchor(0.50f, 0.18f),
    PhotoPinAnchor(0.08f, 0.56f),
    PhotoPinAnchor(0.48f, 0.62f),
    PhotoPinAnchor(0.25f, 0.37f)
)

/**
 * Vue d'analyse fluide sur la photo capturée / importée avec faisceau de balayage vert,
 * repères d'exploration animés et progression visuelle (étape 00:03-00:04 de la vidéo).
 */
@Composable
fun MealAnalyzingOverlayView(
    imageUri: String?,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "meal_ai_scan")
    val beamProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beam_progress"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.45f)),
            colors = CardDefaults.cardColors(containerColor = DarkScannerBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = PrimaryGreen.copy(alpha = 0.65f),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }

                // Superposition animée : coins, faisceau laser vert et points de détection
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pad = 16.dp.toPx()
                    drawRoundedCornerBrackets(
                        left = pad,
                        top = pad,
                        boxWidth = size.width - 2f * pad,
                        boxHeight = size.height - 2f * pad,
                        cornerRadius = 18.dp.toPx(),
                        cornerLength = 28.dp.toPx(),
                        strokeWidth = 3.dp.toPx(),
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    val beamY = size.height * beamProgress
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                PrimaryGreen.copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            startY = (beamY - 32.dp.toPx()).coerceAtLeast(0f),
                            endY = (beamY + 32.dp.toPx()).coerceAtMost(size.height)
                        ),
                        topLeft = Offset(pad, (beamY - 32.dp.toPx()).coerceAtLeast(0f)),
                        size = androidx.compose.ui.geometry.Size(
                            width = size.width - 2f * pad,
                            height = 64.dp.toPx()
                        )
                    )
                    drawLine(
                        color = PrimaryGreen,
                        start = Offset(pad + 6.dp.toPx(), beamY),
                        end = Offset(size.width - pad - 6.dp.toPx(), beamY),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    val scanNodes = listOf(
                        Offset(size.width * 0.30f, size.height * 0.34f),
                        Offset(size.width * 0.66f, size.height * 0.38f),
                        Offset(size.width * 0.44f, size.height * 0.64f),
                        Offset(size.width * 0.70f, size.height * 0.68f)
                    )
                    scanNodes.forEach { pt ->
                        drawCircle(
                            color = PrimaryGreen.copy(alpha = 0.28f * pulseAlpha),
                            radius = 14.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = pulseAlpha),
                            radius = 4.5.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.analyzing_meal_msg),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.analyzing_meal_sub),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(6.dp)
                .clip(CircleShape),
            color = PrimaryGreen,
            trackColor = PrimaryGreen.copy(alpha = 0.18f)
        )
    }
}

/**
 * Photo du plat annotée avec des repères visuels flottants positionnés sur l'image
 * pour chaque aliment réel détecté par l'IA.
 */
@Composable
fun MealAnnotatedPhotoHeader(
    imageUri: String?,
    foods: List<DetectedFood>,
    selectedIndex: Int?,
    onSelectFood: (Int) -> Unit,
    onRetakePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (imageUri.isNullOrBlank()) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp)
        ) {
            val containerWidth = maxWidth
            val containerHeight = maxHeight

            AsyncImage(
                model = imageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.55f)
                            )
                        )
                    )
            )

            // Étiquettes / repères visuels répartis sur la photo (aliments et calories réelles)
            foods.take(PHOTO_PIN_SLOTS.size).forEachIndexed { index, food ->
                val slot = PHOTO_PIN_SLOTS[index]
                val isSelected = selectedIndex == index
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) PrimaryGreen else Color.Black.copy(alpha = 0.72f),
                    label = "pin_bg"
                )

                Row(
                    modifier = Modifier
                        .offset(
                            x = containerWidth * slot.xFraction,
                            y = containerHeight * slot.yFraction
                        )
                        .widthIn(max = containerWidth * 0.45f)
                        .clip(CircleShape)
                        .background(pillColor)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Color.White else PrimaryGreen.copy(alpha = 0.8f),
                            shape = CircleShape
                        )
                        .clickable { onSelectFood(index) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color.White else PrimaryGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${food.name} • ${food.calories.roundToInt()} kcal",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Raccourci Reprendre en haut à droite
            Surface(
                onClick = onRetakePhoto,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.retake_photo),
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.retake_photo),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            // Consigne discrète en bas de la photo
            Text(
                text = stringResource(R.string.detected_foods_tap_hint),
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

/**
 * Carte principale « Nouveau repas » inspirée des frames 00:05-00:10 :
 * en-tête du repas avec score de confiance réel, grand compteur de calories animé et macros compactes.
 */
@Composable
fun MealSummaryHeroCard(
    foods: List<DetectedFood>,
    mealImageUri: String?,
    portionMultiplier: Float,
    modifier: Modifier = Modifier
) {
    val totalCalories = foods.sumOf { it.calories }
    val totalProteins = foods.sumOf { it.proteins }
    val totalCarbs = foods.sumOf { it.carbs }
    val totalFat = foods.sumOf { it.fat }
    val totalGrams = foods.sumOf { it.grams }.roundToInt()

    val avgConfidencePct = if (foods.isNotEmpty()) {
        (foods.map { it.confidence }.average() * 100.0).roundToInt().coerceIn(0, 100)
    } else 0
    val confidenceColor = when {
        avgConfidencePct >= 80 -> PrimaryGreen
        avgConfidencePct >= 50 -> WarningAmber
        else -> AlertRed
    }

    val mealTitleSummary = when {
        foods.isEmpty() -> stringResource(R.string.new_meal_title)
        foods.size == 1 -> foods.first().name
        foods.size == 2 -> "${foods[0].name} • ${foods[1].name}"
        else -> "${foods[0].name} • ${foods[1].name} +${foods.size - 2}"
    }

    val animatedCalories by animateIntAsState(
        targetValue = totalCalories.roundToInt(),
        animationSpec = tween(durationMillis = 280),
        label = "meal_total_calories"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.30f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!mealImageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = mealImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PrimaryLightContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = PrimaryDarkGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mealTitleSummary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (foods.size == 1) {
                            stringResource(R.string.meal_items_single_grams, totalGrams)
                        } else {
                            stringResource(R.string.meal_items_count_grams, totalGrams, foods.size)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = confidenceColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stringResource(R.string.meal_confidence_score, avgConfidencePct),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = confidenceColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.estimated_total),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$animatedCalories",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 38.sp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                        if (kotlin.math.abs(portionMultiplier - 1f) >= 0.05f) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = PrimaryGreen.copy(alpha = 0.14f),
                                modifier = Modifier.padding(bottom = 5.dp)
                            ) {
                                Text(
                                    text = "×${String.format(Locale.US, "%.1f", portionMultiplier)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompactMacroDotPill(
                        label = stringResource(R.string.protein),
                        grams = totalProteins.roundToInt(),
                        color = MacroProtein
                    )
                    CompactMacroDotPill(
                        label = stringResource(R.string.carbs),
                        grams = totalCarbs.roundToInt(),
                        color = MacroCarbs
                    )
                    CompactMacroDotPill(
                        label = stringResource(R.string.fat),
                        grams = totalFat.roundToInt(),
                        color = MacroFat
                    )
                }
            }
        }
    }
}

/** Pastille compacte affichant un point coloré, les grammes et le nom d'un macro. */
@Composable
private fun CompactMacroDotPill(
    label: String,
    grams: Int,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${grams}g",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Sélecteur réactif du moment du repas (Matin / Midi / Soir / Collation).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MealMomentChipGroup(
    selectedMealType: MealType,
    onSelectMealType: (MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.meal_moment_label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                MealType.BREAKFAST to stringResource(R.string.meal_chip_morning),
                MealType.LUNCH to stringResource(R.string.meal_chip_noon),
                MealType.DINNER to stringResource(R.string.meal_chip_evening),
                MealType.SNACK to stringResource(R.string.meal_chip_snack)
            ).forEach { (type, label) ->
                val selected = selectedMealType == type
                Surface(
                    onClick = { onSelectMealType(type) },
                    shape = CircleShape,
                    color = if (selected) PrimaryGreen.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = if (selected) BorderStroke(1.dp, PrimaryGreen) else null
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

/**
 * Ligne structurée d'aliment détecté avec coche d'activation, calories individuelles,
 * contrôles rapides (+25g/-25g) et actions Modifier / Supprimer.
 */
@Composable
fun DetectedFoodRowCard(
    food: DetectedFood,
    isSelected: Boolean,
    onSelectClick: () -> Unit,
    onGramsChanged: (Double) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectClick),
        shape = RoundedCornerShape(16.dp),
        border = if (isSelected) BorderStroke(1.5.dp, PrimaryGreen) else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        ConfidenceChip(confidence = food.confidence)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${food.grams.roundToInt()} g • P:${food.proteins.roundToInt()}g • G:${food.carbs.roundToInt()}g • L:${food.fat.roundToInt()}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "${food.calories.roundToInt()} kcal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { onGramsChanged(food.grams - 25.0) },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "-25g", modifier = Modifier.size(15.dp))
                    }

                    Text(
                        text = "${food.grams.roundToInt()}g",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = { onGramsChanged(food.grams + 25.0) },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "+25g", modifier = Modifier.size(15.dp))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.edit),
                            tint = PrimaryGreen,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = stringResource(R.string.delete),
                            tint = AlertRed.copy(alpha = 0.85f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Barre de réglage dynamique de portion (multiplicateur 0.5x à 2.0x) inspirée de la vidéo.
 */
@Composable
fun PortionMultiplierControl(
    multiplier: Float,
    onMultiplierChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.portion_slider_title),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (kotlin.math.abs(multiplier - 1f) >= 0.05f) {
                    Text(
                        text = stringResource(R.string.portion_multiplier_reset),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryGreen,
                        modifier = Modifier
                            .clickable { onMultiplierChange(1f) }
                            .padding(end = 8.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = PrimaryGreen.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "×${String.format(Locale.US, "%.1f", multiplier)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Slider(
            value = multiplier,
            onValueChange = onMultiplierChange,
            valueRange = 0.5f..2.0f,
            steps = 14,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryGreen,
                activeTrackColor = PrimaryGreen,
                inactiveTrackColor = PrimaryGreen.copy(alpha = 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("0.5×", "1.0×", "1.5×", "2.0×").forEach { tick ->
                Text(
                    text = tick,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
