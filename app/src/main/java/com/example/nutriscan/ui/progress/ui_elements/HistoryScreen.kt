package com.example.nutriscan.ui.progress.ui_elements

import com.example.nutriscan.ui.progress.state_holder.ProgressState

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.MealEntry
import com.example.nutriscan.ui.components.EmptyView
import com.example.nutriscan.ui.components.MealCard
import com.example.nutriscan.ui.theme.PrimaryGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Écran d'historique chronologique complet des repas enregistrés,
 * regroupés par date avec calcul du total journalier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: ProgressState,
    onDeleteMeal: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onEditMeal: ((MealEntry) -> Unit)? = null
) {
    val entries = state.historyEntries

    val groupedEntries = remember(entries) {
        entries.groupBy { it.date }.toSortedMap(compareByDescending { it })
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (entries.isEmpty()) {
            EmptyView(
                title = stringResource(R.string.history_empty_title),
                subtitle = stringResource(R.string.history_empty_sub),
                icon = Icons.Default.History,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            val todayLabel = stringResource(R.string.today)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedEntries.forEach { (dateStr, dayMeals) ->
                    val totalCalories = dayMeals.sumOf { it.calories }

                    item(key = "header_$dateStr") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDateHeader(dateStr, todayLabel),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${totalCalories.roundToInt()} kcal",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = PrimaryGreen
                            )
                        }
                    }

                    items(dayMeals, key = { it.id }) { meal ->
                        MealCard(
                            meal = meal,
                            onDelete = { onDeleteMeal(meal.id) },
                            onEdit = onEditMeal?.let { edit -> { edit(meal) } }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

/** Formate une date YYYY-MM-DD en entête de groupe lisible (ou "Aujourd'hui"). */
private fun formatDateHeader(dateStr: String, todayLabel: String): String {
    return try {
        val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdfInput.format(Date())
        if (dateStr == todayStr) {
            todayLabel
        } else {
            val sdfOutput = SimpleDateFormat("EEEE d MMMM yyyy", Locale.getDefault())
            val parsed = sdfInput.parse(dateStr)
            parsed?.let { sdfOutput.format(it).replaceFirstChar { ch -> ch.uppercase() } } ?: dateStr
        }
    } catch (e: Exception) {
        dateStr
    }
}
