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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.components.DiaryBalanceCard
import com.example.nutriscan.ui.components.DiarySkeleton
import com.example.nutriscan.ui.components.MealCard
import com.example.nutriscan.ui.components.NutritionAdviceCard
import com.example.nutriscan.ui.diary.state_holder.DiaryState
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedBackground
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran du journal alimentaire quotidien : sélecteur de date réactif,
 * synthèse calorique et macros animée, encart d'équilibre/conseil du jour,
 * et sections thématiques interactives (Matin, Midi, Soir, Collation).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryScreen(
    state: DiaryState,
    onGoToToday: () -> Unit,
    onChangeDateBy: (Int) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onNavigateToAddMeal: (mealType: String, date: String) -> Unit,
    modifier: Modifier = Modifier,
    onEditMeal: ((MealEntry) -> Unit)? = null
) {
    val summary = state.dailySummary

    val todayStr = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    val isToday = state.selectedDate == todayStr

    val todayText = stringResource(R.string.today)
    val formattedDisplayDate = remember(state.selectedDate, todayText, Locale.getDefault()) {
        try {
            val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val sdfOutput = SimpleDateFormat("EEEE d MMMM", Locale.getDefault())
            val parsed = sdfInput.parse(state.selectedDate)
            if (isToday) todayText else parsed?.let { sdfOutput.format(it).replaceFirstChar { ch -> ch.uppercase() } } ?: state.selectedDate
        } catch (e: Exception) {
            state.selectedDate
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.diary_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                actions = {
                    if (!isToday) {
                        Surface(
                            onClick = onGoToToday,
                            shape = CircleShape,
                            color = PrimaryGreen.copy(alpha = 0.14f),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.today),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToAddMeal(MealType.LUNCH.name, state.selectedDate) },
                containerColor = PrimaryGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.add_meal_title))
            }
        }
    ) { innerPadding ->
        if (state.isLoading && summary == null) {
            DiarySkeleton(modifier = Modifier.padding(innerPadding))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
            }

            // Sélecteur de date horizontal épuré
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onChangeDateBy(-1) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formattedDisplayDate,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = state.selectedDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onChangeDateBy(1) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Synthèse quotidienne animée des calories et macros
            item {
                val totalCal = summary?.totalCalories ?: 0.0
                val goalCal = summary?.goalCalories ?: 2000
                val isOverGoal = totalCal > goalCal && goalCal > 0
                val animatedTotalCal by animateIntAsState(
                    targetValue = totalCal.roundToInt(),
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                    label = "diary_total_kcal"
                )
                val calProgress by animateFloatAsState(
                    targetValue = if (goalCal > 0) (totalCal / goalCal).toFloat().coerceIn(0f, 1f) else 0f,
                    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    label = "diary_kcal_bar"
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PrimaryDarkGreen, PrimaryGreen)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.daily_calories),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "$animatedTotalCal / $goalCal kcal",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }

                                if (isOverGoal) {
                                    Surface(
                                        shape = CircleShape,
                                        color = AlertRedBackground
                                    ) {
                                        Text(
                                            text = stringResource(R.string.surplus_kcal, (totalCal - goalCal).roundToInt()),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = AlertRed,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.left_kcal,
                                                (summary?.remainingCalories ?: goalCal.toDouble()).roundToInt()
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LinearProgressIndicator(
                                progress = { calProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = if (isOverGoal) AlertRedBackground else Color.White,
                                trackColor = Color.White.copy(alpha = 0.24f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DiaryMacroPill(
                                    name = stringResource(R.string.protein),
                                    current = summary?.totalProteins ?: 0.0,
                                    goal = summary?.goalProteins ?: 130,
                                    accentColor = MacroProtein,
                                    modifier = Modifier.weight(1f)
                                )
                                DiaryMacroPill(
                                    name = stringResource(R.string.carbs),
                                    current = summary?.totalCarbs ?: 0.0,
                                    goal = summary?.goalCarbs ?: 220,
                                    accentColor = MacroCarbs,
                                    modifier = Modifier.weight(1f)
                                )
                                DiaryMacroPill(
                                    name = stringResource(R.string.fat),
                                    current = summary?.totalFat ?: 0.0,
                                    goal = summary?.goalFat ?: 65,
                                    accentColor = MacroFat,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Encart vivant d'équilibre & conseils du jour aux couleurs pastel distinctes
            item {
                DiaryBalanceCard(
                    consumedCalories = summary?.totalCalories ?: 0.0,
                    goalCalories = summary?.goalCalories ?: 2000,
                    recommendation = null
                )
            }

            if (state.recommendations.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.recommendations.forEachIndexed { index, rec ->
                            NutritionAdviceCard(
                                recommendation = rec,
                                colorIndex = index,
                                initiallyExpanded = false
                            )
                        }
                    }
                }
            }

            // 4 Sections de repas rythmées
            val allEntries = summary?.entries ?: emptyList()

            item {
                MealSection(
                    title = stringResource(R.string.meal_breakfast),
                    icon = Icons.Default.WbSunny,
                    accentColor = WarningAmber,
                    entries = allEntries.filter { it.mealType == MealType.BREAKFAST },
                    onAddClick = { onNavigateToAddMeal(MealType.BREAKFAST.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    title = stringResource(R.string.meal_lunch),
                    icon = Icons.Default.Restaurant,
                    accentColor = PrimaryGreen,
                    entries = allEntries.filter { it.mealType == MealType.LUNCH },
                    onAddClick = { onNavigateToAddMeal(MealType.LUNCH.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    title = stringResource(R.string.meal_dinner),
                    icon = Icons.Default.DarkMode,
                    accentColor = MacroFat,
                    entries = allEntries.filter { it.mealType == MealType.DINNER },
                    onAddClick = { onNavigateToAddMeal(MealType.DINNER.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    title = stringResource(R.string.meal_snacks_full),
                    icon = Icons.Default.Fastfood,
                    accentColor = MacroCarbs,
                    entries = allEntries.filter { it.mealType == MealType.SNACK },
                    onAddClick = { onNavigateToAddMeal(MealType.SNACK.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                Spacer(modifier = Modifier.height(86.dp))
            }
        }
    }
}

/** Carte d'un moment de la journée (Matin, Midi, Soir, Collation) listant ses repas. */
@Composable
private fun MealSection(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    entries: List<MealEntry>,
    onAddClick: () -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onEditMeal: ((MealEntry) -> Unit)? = null
) {
    val totalCalories = entries.sumOf { it.calories }
    val countLabel = if (entries.size == 1) {
        stringResource(R.string.diary_meal_count_single)
    } else {
        stringResource(R.string.diary_meal_count_plural, entries.size)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${totalCalories.roundToInt()} kcal",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = accentColor
                            )
                            Text(
                                text = "• $countLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAddClick),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Box(
                        modifier = Modifier.padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.add_food_short),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PrimaryGreen
                        )
                    }
                }
            } else {
                entries.forEach { meal ->
                    MealCard(
                        meal = meal,
                        onDelete = { onDeleteMeal(meal.id) },
                        onEdit = onEditMeal?.let { edit -> { edit(meal) } }
                    )
                }
            }
        }
    }
}

/** Petite capsule de macronutriment (P, G ou L) avec barre de progression dans le journal. */
@Composable
private fun DiaryMacroPill(
    name: String,
    current: Double,
    goal: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (goal > 0) (current / goal).toFloat().coerceIn(0f, 1f) else 0f
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = name,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1
        )
        Text(
            text = "${current.roundToInt()}/${goal}g",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = accentColor,
            trackColor = Color.White.copy(alpha = 0.25f)
        )
    }
}
