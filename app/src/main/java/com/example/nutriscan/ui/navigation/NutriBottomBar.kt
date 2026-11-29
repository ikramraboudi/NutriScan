package com.example.nutriscan.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.ui.theme.AccentLime
import com.example.nutriscan.ui.theme.PrimaryContainerDark
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.SurfaceDark

/**
 * Barre de navigation flottante à 5 onglets :
 * - Pilule décollée du bas avec ombre douce.
 * - L'onglet central Scanner reste toujours mis en valeur par un médaillon plus grand (60dp)
 *   en dégradé émeraude -> lime avec icône blanche contrastée.
 * - L'onglet standard sélectionné s'élève dans un médaillon circulaire vert doux avec point indicateur.
 */
@Composable
fun NutriBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val barBackground = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val barBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE3ECE7)
    val medallionBg = if (isDark) PrimaryContainerDark else PrimaryLightContainer
    val centerRingColor = if (isDark) SurfaceDark else Color.White
    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Conteneur pilule flottant décollé du bas
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(32.dp),
            color = barBackground,
            border = BorderStroke(1.dp, barBorder),
            shadowElevation = 12.dp,
            tonalElevation = 2.dp
        ) {}

        // Rangée non clippée permettant aux médaillons surélevés de dépasser proprement vers le haut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            NavigationItems.items.forEach { item ->
                val isSelected = currentRoute == item.route
                val itemTitle = stringResource(item.titleRes)
                val interactionSource = remember { MutableInteractionSource() }

                if (item.isCenterAction) {
                    val centerOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-24).dp else (-20).dp,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 360f),
                        label = "center_nav_offset"
                    )
                    val centerSize by animateDpAsState(
                        targetValue = if (isSelected) 62.dp else 58.dp,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 360f),
                        label = "center_nav_size"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { onNavigate(item.route) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = centerOffsetY)
                                .size(centerSize),
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(2.5.dp, centerRingColor),
                            shadowElevation = 10.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(PrimaryGreen, AccentLime)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.selectedIcon,
                                    contentDescription = itemTitle,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp, start = 2.dp, end = 2.dp)
                        ) {
                            Text(
                                text = itemTitle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryGreen else Color.Transparent)
                            )
                        }
                    }
                } else {
                    val medallionOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-15).dp else 9.dp,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 360f),
                        label = "nav_offset"
                    )
                    val medallionSize by animateDpAsState(
                        targetValue = if (isSelected) 52.dp else 28.dp,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 360f),
                        label = "nav_size"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) PrimaryGreen else inactiveTint,
                        label = "nav_label_color"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) { onNavigate(item.route) },
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = medallionOffsetY)
                                .size(medallionSize),
                            shape = CircleShape,
                            color = if (isSelected) medallionBg else Color.Transparent,
                            border = if (isSelected) {
                                BorderStroke(1.5.dp, PrimaryGreen.copy(alpha = 0.45f))
                            } else null,
                            shadowElevation = if (isSelected) 6.dp else 0.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = itemTitle,
                                    tint = if (isSelected) PrimaryGreen else inactiveTint,
                                    modifier = Modifier.size(if (isSelected) 24.dp else 22.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp, start = 2.dp, end = 2.dp)
                        ) {
                            Text(
                                text = itemTitle,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryGreen else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}
