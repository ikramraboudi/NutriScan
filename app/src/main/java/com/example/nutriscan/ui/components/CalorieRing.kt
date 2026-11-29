package com.example.nutriscan.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import kotlin.math.roundToInt

/**
 * Anneau circulaire de progression calorique avec animation fluide et texte centralisé.
 */
@Composable
fun CalorieRing(
    consumedCalories: Double,
    goalCalories: Int,
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    strokeWidth: Dp = 14.dp
) {
    val progress = if (goalCalories > 0) {
        (consumedCalories / goalCalories).toFloat().coerceIn(0f, 1f)
    } else 0f

    val isOverGoal = consumedCalories > goalCalories && goalCalories > 0
    val ringColor = if (isOverGoal) AlertRed else PrimaryGreen
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "calorie_progress"
    )

    val remainingCalories = (goalCalories - consumedCalories).roundToInt().coerceAtLeast(0)
    val overCalories = (consumedCalories - goalCalories).roundToInt().coerceAtLeast(0)
    val animatedDisplayValue by animateIntAsState(
        targetValue = if (isOverGoal) overCalories else remainingCalories,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "calorie_number"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)

            // Piste d'arrière-plan
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )

            // Arc de progression animé
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = stroke
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isOverGoal) "+$animatedDisplayValue" else "$animatedDisplayValue",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp
                ),
                color = if (isOverGoal) AlertRed else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (isOverGoal) stringResource(R.string.kcal_over) else stringResource(R.string.kcal_left),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.out_of_kcal, goalCalories),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
