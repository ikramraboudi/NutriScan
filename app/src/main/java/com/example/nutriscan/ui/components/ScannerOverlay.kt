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
            val strokeWidth = 4.dp.toPx()
            val cornerLength = 32.dp.toPx()
            drawRoundedCornerBrackets(
                left = left,
                top = top,
                boxWidth = boxSize,
                boxHeight = boxSize,
                cornerRadius = cornerRadius,
                cornerLength = cornerLength,
                strokeWidth = strokeWidth,
                color = PrimaryGreen
            )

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

/**
 * Dessine les 4 repères d'angles arrondis réutilisés sur les écrans de scan caméra et d'analyse IA.
 */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundedCornerBrackets(
    left: Float,
    top: Float,
    boxWidth: Float,
    boxHeight: Float,
    cornerRadius: Float,
    cornerLength: Float,
    strokeWidth: Float,
    color: Color
) {
    val right = left + boxWidth
    val bottom = top + boxHeight
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)

    val cornersPath = Path().apply {
        // Coin haut-gauche
        moveTo(left, top + cornerLength)
        lineTo(left, top + cornerRadius)
        quadraticTo(left, top, left + cornerRadius, top)
        lineTo(left + cornerLength, top)

        // Coin haut-droit
        moveTo(right - cornerLength, top)
        lineTo(right - cornerRadius, top)
        quadraticTo(right, top, right, top + cornerRadius)
        lineTo(right, top + cornerLength)

        // Coin bas-gauche
        moveTo(left, bottom - cornerLength)
        lineTo(left, bottom - cornerRadius)
        quadraticTo(left, bottom, left + cornerRadius, bottom)
        lineTo(left + cornerLength, bottom)

        // Coin bas-droit
        moveTo(right - cornerLength, bottom)
        lineTo(right - cornerRadius, bottom)
        quadraticTo(right, bottom, right, bottom - cornerRadius)
        lineTo(right, bottom - cornerLength)
    }

    drawPath(path = cornersPath, color = color, style = stroke)
}
