package com.example.nutriscan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.domain.models.NutriScore
import com.example.nutriscan.ui.theme.NutriScoreA
import com.example.nutriscan.ui.theme.NutriScoreB
import com.example.nutriscan.ui.theme.NutriScoreC
import com.example.nutriscan.ui.theme.NutriScoreD
import com.example.nutriscan.ui.theme.NutriScoreE

/**
 * Badge officiel du Nutri-Score (affichage complet à 5 lettres ou badge compact unitaire).
 */
@Composable
fun NutriScoreBadge(
    nutriScore: NutriScore,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (compact) {
        CompactNutriScoreBadge(nutriScore = nutriScore, modifier = modifier)
    } else {
        FullNutriScoreBanner(nutriScore = nutriScore, modifier = modifier)
    }
}

/** Badge compact affichant la lettre Nutri-Score et sa couleur officielle. */
@Composable
fun CompactNutriScoreBadge(
    nutriScore: NutriScore,
    modifier: Modifier = Modifier
) {
    val (color, letter) = when (nutriScore) {
        NutriScore.A -> NutriScoreA to "A"
        NutriScore.B -> NutriScoreB to "B"
        NutriScore.C -> NutriScoreC to "C"
        NutriScore.D -> NutriScoreD to "D"
        NutriScore.E -> NutriScoreE to "E"
        NutriScore.UNKNOWN -> Color.Gray to "?"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Nutri-Score $letter",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

/** Bandeau officiel A-B-C-D-E mettant en avant la note du produit. */
@Composable
fun FullNutriScoreBanner(
    nutriScore: NutriScore,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        "A" to NutriScoreA,
        "B" to NutriScoreB,
        "C" to NutriScoreC,
        "D" to NutriScoreD,
        "E" to NutriScoreE
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (grade, color) ->
            val isSelected = nutriScore.name.equals(grade, ignoreCase = true)
            val boxColor = if (isSelected) color else color.copy(alpha = 0.25f)
            val textColor = if (isSelected) Color.White else Color.DarkGray.copy(alpha = 0.5f)

            Box(
                modifier = Modifier
                    .size(if (isSelected) 30.dp else 22.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(boxColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = grade,
                    fontWeight = FontWeight.Black,
                    fontSize = if (isSelected) 16.sp else 12.sp,
                    color = textColor
                )
            }
        }
    }
}
