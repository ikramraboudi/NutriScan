package com.example.nutriscan.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Barre verticale en forme de pilule hachurée inspirée de la maquette de référence,
 * conservant la couleur exacte de chaque macronutriment et animant le remplissage depuis le bas.
 */
@Composable
fun HatchedMacroPill(
    name: String,
    currentGrams: Double,
    goalGrams: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val rawFraction = if (goalGrams > 0) (currentGrams / goalGrams).toFloat().coerceIn(0f, 1f) else 0f
    val percentage = if (goalGrams > 0) ((currentGrams / goalGrams) * 100.0).roundToInt().coerceAtLeast(0) else 0

    // Hauteur visuelle minimale douce lorsque la valeur est > 0 pour conserver l'aspect pilule arrondie
    val visualTarget = when {
        rawFraction <= 0f -> 0f
        rawFraction < 0.24f -> 0.24f
        else -> rawFraction
    }
    val animatedFraction by animateFloatAsState(
        targetValue = visualTarget,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "hatched_pill_fraction"
    )

    val trackBg = if (isDark) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    } else {
        Color(0xFFF6F4EE)
    }
    val hatchColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color(0xFFDAD4C8)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(68.dp)
                .height(176.dp)
                .clip(RoundedCornerShape(50))
                .background(trackBg),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Hachures diagonales en arrière-plan de la pilule
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spacing = 8.dp.toPx()
                val strokeWidth = 1.1.dp.toPx()
                var startX = -size.height
                while (startX < size.width + size.height) {
                    drawLine(
                        color = hatchColor,
                        start = Offset(startX, size.height),
                        end = Offset(startX + size.height, 0f),
                        strokeWidth = strokeWidth
                    )
                    startX += spacing
                }
            }

            // Remplissage coloré animé en pilule depuis le bas
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .fillMaxHeight(animatedFraction)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                )
            }

            // Pourcentage lisible à l'intérieur du bas de la pilule
            Text(
                text = "$percentage%",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (animatedFraction >= 0.20f) Color.White else color,
                modifier = Modifier.padding(bottom = 18.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Text(
            text = "${currentGrams.roundToInt()} / ${goalGrams}g",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}
