package com.example.nutriscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.WarningAmber
import kotlin.math.roundToInt

/**
 * Chip indiquant l'indice de confiance de la reconnaissance visuelle par IA.
 */
@Composable
fun ConfidenceChip(
    confidence: Double,
    modifier: Modifier = Modifier
) {
    val percentage = (confidence * 100).roundToInt().coerceIn(0, 100)
    val (color, text) = when {
        percentage >= 80 -> PrimaryGreen to stringResource(R.string.confidence_sure, percentage)
        percentage >= 50 -> WarningAmber to stringResource(R.string.confidence_medium, percentage)
        else -> AlertRed to stringResource(R.string.confidence_uncertain, percentage)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            fontSize = 11.sp,
            color = color
        )
    }
}
