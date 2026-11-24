package com.example.nutriscan.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutriscan.ui.theme.PrimaryGreen

/**
 * Viseur semi-transparent animé superposé à l'aperçu CameraX pour le scan de code-barres.
 */
@Composable
fun ScannerOverlay(
    modifier: Modifier = Modifier,
    instructionText: String = "Placez le code-barres dans le cadre"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "laser_sweep")
    val laserFraction by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_fraction"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val boxSize = canvasWidth * 0.72f
            val left = (canvasWidth - boxSize) / 2f
            val top = (canvasHeight - boxSize) / 2.3f
            val cornerRadius = 24.dp.toPx()

            // 1. Fond sombre translucide avec découpe transparente
            val backgroundPath = Path().apply {
                addRect(Rect(0f, 0f, canvasWidth, canvasHeight))
            }
            val cutoutPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(left, top, left + boxSize, top + boxSize),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
                    )
                )
            }

            // Dessin du masque d'assombrissement
            drawPath(
                path = backgroundPath,
                color = Color.Black.copy(alpha = 0.55f)
            )
            // Découpage du viseur
            drawPath(
                path = cutoutPath,
                color = Color.Transparent,
                blendMode = BlendMode.Clear
            )

            // 2. Coins en surbrillance (vert émeraude)
            val strokeWidth = 5.dp.toPx()
            val cornerLength = 32.dp.toPx()
            val cornerStroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

            // Coin haut-gauche
            drawLine(PrimaryGreen, Offset(left, top + cornerLength), Offset(left, top + cornerRadius), strokeWidth)
            drawLine(PrimaryGreen, Offset(left + cornerRadius, top), Offset(left + cornerLength, top), strokeWidth)

            // Coin haut-droit
            drawLine(PrimaryGreen, Offset(left + boxSize - cornerLength, top), Offset(left + boxSize - cornerRadius, top), strokeWidth)
            drawLine(PrimaryGreen, Offset(left + boxSize, top + cornerRadius), Offset(left + boxSize, top + cornerLength), strokeWidth)

            // Coin bas-gauche
            drawLine(PrimaryGreen, Offset(left, top + boxSize - cornerLength), Offset(left, top + boxSize - cornerRadius), strokeWidth)
            drawLine(PrimaryGreen, Offset(left + cornerRadius, top + boxSize), Offset(left + cornerLength, top + boxSize), strokeWidth)

            // Coin bas-droit
            drawLine(PrimaryGreen, Offset(left + boxSize - cornerLength, top + boxSize), Offset(left + boxSize - cornerRadius, top + boxSize), strokeWidth)
            drawLine(PrimaryGreen, Offset(left + boxSize, top + boxSize - cornerLength), Offset(left + boxSize, top + boxSize - cornerRadius), strokeWidth)

            // 3. Faisceau laser animé balayant le viseur
            val laserY = top + (boxSize * laserFraction)
            drawLine(
                color = PrimaryGreen.copy(alpha = 0.85f),
                start = Offset(left + 16.dp.toPx(), laserY),
                end = Offset(left + boxSize - 16.dp.toPx(), laserY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Texte d'instruction sous le viseur
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        ) {
            Text(
                text = instructionText,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Color.White
            )
        }
    }
}
