package com.example.nutriscan.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutriscan.R
import com.example.nutriscan.domain.models.HealthCondition
import com.example.nutriscan.domain.models.HealthConditionAlert
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedDarkBorder
import com.example.nutriscan.ui.theme.AlertRedDarkSurface
import com.example.nutriscan.ui.theme.AlertRedLightSurface
import com.example.nutriscan.ui.theme.AlertRedOnDark
import com.example.nutriscan.ui.theme.AlertRedVivid
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import com.example.nutriscan.ui.theme.WarningAmberBackground
import java.util.Locale

enum class AlertType {
    ALLERGEN,
    WARNING,
    INFO,
    SUCCESS
}

/** Indique si le thème actif de NutriScan est en mode sombre. */
@Composable
private fun isAppDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

/**
 * Bannière d'alerte visuelle pour les allergènes, les excès nutritionnels ou les points positifs.
 */
@Composable
fun AlertBanner(
    message: String,
    type: AlertType,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val isDark = isAppDarkTheme()
    val (bgColor, contentColor, borderColor, icon) = when (type) {
        AlertType.ALLERGEN -> Quadruple(
            if (isDark) AlertRedDarkSurface else AlertRedLightSurface,
            if (isDark) AlertRedOnDark else AlertRed,
            if (isDark) AlertRedDarkBorder else AlertRed,
            Icons.Default.Warning
        )
        AlertType.WARNING -> Quadruple(
            WarningAmberBackground,
            WarningAmber,
            WarningAmber.copy(alpha = 0.45f),
            Icons.Default.Warning
        )
        AlertType.INFO -> Quadruple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            Icons.Default.Info
        )
        AlertType.SUCCESS -> Quadruple(
            PrimaryLightContainer,
            PrimaryGreen,
            PrimaryGreen.copy(alpha = 0.35f),
            Icons.Default.CheckCircle
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (type == AlertType.ALLERGEN) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (type == AlertType.ALLERGEN) AlertRed else contentColor.copy(alpha = 0.14f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (type == AlertType.ALLERGEN) Color.White else contentColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = contentColor
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (type == AlertType.ALLERGEN) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = contentColor
            )
        }
    }
}

/**
 * Bloc très visible « Surveillance allergènes » qui passe en rouge vif dès qu'un allergène
 * du profil est détecté, ou reste neutre/rassurant dans le cas contraire.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllergenSurveillanceCard(
    matchedAllergens: List<String>,
    userAllergies: List<String>,
    dangerMessage: String,
    modifier: Modifier = Modifier
) {
    val isDark = isAppDarkTheme()
    val hasDanger = matchedAllergens.isNotEmpty()
    val localizedMatched = matchedAllergens.map { localizedAllergyLabel(it) }

    if (hasDanger) {
        val cardBg = if (isDark) AlertRedDarkSurface else AlertRedLightSurface
        val borderColor = if (isDark) AlertRedDarkBorder else AlertRed
        val accentHeader = if (isDark) AlertRedVivid else AlertRed
        val textColor = if (isDark) AlertRedOnDark else AlertRed

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(2.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Bandeau supérieur rouge vif pour signaler le danger immédiatement
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accentHeader)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.allergen_monitoring_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = stringResource(R.string.allergen_danger_badge),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.allergen_danger_headline),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = dangerMessage,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = textColor
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        localizedMatched.forEach { label ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = accentHeader,
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        val hasMonitoredList = userAllergies.isNotEmpty()
        val cardBg = if (hasMonitoredList) {
            if (isDark) Color(0xFF132D22) else PrimaryLightContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        }
        val borderColor = if (hasMonitoredList) {
            PrimaryGreen.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        }
        val icon = if (hasMonitoredList) Icons.Default.CheckCircle else Icons.Default.Info
        val iconTint = if (hasMonitoredList) PrimaryGreen else MaterialTheme.colorScheme.onSurfaceVariant

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.allergen_monitoring_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (hasMonitoredList) {
                            "${stringResource(R.string.allergen_safe_title)}. ${stringResource(R.string.allergen_safe_msg)}"
                        } else {
                            stringResource(R.string.allergen_none_configured_msg)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Carte ambre de vigilance nutritionnelle (distincte de la carte rouge allergène),
 * affichant les dépassements de seuils pour les conditions cochées par l'utilisateur.
 */
@Composable
fun HealthConditionVigilanceCard(
    alerts: List<HealthConditionAlert>,
    modifier: Modifier = Modifier
) {
    if (alerts.isEmpty()) return
    val isDark = isAppDarkTheme()
    val cardBg = if (isDark) Color(0xFF2B1F0A) else Color(0xFFFFFBEB)
    val borderColor = if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
    val headerBg = if (isDark) Color(0xFFB45309) else Color(0xFFD97706)
    val textColor = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
    val pillBg = if (isDark) Color(0xFF452F0C) else Color(0xFFFEF3C7)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // En-tête ambre/orange distinct du rouge allergène
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.HealthAndSafety,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.health_vigilance_card_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = stringResource(R.string.health_vigilance_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                alerts.forEach { alert ->
                    val formattedVal = String.format(Locale.getDefault(), "%.1f", alert.observedValuePer100g)
                    val message = when (alert.condition) {
                        HealthCondition.DIABETES ->
                            stringResource(R.string.health_vigilance_diabetes_msg, formattedVal)
                        HealthCondition.HYPERTENSION ->
                            stringResource(R.string.health_vigilance_hypertension_msg, formattedVal)
                        HealthCondition.CHOLESTEROL ->
                            stringResource(R.string.health_vigilance_cholesterol_msg, formattedVal)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = pillBg,
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Courte mention informative médicale
                Text(
                    text = stringResource(R.string.health_disclaimer_short),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
