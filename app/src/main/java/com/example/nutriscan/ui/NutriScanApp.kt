package com.example.nutriscan.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutriscan.common.NetworkConnectivityObserver
import com.example.nutriscan.ui.components.OfflineBanner
import com.example.nutriscan.ui.navigation.NutriBottomBar
import com.example.nutriscan.ui.navigation.NutriScanNavHost

/**
 * Composant racine de l'application NutriScan contenant la structure Scaffold,
 * la bannière de statut hors ligne en temps réel, la barre de navigation inférieure et le NavHost.
 */
@Composable
fun NutriScanApp() {
    val context = LocalContext.current
    val connectivityObserver = remember { NetworkConnectivityObserver(context) }
    val isOnline by connectivityObserver.isOnline.collectAsState(initial = true)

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
        topBar = {
            OfflineBanner(isOffline = !isOnline)
        },
        bottomBar = {
            if (showBottomBar) {
                NutriBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (targetRoute == Screen.Scanner.route) {
                            navController.navigate(Screen.Scanner.route)
                        } else {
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
