package com.example.nutriscan.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.Recommendation
import com.example.nutriscan.domain.use_cases.GetRecommendationsUseCase
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.PrimaryContainerDark
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import com.example.nutriscan.ui.theme.WarningAmberBackground
import kotlin.math.roundToInt

private data class AdvicePastelStyle(
    val lightBg: Color,
    val darkBg: Color,
    val accent: Color
)

private val ADVICE_PASTEL_PALETTE = listOf(
    AdvicePastelStyle(
        lightBg = Color(0xFFECFDF5), // Vert menthe très doux
        darkBg = Color(0xFF132E23),
        accent = Color(0xFF0D9A63)
    ),
    AdvicePastelStyle(
        lightBg = Color(0xFFEFF6FF), // Bleu ciel pastel
        darkBg = Color(0xFF142438),
        accent = Color(0xFF2563EB)
    ),
    AdvicePastelStyle(
        lightBg = Color(0xFFFFFBEB), // Ambre / pêche très clair
        darkBg = Color(0xFF332612),
        accent = Color(0xFFD97706)
    ),
    AdvicePastelStyle(
        lightBg = Color(0xFFF5F3FF), // Lavande très doux
        darkBg = Color(0xFF241C3A),
        accent = Color(0xFF7C3AED)
    ),
    AdvicePastelStyle(
        lightBg = Color(0xFFFFF1F2), // Corail rosé très clair
        darkBg = Color(0xFF361820),
        accent = Color(0xFFE11D48)
    )
)

/**
 * Carte-conseil visuelle et interactive (dépliage fluide + fond pastel très clair distinct + badge priorité + raccourci actionnel).
 * Alimentée exclusivement par les recommandations réelles du domaine.
 */
@Composable
fun NutritionAdviceCard(
    recommendation: Recommendation,
    modifier: Modifier = Modifier,
    colorIndex: Int = 0,
    initiallyExpanded: Boolean = false,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    var expanded by remember(recommendation.id) { mutableStateOf(initiallyExpanded) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val safePaletteIndex = ((colorIndex % ADVICE_PASTEL_PALETTE.size) + ADVICE_PASTEL_PALETTE.size) % ADVICE_PASTEL_PALETTE.size
    val pastelStyle = ADVICE_PASTEL_PALETTE[safePaletteIndex]
    val cardBackground = if (isDark) pastelStyle.darkBg else pastelStyle.lightBg
    val accentColor = pastelStyle.accent
    val iconContainerBg = accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
    val thematicIcon = when (recommendation.iconName.lowercase()) {
        "fitness" -> Icons.Default.FitnessCenter
        "check" -> Icons.Default.CheckCircle
        "restaurant" -> Icons.Default.Restaurant
        "warning" -> Icons.Default.Warning
        "water" -> Icons.Default.WaterDrop
        "shield" -> Icons.Default.VerifiedUser
        "health" -> Icons.Default.HealthAndSafety
        else -> Icons.Default.TipsAndUpdates
    }
    val (displayTitle, displayDescription) = when (recommendation.id) {
        GetRecommendationsUseCase.REC_HEALTH_DIABETES_ID ->
            stringResource(R.string.health_tip_diabetes_title) to
                stringResource(R.string.health_tip_diabetes_desc)
        GetRecommendationsUseCase.REC_HEALTH_HYPERTENSION_ID ->
            stringResource(R.string.health_tip_hypertension_title) to
                stringResource(R.string.health_tip_hypertension_desc)
        GetRecommendationsUseCase.REC_HEALTH_CHOLESTEROL_ID ->
            stringResource(R.string.health_tip_cholesterol_title) to
                stringResource(R.string.health_tip_cholesterol_desc)
        else -> recommendation.title to recommendation.description
    }
    val categoryLabel = when (recommendation.category.uppercase()) {
        "MACROS" -> stringResource(R.string.tip_category_macros)
        "CALORIES" -> stringResource(R.string.tip_category_calories)
        "HYDRATATION" -> stringResource(R.string.tip_category_hydration)
        "SANTÉ" -> stringResource(R.string.tip_category_health)
        else -> recommendation.category
    }
    val statusLabel = stringResource(
        if (recommendation.isPositive) R.string.tip_status_good else R.string.tip_status_attention
    )
    val statusTint = if (recommendation.isPositive) accentColor else WarningAmber

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (expanded) 0.45f else 0.26f)),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(iconContainerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = thematicIcon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = categoryLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = statusTint.copy(alpha = if (isDark) 0.22f else 0.12f)
                        ) {
                            Text(
                                text = statusLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = statusTint,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = accentColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = displayDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            if (expanded && !actionLabel.isNullOrBlank() && onActionClick != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onActionClick,
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = actionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Encart d'équilibre quotidien utilisé dans le Journal alimentaire,
 * affichant la zone cible 85-115 % et un raccourci vers la recommandation du jour.
 */
@Composable
fun DiaryBalanceCard(
    consumedCalories: Double,
    goalCalories: Int,
    recommendation: Recommendation?,
    modifier: Modifier = Modifier
) {
    val safeGoal = goalCalories.coerceAtLeast(1)
    val ratio = (consumedCalories / safeGoal).toFloat().coerceAtLeast(0f)
    val pct = (ratio * 100f).roundToInt()
    val inTargetZone = pct in 85..115 && consumedCalories > 0
    val isOver = pct > 115

    val statusColor = when {
        isOver -> AlertRed
        inTargetZone -> PrimaryGreen
        else -> WarningAmber
    }
    val statusText = when {
        inTargetZone -> stringResource(R.string.diary_balance_in_zone)
        isOver -> stringResource(R.string.diary_balance_over, pct)
        else -> stringResource(R.string.diary_balance_building, pct)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "diary_balance_progress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.diary_balance_title),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                color = statusColor,
                trackColor = statusColor.copy(alpha = 0.15f)
            )

            if (recommendation != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TipsAndUpdates,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${recommendation.title} — ${recommendation.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
