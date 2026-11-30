package com.example.nutriscan.ui.profile.ui_elements

import com.example.nutriscan.ui.profile.state_holder.ProfileState

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.nutriscan.R
import com.example.nutriscan.common.MealReminderScheduler
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.NutritionGoal
import com.example.nutriscan.domain.models.ReminderCategory
import com.example.nutriscan.ui.components.localizedActivityLabel
import com.example.nutriscan.ui.components.localizedAllergyLabel
import com.example.nutriscan.ui.components.localizedHealthConditionLabel
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedDarkBorder
import com.example.nutriscan.ui.theme.AlertRedDarkSurface
import com.example.nutriscan.ui.theme.AlertRedLightSurface
import com.example.nutriscan.ui.theme.AlertRedOnDark
import com.example.nutriscan.ui.theme.MacroCarbs
import com.example.nutriscan.ui.theme.MacroFat
import com.example.nutriscan.ui.theme.MacroProtein
import com.example.nutriscan.ui.theme.PrimaryDarkGreen
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import java.io.File
import java.util.Locale

/**
 * Écran de profil utilisateur affichant la fiche biométrique, la photo personnalisable,
 * les objectifs nutritionnels, les allergènes surveillés et les paramètres de l'application.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleWalkReminders: (Boolean) -> Unit = {},
    onToggleWaterReminders: (Boolean) -> Unit = {},
    onSyncReminders: () -> Unit = {},
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onNavigateToGoalEdit: () -> Unit,
    onUpdateProfilePhoto: (String?) -> Unit = {},
    onRemoveProfilePhoto: () -> Unit = {},
    onToggleHealthCondition: (HealthCondition) -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val goal = state.goal ?: NutritionGoal()
    val scrollState = rememberScrollState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPhotoOptionsDialog by remember { mutableStateOf(false) }
    var pendingPermissionCategory by remember { mutableStateOf<ReminderCategory?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateProfilePhoto(uri.toString())
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val category = pendingPermissionCategory ?: ReminderCategory.MEAL
        pendingPermissionCategory = null
        if (isGranted) {
            when (category) {
                ReminderCategory.MEAL -> {
                    onToggleNotifications(true)
                    MealReminderScheduler.scheduleDailyReminders(context)
                }
                ReminderCategory.WALK -> onToggleWalkReminders(true)
                ReminderCategory.WATER -> onToggleWaterReminders(true)
            }
            onSyncReminders()
        } else {
            when (category) {
                ReminderCategory.MEAL -> {
                    onToggleNotifications(false)
                    MealReminderScheduler.cancelDailyReminders(context)
                }
                ReminderCategory.WALK -> onToggleWalkReminders(false)
                ReminderCategory.WATER -> onToggleWaterReminders(false)
            }
        }
    }

    val hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    LaunchedEffect(
        state.notificationsEnabled,
        state.walkRemindersEnabled,
        state.waterRemindersEnabled,
        state.activityLevel
    ) {
        if (hasNotificationPermission) {
            if (state.notificationsEnabled) {
                MealReminderScheduler.scheduleDailyReminders(context)
            } else {
                MealReminderScheduler.cancelDailyReminders(context)
            }
            onSyncReminders()
        } else {
            MealReminderScheduler.cancelDailyReminders(context)
        }
    }

    // Calcul de l'IMC (Indice de Masse Corporelle)
    val heightMeters = (goal.heightCm / 100.0).coerceAtLeast(0.5)
    val bmi = goal.weightKg / (heightMeters * heightMeters)
    val bmiCategory = when {
        bmi < 18.5 -> stringResource(R.string.bmi_underweight)
        bmi < 25.0 -> stringResource(R.string.bmi_normal)
        bmi < 30.0 -> stringResource(R.string.bmi_overweight)
        else -> stringResource(R.string.bmi_obese)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Carte d'identité biométrique
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatarClickAction = {
                            if (!state.avatarUri.isNullOrBlank()) {
                                showPhotoOptionsDialog = true
                            } else {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clickable(onClick = avatarClickAction),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryLightContainer)
                                    .border(2.dp, PrimaryGreen.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val localFile = state.avatarUri?.let { raw ->
                                    runCatching { File(Uri.parse(raw).path ?: "") }.getOrNull()
                                }
                                when {
                                    state.isUpdatingPhoto -> {
                                        CircularProgressIndicator(
                                            color = PrimaryGreen,
                                            modifier = Modifier.size(26.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                    localFile != null && localFile.exists() -> {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(localFile)
                                                .memoryCacheKey("avatar_${localFile.absolutePath}_${state.avatarVersion}")
                                                .memoryCachePolicy(CachePolicy.DISABLED)
                                                .diskCachePolicy(CachePolicy.DISABLED)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = stringResource(R.string.profile_photo_edit),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    else -> {
                                        val initials = extractInitials(goal.userName)
                                        if (initials.isNotBlank()) {
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = PrimaryDarkGreen
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = PrimaryDarkGreen,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Badge appareil photo en bas à droite de l'avatar
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreen)
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = stringResource(R.string.profile_photo_edit),
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = goal.userName.ifBlank { stringResource(R.string.default_user_name) },
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            val genderText = if (goal.gender.equals("MALE", ignoreCase = true)) {
                                stringResource(R.string.male)
                            } else {
                                stringResource(R.string.female)
                            }
                            Text(
                                text = "$genderText • ${stringResource(R.string.years_old, goal.age)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Puces biométriques (Poids, Taille, IMC)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BioChip(stringResource(R.string.weight), "${goal.weightKg.toInt()} kg")
                        BioChip(stringResource(R.string.height), "${goal.heightCm.toInt()} cm")
                        BioChip(stringResource(R.string.bmi), String.format(Locale.US, "%.1f", bmi), subtitle = bmiCategory)
                    }
                }
            }

            // Carte des objectifs nutritionnels actuels
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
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
                            text = stringResource(R.string.daily_goals),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Button(
                            onClick = onNavigateToGoalEdit,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryLightContainer),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = PrimaryDarkGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.edit), color = PrimaryDarkGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.kcal_per_day, goal.dailyCalories),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PrimaryGreen
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Répartition macros
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GoalMacroPill(stringResource(R.string.protein), "${goal.dailyProteinsGrams}g", MacroProtein)
                        GoalMacroPill(stringResource(R.string.carbs), "${goal.dailyCarbsGrams}g", MacroCarbs)
                        GoalMacroPill(stringResource(R.string.fat), "${goal.dailyFatGrams}g", MacroFat)
                    }
                }
            }

            // Allergènes et intolérances surveillées
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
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
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = AlertRed, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.monitored_allergens),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (goal.allergies.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_allergens_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val pillBg = if (isDark) AlertRedDarkSurface else AlertRedLightSurface
                            val pillBorder = if (isDark) AlertRedDarkBorder else AlertRed
                            val pillText = if (isDark) AlertRedOnDark else AlertRed
                            goal.allergies.forEach { allergy ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(pillBg)
                                        .border(1.dp, pillBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = localizedAllergyLabel(allergy),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = pillText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Profil santé / Vigilance nutritionnelle (Diabète, Hypertension, Cholestérol)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                val activeConditions = state.healthConditions.ifEmpty { goal.healthConditions }
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.health_profile_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.health_profile_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HealthCondition.entries.forEach { condition ->
                            val selected = activeConditions.contains(condition)
                            val chipTextColor = if (selected) {
                                if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onToggleHealthCondition(condition) },
                                label = {
                                    Text(
                                        text = localizedHealthConditionLabel(condition),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = chipTextColor
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = chipTextColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDark) Color(0xFF452F0C) else Color(0xFFFEF3C7),
                                    selectedLabelColor = chipTextColor
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    selectedBorderColor = WarningAmber,
                                    selectedBorderWidth = 1.5.dp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.health_disclaimer_short),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Paramètres & Préférences (Rappels, Mode sombre, Langue)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.app_preferences),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val handleReminderSwitch: (ReminderCategory, Boolean) -> Unit = { category, enabled ->
                        if (enabled && !hasNotificationPermission) {
                            pendingPermissionCategory = category
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            when (category) {
                                ReminderCategory.MEAL -> {
                                    onToggleNotifications(enabled)
                                    if (enabled) {
                                        MealReminderScheduler.scheduleDailyReminders(context)
                                    } else {
                                        MealReminderScheduler.cancelDailyReminders(context)
                                    }
                                }
                                ReminderCategory.WALK -> onToggleWalkReminders(enabled)
                                ReminderCategory.WATER -> onToggleWaterReminders(enabled)
                            }
                        }
                    }

                    PreferenceReminderRow(
                        icon = Icons.Default.Notifications,
                        iconTint = PrimaryGreen,
                        title = stringResource(R.string.meal_reminders),
                        subtitle = stringResource(R.string.meal_reminders_sub),
                        checked = state.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            handleReminderSwitch(ReminderCategory.MEAL, enabled)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    PreferenceReminderRow(
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        iconTint = PrimaryGreen,
                        title = stringResource(R.string.walk_reminders),
                        subtitle = stringResource(
                            R.string.walk_reminders_sub,
                            localizedActivityLabel(goal.activityLevel),
                            state.walkDurationMinutes,
                            state.walkTargetSteps
                        ),
                        checked = state.walkRemindersEnabled,
                        onCheckedChange = { enabled ->
                            handleReminderSwitch(ReminderCategory.WALK, enabled)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    PreferenceReminderRow(
                        icon = Icons.Default.WaterDrop,
                        iconTint = Color(0xFF0284C7),
                        title = stringResource(R.string.water_reminders),
                        subtitle = stringResource(R.string.water_reminders_sub),
                        checked = state.waterRemindersEnabled,
                        onCheckedChange = { enabled ->
                            handleReminderSwitch(ReminderCategory.WATER, enabled)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = PrimaryGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(stringResource(R.string.dark_mode), style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            checked = state.darkModeEnabled,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.surfaceVariant)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = PrimaryGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(stringResource(R.string.app_language), style = MaterialTheme.typography.bodyMedium)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            "fr" to stringResource(R.string.lang_fr),
                            "ar" to stringResource(R.string.lang_ar),
                            "en" to stringResource(R.string.lang_en)
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = state.languageCode.equals(code, ignoreCase = true),
                                onClick = { onSelectLanguage(code) },
                                label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryGreen.copy(alpha = 0.2f),
                                    selectedLabelColor = PrimaryGreen
                                )
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.logout_button),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = stringResource(R.string.logout_confirm_title)) },
            text = { Text(text = stringResource(R.string.logout_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.logout_button),
                        color = AlertRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showPhotoOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoOptionsDialog = false },
            title = { Text(text = stringResource(R.string.profile_photo_edit)) },
            text = { Text(text = stringResource(R.string.profile_photo_dialog_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPhotoOptionsDialog = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_photo_choose),
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPhotoOptionsDialog = false
                        onRemoveProfilePhoto()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.profile_photo_remove),
                        color = AlertRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

/** Extrait jusqu'à 2 initiales majuscules du nom complet pour l'avatar par défaut. */
private fun extractInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

/** Puce affichant une mesure biométrique (poids, taille ou IMC). */
@Composable
private fun BioChip(title: String, value: String, subtitle: String? = null) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        if (subtitle != null) {
            Text(text = subtitle, fontSize = 9.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
        }
    }
}

/** Ligne réutilisable affichant un interrupteur de rappel (repas, marche ou hydratation) avec sous-titre. */
@Composable
private fun PreferenceReminderRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
        )
    }
}

/** Pillule colorée résumant un objectif macro (P, G ou L) dans le profil. */
@Composable
private fun GoalMacroPill(name: String, grams: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = name, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        Text(text = grams, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
    }
}
