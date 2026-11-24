package com.example.nutriscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutriscan.ui.theme.AlertRed
import com.example.nutriscan.ui.theme.AlertRedBackground
import com.example.nutriscan.ui.theme.PrimaryGreen
import com.example.nutriscan.ui.theme.PrimaryLightContainer
import com.example.nutriscan.ui.theme.WarningAmber
import com.example.nutriscan.ui.theme.WarningAmberBackground

enum class AlertType {
    ALLERGEN,
    WARNING,
    INFO,
    SUCCESS
}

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
    val (bgColor, contentColor, icon) = when (type) {
        AlertType.ALLERGEN -> Triple(AlertRedBackground, AlertRed, Icons.Default.Warning)
        AlertType.WARNING -> Triple(WarningAmberBackground, WarningAmber, Icons.Default.Warning)
        AlertType.INFO -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, Icons.Default.Info)
        AlertType.SUCCESS -> Triple(PrimaryLightContainer, PrimaryGreen, Icons.Default.CheckCircle)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Row(modifier = Modifier.weight(1f)) {
            if (title != null) {
                Text(
                    text = "$title : ",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = contentColor
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor
            )
        }
    }
}
