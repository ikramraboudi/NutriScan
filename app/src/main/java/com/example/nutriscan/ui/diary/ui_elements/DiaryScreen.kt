package com.example.nutriscan.ui.diary.ui_elements

import com.example.nutriscan.ui.diary.state_holder.DiaryState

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.domain.models.MealType
import com.example.nutriscan.ui.components.MealCard
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedBackground
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran du journal alimentaire quotidien avec sélecteur de date,
 * répartition par repas (Petit-déjeuner, Déjeuner, Dîner, Collation) et suivi macro.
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
                        TextButton(onClick = onGoToToday) {
                            Text(stringResource(R.string.today), color = PrimaryGreen, fontWeight = FontWeight.Bold)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sélecteur de date horizontal
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onChangeDateBy(-1) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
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

                        IconButton(onClick = { onChangeDateBy(1) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null
                            )
                        }
                    }
                }
            }

            // Synthèse rapide des calories et macros
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryDarkGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val totalCal = summary?.totalCalories ?: 0.0
                            val goalCal = summary?.goalCalories ?: 2000
                            val isOverGoal = totalCal > goalCal && goalCal > 0

                            Column {
                                Text(
                                    text = stringResource(R.string.daily_calories),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${totalCal.roundToInt()} / $goalCal kcal",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            if (isOverGoal) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AlertRedBackground
                                ) {
                                    Text(
                                        text = stringResource(R.string.surplus_kcal, (totalCal - goalCal).roundToInt()),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = AlertRed,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = stringResource(
                                        R.string.left_kcal,
                                        (summary?.remainingCalories ?: goalCal.toDouble()).roundToInt()
                                    ),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DiaryMacroText(stringResource(R.string.protein), "${summary?.totalProteins?.roundToInt() ?: 0}g / ${summary?.goalProteins ?: 130}g", MacroProtein)
                            DiaryMacroText(stringResource(R.string.carbs), "${summary?.totalCarbs?.roundToInt() ?: 0}g / ${summary?.goalCarbs ?: 220}g", MacroCarbs)
                            DiaryMacroText(stringResource(R.string.fat), "${summary?.totalFat?.roundToInt() ?: 0}g / ${summary?.goalFat ?: 65}g", MacroFat)
                        }
                    }
                }
            }

            // 4 Sections de Repas
            val allEntries = summary?.entries ?: emptyList()

            item {
                MealSection(
                    mealType = MealType.BREAKFAST,
                    title = stringResource(R.string.meal_breakfast),
                    icon = Icons.Default.WbSunny,
                    entries = allEntries.filter { it.mealType == MealType.BREAKFAST },
                    onAddClick = { onNavigateToAddMeal(MealType.BREAKFAST.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    mealType = MealType.LUNCH,
                    title = stringResource(R.string.meal_lunch),
                    icon = Icons.Default.Restaurant,
                    entries = allEntries.filter { it.mealType == MealType.LUNCH },
                    onAddClick = { onNavigateToAddMeal(MealType.LUNCH.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    mealType = MealType.DINNER,
                    title = stringResource(R.string.meal_dinner),
                    icon = Icons.Default.DarkMode,
                    entries = allEntries.filter { it.mealType == MealType.DINNER },
                    onAddClick = { onNavigateToAddMeal(MealType.DINNER.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                MealSection(
                    mealType = MealType.SNACK,
                    title = stringResource(R.string.meal_snacks_full),
                    icon = Icons.Default.Fastfood,
                    entries = allEntries.filter { it.mealType == MealType.SNACK },
                    onAddClick = { onNavigateToAddMeal(MealType.SNACK.name, state.selectedDate) },
                    onDeleteMeal = onDeleteMeal,
                    onEditMeal = onEditMeal
                )
            }

            item {
                Spacer(modifier = Modifier.height(70.dp))
            }
        }
    }
}

@Composable
private fun MealSection(
    mealType: MealType,
    title: String,
    icon: ImageVector,
    entries: List<MealEntry>,
    onAddClick: () -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onEditMeal: ((MealEntry) -> Unit)? = null
) {
    val totalCalories = entries.sumOf { it.calories }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // En-tête de section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(PrimaryLightContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PrimaryDarkGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${totalCalories.roundToInt()} kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onAddClick,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Liste des repas ou encart vide
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(onClick = onAddClick)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.add_food_short),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = PrimaryGreen
                )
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

@Composable
private fun DiaryMacroText(name: String, value: String, color: Color) {
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}
