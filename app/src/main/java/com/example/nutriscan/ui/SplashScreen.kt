package com.example.nutriscan.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.ui.theme.AccentLime
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryContainerDark
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber

/**
 * Écran d'accueil/splash stateless inspiré de la maquette de référence,
 * adapté aux couleurs vertes de NutriScan (clair/sombre) et au support LTR/RTL.
 */
@Composable
fun SplashScreen(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val screenBg = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFFAFAFA)

    Surface(
        modifier = modifier.fillMaxSize(),
        color = screenBg
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // En-tête : logo NutriScan à gauche + indicateurs visuels à droite
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(PrimaryGreen, AccentLime)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Petits indicateurs visuels en haut à droite
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(AccentLime)
                        )
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                        )
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f))
                        )
                    }
                }

                // Grand titre typographique moderne avec pastille verte en ligne
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.splash_title_line1),
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.splash_title_pre_badge),
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(AccentLime, PrimaryGreen)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.splash_title_highlight),
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.splash_title_line3),
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Visuel central d'aliments sains avec bulles caloriques et lignes de liaison
                HealthyFoodsArtworkSection(
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }

            // Barre d'action pilule en bas (« Commencer » / « Get Started » / « ابدأ »)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onGetStarted),
                shape = CircleShape,
                color = if (isDark) MaterialTheme.colorScheme.surface else Color.White,
                border = BorderStroke(
                    1.dp,
                    if (isDark) Color.White.copy(alpha = 0.1f) else Color(0xFFE4EBE7)
                ),
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Bouton circulaire vert lime avec icône >>
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(AccentLime, PrimaryGreen)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((-10).dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.splash_get_started),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Cercle coche à droite
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) PrimaryContainerDark else PrimaryLightContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Illustration vectorielle animée d'aliments sains avec bulles caloriques flottantes. */
@Composable
private fun HealthyFoodsArtworkSection(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble_float"
    )

    val lineColor = if (isDark) {
        Color.White.copy(alpha = 0.28f)
    } else {
        Color(0xFF9FB0A7)
    }

    BoxWithConstraints(modifier = modifier) {
        val w = maxWidth
        val h = maxHeight

        // Dessin vectoriel net d'aliments frais + lignes de connexion et points d'ancrage
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cw = size.width
            val ch = size.height
            val isRtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
            // Retourne l'abscisse en miroir si la langue arabe (RTL) est active
            fun xAt(fraction: Float): Float = if (isRtl) cw * (1f - fraction) else cw * fraction

            // Halo vert doux en arrière-plan
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PrimaryGreen.copy(alpha = if (isDark) 0.22f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cw * 0.5f, ch * 0.72f),
                    radius = cw * 0.52f
                ),
                radius = cw * 0.52f,
                center = Offset(cw * 0.5f, ch * 0.72f)
            )

            // Feuilles d'épinard / basilic flottantes en haut à droite
            rotate(degrees = -18f, pivot = Offset(xAt(0.70f), ch * 0.16f)) {
                val leaf1 = Path().apply {
                    moveTo(xAt(0.70f), ch * 0.26f)
                    quadraticTo(xAt(0.60f), ch * 0.15f, xAt(0.68f), ch * 0.04f)
                    quadraticTo(xAt(0.78f), ch * 0.14f, xAt(0.70f), ch * 0.26f)
                }
                drawPath(leaf1, color = AccentLime.copy(alpha = 0.88f))
                drawLine(
                    color = PrimaryDarkGreen.copy(alpha = 0.45f),
                    start = Offset(xAt(0.69f), ch * 0.07f),
                    end = Offset(xAt(0.71f), ch * 0.29f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            rotate(degrees = 14f, pivot = Offset(xAt(0.88f), ch * 0.24f)) {
                val leaf2 = Path().apply {
                    moveTo(xAt(0.87f), ch * 0.34f)
                    quadraticTo(xAt(0.79f), ch * 0.22f, xAt(0.87f), ch * 0.11f)
                    quadraticTo(xAt(0.96f), ch * 0.22f, xAt(0.87f), ch * 0.34f)
                }
                drawPath(leaf2, color = PrimaryGreen.copy(alpha = 0.92f))
                drawLine(
                    color = Color.White.copy(alpha = 0.3f),
                    start = Offset(xAt(0.87f), ch * 0.14f),
                    end = Offset(xAt(0.86f), ch * 0.36f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Ensemble frais en bas : laitue, concombre, poivron rouge/jaune, brocoli & carottes
            drawCircle(color = Color(0xFF2E7D32), radius = cw * 0.16f, center = Offset(xAt(0.19f), ch * 0.68f))
            drawCircle(color = Color(0xFF43A047), radius = cw * 0.13f, center = Offset(xAt(0.11f), ch * 0.79f))
            drawCircle(color = AccentLime.copy(alpha = 0.85f), radius = cw * 0.11f, center = Offset(xAt(0.27f), ch * 0.72f))

            drawCircle(color = Color(0xFFF3EFE6), radius = cw * 0.12f, center = Offset(xAt(0.41f), ch * 0.69f))

            rotate(degrees = 32f, pivot = Offset(xAt(0.72f), ch * 0.70f)) {
                drawRoundRect(
                    color = PrimaryDarkGreen,
                    topLeft = Offset(cw * 0.47f, ch * 0.64f),
                    size = Size(cw * 0.48f, ch * 0.12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(60f, 60f)
                )
                drawRoundRect(
                    color = PrimaryGreen,
                    topLeft = Offset(cw * 0.50f, ch * 0.66f),
                    size = Size(cw * 0.42f, ch * 0.05f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(30f, 30f)
                )
            }

            drawCircle(color = AlertRed, radius = cw * 0.12f, center = Offset(xAt(0.32f), ch * 0.82f))
            drawCircle(color = Color(0xFFEF5350), radius = cw * 0.08f, center = Offset(xAt(0.41f), ch * 0.81f))
            drawCircle(color = WarningAmber, radius = cw * 0.095f, center = Offset(xAt(0.57f), ch * 0.82f))
            drawCircle(color = MacroProtein, radius = cw * 0.075f, center = Offset(xAt(0.72f), ch * 0.87f))
            drawCircle(color = MacroProtein.copy(alpha = 0.88f), radius = cw * 0.065f, center = Offset(xAt(0.84f), ch * 0.88f))
            drawCircle(color = Color(0xFF558B2F), radius = cw * 0.09f, center = Offset(xAt(0.35f), ch * 0.92f))

            val strokePx = 1.4.dp.toPx()

            // 1. Bulle 504 kcal -> Poivron rouge
            val bubble1Bottom = Offset(xAt(0.27f), ch * 0.35f)
            val knee1 = Offset(xAt(0.18f), ch * 0.55f)
            val target1 = Offset(xAt(0.28f), ch * 0.80f)
            drawLine(lineColor, bubble1Bottom, knee1, strokePx)
            drawLine(lineColor, knee1, target1, strokePx)
            drawAnchorNode(bubble1Bottom, PrimaryGreen)
            drawAnchorNode(target1, Color.White, haloColor = AlertRed.copy(alpha = 0.45f))

            // 2. Bulle 132 kcal -> Légumes centraux
            val bubble2Bottom = Offset(xAt(0.48f), ch * 0.24f)
            val knee2 = Offset(xAt(0.44f), ch * 0.46f)
            val target2 = Offset(xAt(0.56f), ch * 0.69f)
            drawLine(lineColor, bubble2Bottom, knee2, strokePx)
            drawLine(lineColor, knee2, target2, strokePx)
            drawAnchorNode(bubble2Bottom, PrimaryGreen)
            drawAnchorNode(knee2, Color.Gray.copy(alpha = 0.65f))
            drawAnchorNode(target2, Color.White, haloColor = PrimaryGreen.copy(alpha = 0.45f))

            // 3. Bulle 320 kcal -> Poivron jaune / carottes
            val bubble3Bottom = Offset(xAt(0.78f), ch * 0.43f)
            val knee3 = Offset(xAt(0.78f), ch * 0.65f)
            val target3 = Offset(xAt(0.54f), ch * 0.84f)
            drawLine(lineColor, bubble3Bottom, knee3, strokePx)
            drawLine(lineColor, knee3, target3, strokePx)
            drawAnchorNode(bubble3Bottom, PrimaryGreen)
            drawAnchorNode(knee3, Color.Gray.copy(alpha = 0.65f))
            drawAnchorNode(target3, Color.White, haloColor = WarningAmber.copy(alpha = 0.45f))
        }

        // Bulles caloriques flottantes animées (504 kcal, 132 kcal, 320 kcal)
        CalorieFloatingPill(
            text = "132 kcal",
            isDark = isDark,
            offsetX = w * 0.36f,
            offsetY = (h * 0.14f) + floatOffset.dp
        )
        CalorieFloatingPill(
            text = "504 kcal",
            isDark = isDark,
            offsetX = w * 0.14f,
            offsetY = (h * 0.26f) - (floatOffset * 0.8f).dp
        )
        CalorieFloatingPill(
            text = "320 kcal",
            isDark = isDark,
            offsetX = w * 0.65f,
            offsetY = (h * 0.34f) + (floatOffset * 0.9f).dp
        )
    }
}

/** Dessine un point d'ancrage et son halo optionnel au bout d'un trait de liaison. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAnchorNode(
    center: Offset,
    dotColor: Color,
    haloColor: Color = Color.Transparent
) {
    if (haloColor != Color.Transparent) {
        drawCircle(color = haloColor, radius = 14.dp.toPx(), center = center)
    }
    drawCircle(color = dotColor, radius = 4.dp.toPx(), center = center)
}

/** Pastille flottante affichant une estimation calorique sur l'illustration d'accueil. */
@Composable
private fun CalorieFloatingPill(
    text: String,
    isDark: Boolean,
    offsetX: Dp,
    offsetY: Dp
) {
    Surface(
        modifier = Modifier.offset(x = offsetX, y = offsetY),
        shape = CircleShape,
        color = if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF3F6F4),
        border = BorderStroke(
            1.dp,
            if (isDark) PrimaryGreen.copy(alpha = 0.35f) else Color(0xFFE1E8E4)
        ),
        shadowElevation = 4.dp
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}
