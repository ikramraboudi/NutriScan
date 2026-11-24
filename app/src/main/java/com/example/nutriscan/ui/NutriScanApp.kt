package com.example.nutriscan.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutriscan.ui.navigation.NutriBottomBar
import com.example.nutriscan.ui.navigation.NutriScanNavHost

/**
 * Composant racine de l'application NutriScan contenant la structure Scaffold,
 * la barre de navigation inférieure et le contrôleur de navigation.
 */
@Composable
fun NutriScanApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Afficher la barre de navigation uniquement sur les écrans principaux
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Diary.route,
        Screen.Progress.route,
        Screen.Profile.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NutriBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (targetRoute == Screen.Scanner.route) {
                            // Clic sur le bouton scanner central proéminent
                            navController.navigate(Screen.Scanner.route)
                        } else {
                            // Onglet standard avec préservation d'état
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NutriScanNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
