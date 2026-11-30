package com.example.nutriscan.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Applies an animated linear-gradient shimmer effect that adapts to light/dark themes
 * and reverses sweep direction in RTL layouts.
 */
fun Modifier.shimmerEffect(): Modifier = composed {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var size by remember { mutableStateOf(IntSize.Zero) }
    val transition = rememberInfiniteTransition(label = "nutriscan_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing)
        ),
        label = "shimmer_progress"
    )

    val baseColor = if (isDark) Color(0xFF1B2E25) else Color(0xFFE3EAE6)
    val highlightColor = if (isDark) Color(0xFF2B4639) else Color(0xFFF3F7F5)
    val shimmerColors = listOf(baseColor, highlightColor, baseColor)

    val width = maxOf(size.width.toFloat(), 1f)
    val height = maxOf(size.height.toFloat(), 1f)
    val startX = if (isRtl) {
        (2.5f - 3f * progress) * width
    } else {
        (-1.5f + 3f * progress) * width
    }
    val endX = if (isRtl) startX - width else startX + width

    this
        .onGloballyPositioned { size = it.size }
        .background(
            brush = Brush.linearGradient(
                colors = shimmerColors,
                start = Offset(startX, 0f),
                end = Offset(endX, height)
            )
        )
}

/**
 * Returns a subtle card container color matching NutriScan light and dark surfaces.
 */
@Composable
private fun skeletonCardColor(): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return if (isDark) Color(0xFF14241D) else MaterialTheme.colorScheme.surface
}

/**
 * Stateless rectangular shimmer placeholder block with customizable corner radius or shape.
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    shape: Shape = RoundedCornerShape(cornerRadius)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .shimmerEffect()
    )
}

/**
 * Stateless circular shimmer placeholder matching avatars, rings, and icon badges.
 */
@Composable
fun SkeletonCircle(
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .shimmerEffect()
    )
}

/**
 * Stateless shimmer placeholder mirroring [ProductCard] geometry for search and scan history lists.
 */
@Composable
fun ProductCardSkeleton(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = skeletonCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonBox(
                modifier = Modifier.size(72.dp),
                cornerRadius = 12.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp),
                    cornerRadius = 8.dp
                )
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(13.dp),
                    cornerRadius = 7.dp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkeletonBox(
                        modifier = Modifier
                            .width(56.dp)
                            .height(20.dp),
                        cornerRadius = 10.dp
                    )
                    SkeletonBox(
                        modifier = Modifier
                            .width(72.dp)
                            .height(20.dp),
                        cornerRadius = 10.dp
                    )
                }
            }
        }
    }
}

/**
 * Stateless shimmer placeholder mirroring a NutriScan meal card with header and food rows.
 */
@Composable
fun MealCardSkeleton(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = skeletonCardColor()),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkeletonCircle(size = 34.dp)
                    SkeletonBox(
                        modifier = Modifier
                            .width(110.dp)
                            .height(16.dp),
                        cornerRadius = 8.dp
                    )
                }
                SkeletonBox(
                    modifier = Modifier
                        .width(64.dp)
                        .height(22.dp),
                    cornerRadius = 11.dp
                )
            }
            repeat(2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SkeletonBox(
                            modifier = Modifier
                                .width(150.dp)
                                .height(14.dp),
                            cornerRadius = 7.dp
                        )
                        SkeletonBox(
                            modifier = Modifier
                                .width(90.dp)
                                .height(11.dp),
                            cornerRadius = 6.dp
                        )
                    }
                    SkeletonBox(
                        modifier = Modifier
                            .width(48.dp)
                            .height(14.dp),
                        cornerRadius = 7.dp
                    )
                }
            }
        }
    }
}

/**
 * Stateless shimmer placeholder reproducing the silhouette of [HomeScreen] during initial loading.
 */
@Composable
fun HomeDashboardSkeleton(
    modifier: Modifier = Modifier
) {
    val cardColor = skeletonCardColor()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header: greeting lines + date pill + search circle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBox(
                    modifier = Modifier
                        .width(160.dp)
                        .height(22.dp),
                    cornerRadius = 10.dp
                )
                SkeletonBox(
                    modifier = Modifier
                        .width(115.dp)
                        .height(14.dp),
                    cornerRadius = 7.dp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(86.dp)
                        .height(34.dp),
                    cornerRadius = 17.dp
                )
                SkeletonCircle(size = 40.dp)
            }
        }

        // Quick scan / AI photo banner
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp),
            cornerRadius = 22.dp
        )

        // Weekly streak row
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(7) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SkeletonBox(
                            modifier = Modifier
                                .width(18.dp)
                                .height(10.dp),
                            cornerRadius = 5.dp
                        )
                        SkeletonCircle(size = 28.dp)
                    }
                }
            }
        }

        // Calorie ring + macro bars dashboard card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                SkeletonCircle(size = 148.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    repeat(3) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SkeletonBox(
                                    modifier = Modifier
                                        .width(58.dp)
                                        .height(12.dp),
                                    cornerRadius = 6.dp
                                )
                                SkeletonBox(
                                    modifier = Modifier
                                        .width(42.dp)
                                        .height(12.dp),
                                    cornerRadius = 6.dp
                                )
                            }
                            SkeletonBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp),
                                cornerRadius = 5.dp
                            )
                        }
                    }
                }
            }
        }

        // Hydration card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBox(
                        modifier = Modifier
                            .width(120.dp)
                            .height(16.dp),
                        cornerRadius = 8.dp
                    )
                    SkeletonBox(
                        modifier = Modifier
                            .width(68.dp)
                            .height(16.dp),
                        cornerRadius = 8.dp
                    )
                }
                SkeletonBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    cornerRadius = 6.dp
                )
            }
        }

        // Today's meals placeholders
        SkeletonBox(
            modifier = Modifier
                .width(140.dp)
                .height(18.dp),
            cornerRadius = 8.dp
        )
        MealCardSkeleton()
        MealCardSkeleton()
    }
}

/**
 * Stateless shimmer placeholder mirroring [DiaryScreen] date selector, calorie summary, and meals.
 */
@Composable
fun DiarySkeleton(
    modifier: Modifier = Modifier
) {
    val cardColor = skeletonCardColor()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Date selector card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonCircle(size = 32.dp)
                SkeletonBox(
                    modifier = Modifier
                        .width(140.dp)
                        .height(18.dp),
                    cornerRadius = 9.dp
                )
                SkeletonCircle(size = 32.dp)
            }
        }

        // Daily calories summary card
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            cornerRadius = 22.dp
        )

        // Macro balance card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(150.dp)
                        .height(16.dp),
                    cornerRadius = 8.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(3) {
                        SkeletonBox(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp),
                            cornerRadius = 14.dp
                        )
                    }
                }
            }
        }

        repeat(3) {
            MealCardSkeleton()
        }
    }
}

/**
 * Stateless shimmer placeholder mirroring [ProductResultScreen] hero card, scores, and nutrition rows.
 */
@Composable
fun ProductDetailSkeleton(
    modifier: Modifier = Modifier
) {
    val cardColor = skeletonCardColor()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Product header card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SkeletonBox(
                        modifier = Modifier.size(90.dp),
                        cornerRadius = 16.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonBox(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(18.dp),
                            cornerRadius = 9.dp
                        )
                        SkeletonBox(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(14.dp),
                            cornerRadius = 7.dp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SkeletonBox(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(22.dp),
                                cornerRadius = 11.dp
                            )
                            SkeletonBox(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(22.dp),
                                cornerRadius = 11.dp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBox(
                        modifier = Modifier
                            .width(120.dp)
                            .height(14.dp),
                        cornerRadius = 7.dp
                    )
                    SkeletonCircle(size = 56.dp)
                }
            }
        }

        // Nutrition table card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(175.dp)
                        .height(18.dp),
                    cornerRadius = 9.dp
                )
                repeat(5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SkeletonCircle(size = 24.dp)
                            SkeletonBox(
                                modifier = Modifier
                                    .width(110.dp)
                                    .height(14.dp),
                                cornerRadius = 7.dp
                            )
                        }
                        SkeletonBox(
                            modifier = Modifier
                                .width(56.dp)
                                .height(14.dp),
                            cornerRadius = 7.dp
                        )
                    }
                }
            }
        }

        // Add to diary action placeholder
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            cornerRadius = 16.dp
        )
    }
}

/**
 * Stateless shimmer placeholder mirroring [StatisticsScreen] KPI row, 7-day chart, and macro pills.
 */
@Composable
fun StatisticsSkeleton(
    modifier: Modifier = Modifier
) {
    val cardColor = skeletonCardColor()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 3 KPI metric cards row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(3) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkeletonCircle(size = 26.dp)
                        SkeletonBox(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(18.dp),
                            cornerRadius = 8.dp
                        )
                        SkeletonBox(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(12.dp),
                            cornerRadius = 6.dp
                        )
                    }
                }
            }
        }

        // 7-day bar chart card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(170.dp)
                        .height(18.dp),
                    cornerRadius = 9.dp
                )
                val barHeights = listOf(88.dp, 114.dp, 72.dp, 126.dp, 96.dp, 108.dp, 82.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    barHeights.forEach { barHeight ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SkeletonBox(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(barHeight),
                                cornerRadius = 8.dp
                            )
                            SkeletonBox(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(10.dp),
                                cornerRadius = 5.dp
                            )
                        }
                    }
                }
            }
        }

        // Activity / steps card
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            cornerRadius = 20.dp
        )

        // Average macros card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SkeletonBox(
                    modifier = Modifier
                        .width(145.dp)
                        .height(16.dp),
                    cornerRadius = 8.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(3) {
                        SkeletonBox(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp),
                            cornerRadius = 14.dp
                        )
                    }
                }
            }
        }
    }
}
