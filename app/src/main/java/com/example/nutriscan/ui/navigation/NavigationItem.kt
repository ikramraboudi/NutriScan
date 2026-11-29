package com.example.nutriscan.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.nutriscan.R
import com.example.nutriscan.ui.Screen

/**
 * Modèle décrivant un élément de la barre de navigation inférieure.
 */
data class NavigationItem(
    @StringRes val titleRes: Int,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isCenterAction: Boolean = false
)

object NavigationItems {
    val items = listOf(
        NavigationItem(
            titleRes = R.string.nav_home,
            route = Screen.Home.route,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        NavigationItem(
            titleRes = R.string.nav_diary,
            route = Screen.Diary.route,
            selectedIcon = Icons.Filled.DateRange,
            unselectedIcon = Icons.Outlined.DateRange
        ),
        NavigationItem(
            titleRes = R.string.nav_scan,
            route = Screen.Scanner.route,
            selectedIcon = Icons.Filled.QrCodeScanner,
            unselectedIcon = Icons.Filled.QrCodeScanner,
            isCenterAction = true
        ),
        NavigationItem(
            titleRes = R.string.nav_progress,
            route = Screen.Progress.route,
            selectedIcon = Icons.Filled.BarChart,
            unselectedIcon = Icons.Outlined.BarChart
        ),
        NavigationItem(
            titleRes = R.string.nav_profile,
            route = Screen.Profile.route,
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )
}
