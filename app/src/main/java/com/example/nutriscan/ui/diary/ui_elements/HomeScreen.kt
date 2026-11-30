package com.example.nutriscan.ui.diary.ui_elements

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.ui.components.CalorieRing
import com.example.nutriscan.ui.components.HomeDashboardSkeleton
import com.example.nutriscan.ui.components.MacroBar
import com.example.nutriscan.ui.components.MealCard
import com.example.nutriscan.ui.components.NutritionAdviceCard
import com.example.nutriscan.ui.components.StreakWeekRow
import com.example.nutriscan.ui.diary.state_holder.DiaryState
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryContainerDark
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran d'accueil principal (Dashboard) : ambiance claire et lumineuse,
 * jauges/compteurs animés, hydratation interactive visuelle, cartes-conseils dépliables
 * et accès direct aux repas du jour et aux actions de scan.
 */
@Composable
fun HomeScreen(
    state: DiaryState,
    onDeleteMeal: (Long) -> Unit,
    onNavigateToScan: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToDiary: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToMealScan: () -> Unit = {},
    onAddWaterMl: (Int) -> Unit = {},
    onEditMeal: ((MealEntry) -> Unit)? = null
) {
    val summary = state.dailySummary
    if (state.isLoading && summary == null) {
        HomeDashboardSkeleton(modifier = modifier)
        return
    }
    val scrollState = rememberScrollState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val formattedDate = remember(Locale.getDefault()) {
        val sdf = SimpleDateFormat("EEEE d MMMM", Locale.getDefault())
        sdf.format(Date()).replaceFirstChar { it.uppercase() }
    }

    val cleanName = state.userName.trim()
    val greetingTitle = if (cleanName.isBlank() || cleanName == "Utilisateur NutriScan") {
        stringResource(R.string.greeting_default)
    } else {
        stringResource(R.string.greeting_named, cleanName)
    }

    val consumedCalories = (summary?.totalCalories ?: 0.0).roundToInt()
    val animatedConsumedCalories by animateIntAsState(
        targetValue = consumedCalories,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "home_consumed_kcal"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // En-tête : Salutations, pilule date et recherche rapide
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greetingTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isDark) PrimaryContainerDark else PrimaryLightContainer
                ) {
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                shadowElevation = 2.dp
            ) {
                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.size(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = PrimaryGreen
                    )
                }
            }
        }

        // Bannière d'action rapide Scan & Photo IA avec dégradé NutriScan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PrimaryGreen, PrimaryDarkGreen)
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.quick_add_meal_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.quick_add_meal_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onNavigateToScan,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_barcode),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryDarkGreen
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToMealScan,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_photo_ai),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Suivi de série de jours (Streak)
        StreakWeekRow(
            streakDays = state.streakDays,
            days = state.weeklyDays
        )

        // Tableau de bord calorique et macronutriments
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.16f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.daily_summary_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = PrimaryGreen.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = stringResource(R.string.home_consumed_badge, animatedConsumedCalories),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CalorieRing(
                        consumedCalories = summary?.totalCalories ?: 0.0,
                        goalCalories = summary?.goalCalories ?: 2000,
                        size = 148.dp,
                        strokeWidth = 12.dp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MacroBar(
                            name = stringResource(R.string.protein),
                            currentGrams = summary?.totalProteins ?: 0.0,
                            goalGrams = summary?.goalProteins ?: 130,
                            color = MacroProtein
                        )
                        MacroBar(
                            name = stringResource(R.string.carbs),
                            currentGrams = summary?.totalCarbs ?: 0.0,
                            goalGrams = summary?.goalCarbs ?: 220,
                            color = MacroCarbs
                        )
                        MacroBar(
                            name = stringResource(R.string.fat),
                            currentGrams = summary?.totalFat ?: 0.0,
                            goalGrams = summary?.goalFat ?: 65,
                            color = MacroFat
                        )
                    }
                }
            }
        }

        // Hydratation interactive visuelle
        InteractiveHydrationCard(
            waterMl = state.waterMl,
            waterGoalMl = state.waterGoalMl,
            onAddWaterMl = onAddWaterMl
        )

        // Conseils personnalisés sous forme de cartes visuelles interactives
        if (state.recommendations.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.daily_tips_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                state.recommendations.forEachIndexed { index, rec ->
                    val (actionLabel, actionHandler) = when (rec.category.uppercase()) {
                        "HYDRATATION" -> stringResource(R.string.tip_action_add_water) to { onAddWaterMl(250) }
                        "MACROS" -> stringResource(R.string.tip_action_explore_foods) to onNavigateToSearch
                        "CALORIES" -> stringResource(R.string.see_diary) to onNavigateToDiary
                        else -> null to null
                    }
                    NutritionAdviceCard(
                        recommendation = rec,
                        colorIndex = index,
                        initiallyExpanded = index == 0 || rec.id.startsWith("rec_health_"),
                        actionLabel = actionLabel,
                        onActionClick = actionHandler
                    )
                }
            }
        }

        // Derniers repas de la journée
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.today_meals_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    onClick = onNavigateToDiary,
                    shape = CircleShape,
                    color = PrimaryGreen.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.see_diary),
                            fontSize = 12.sp,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            val entries = summary?.entries ?: emptyList()
            if (entries.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToScan),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) PrimaryContainerDark else PrimaryLightContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.no_meals_today),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isDark) Color.White else PrimaryDarkGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.no_meals_today_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) Color.White.copy(alpha = 0.8f) else PrimaryDarkGreen.copy(alpha = 0.8f)
                        )
                    }
                }
            } else {
                entries.take(3).forEach { meal ->
                    MealCard(
                        meal = meal,
                        onDelete = { onDeleteMeal(meal.id) },
                        onEdit = onEditMeal?.let { edit -> { edit(meal) } }
                    )
                }
                if (entries.size > 3) {
                    val extraCount = entries.size - 3
                    Surface(
                        onClick = onNavigateToDiary,
                        shape = CircleShape,
                        color = if (isDark) PrimaryContainerDark else PrimaryLightContainer,
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (extraCount == 1) {
                                stringResource(R.string.more_meals_singular, extraCount)
                            } else {
                                stringResource(R.string.more_meals_plural, extraCount)
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** Carte interactive d'hydratation avec 8 gouttes cliquables et raccourcis -250/+250/+500 ml. */
@Composable
private fun InteractiveHydrationCard(
    waterMl: Int,
    waterGoalMl: Int,
    onAddWaterMl: (Int) -> Unit
) {
    val targetMl = waterGoalMl.coerceAtLeast(250)
    val rawProgress = (waterMl.toFloat() / targetMl).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "hydration_progress"
    )
    val animatedWaterMl by animateIntAsState(
        targetValue = waterMl,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "hydration_ml"
    )
    val waterColor = MacroCarbs
    val glassesCount = 8
    val filledDrops = ((waterMl.toFloat() / targetMl) * glassesCount).roundToInt().coerceIn(0, glassesCount)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, waterColor.copy(alpha = 0.25f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(waterColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = waterColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.hydration_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = waterColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = stringResource(R.string.hydration_value, animatedWaterMl, waterGoalMl),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = waterColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Jauge visuelle à 8 gouttes interactives
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(glassesCount) { index ->
                    val isFilled = index < filledDrops
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) waterColor.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                            .clickable { onAddWaterMl(if (isFilled) -250 else 250) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = if (isFilled) waterColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = waterColor,
                trackColor = waterColor.copy(alpha = 0.14f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onAddWaterMl(-250) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("250 ml", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    onClick = { onAddWaterMl(250) },
                    shape = RoundedCornerShape(12.dp),
                    color = waterColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, waterColor.copy(alpha = 0.35f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = waterColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("250 ml", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = waterColor)
                    }
                }
                Surface(
                    onClick = { onAddWaterMl(500) },
                    shape = RoundedCornerShape(12.dp),
                    color = waterColor.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, waterColor.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = waterColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("500 ml", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = waterColor)
                    }
                }
            }
        }
    }
}
