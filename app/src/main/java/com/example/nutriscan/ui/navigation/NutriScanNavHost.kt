package com.example.nutriscan.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nutriscan.ui.Screen
import com.example.nutriscan.ui.diary.ui_elements.AddMealScreen
import com.example.nutriscan.ui.diary.ui_elements.DiaryScreen
import com.example.nutriscan.ui.diary.ui_elements.HomeScreen
import com.example.nutriscan.ui.profile.ui_elements.GoalEditScreen
import com.example.nutriscan.ui.profile.ui_elements.ProfileScreen
import com.example.nutriscan.ui.progress.ui_elements.HistoryScreen
import com.example.nutriscan.ui.progress.ui_elements.StatisticsScreen
import com.example.nutriscan.ui.scan.ui_elements.BarcodeScannerScreen
import com.example.nutriscan.ui.scan.ui_elements.MealResultScreen
import com.example.nutriscan.ui.scan.ui_elements.MealScanScreen
import com.example.nutriscan.ui.scan.ui_elements.ProductResultScreen
import com.example.nutriscan.ui.scan.ui_elements.SearchScreen

/**
 * Graphe de navigation centralisé de l'application NutriScan.
 */
@Composable
fun NutriScanNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToScan = { navController.navigate(Screen.Scanner.route) },
                onNavigateToMealScan = { navController.navigate(Screen.MealScan.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateToDiary = { navController.navigate(Screen.Diary.route) }
            )
        }

        composable(Screen.Diary.route) {
            DiaryScreen(
                onNavigateToAddMeal = { mealType, date ->
                    navController.navigate(Screen.AddMeal.createRoute(mealType, date))
                }
            )
        }

        composable(Screen.Progress.route) {
            StatisticsScreen(
                onNavigateToHistory = { navController.navigate(Screen.History.route) }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToGoalEdit = { navController.navigate(Screen.GoalEdit.route) }
            )
        }

        composable(Screen.Scanner.route) {
            BarcodeScannerScreen(
                onBarcodeDetected = { barcode ->
                    navController.navigate(Screen.ProductResult.createRoute(barcode))
                },
                onNavigateToMealScan = { navController.navigate(Screen.MealScan.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MealScan.route) {
            MealScanScreen(
                onPhotoCaptured = { navController.navigate(Screen.MealResult.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.MealResult.route) {
            MealResultScreen(
                onNavigateToDiary = {
                    navController.navigate(Screen.Diary.route) {
                        popUpTo(Screen.Home.route)
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onNavigateToProduct = { barcode ->
                    navController.navigate(Screen.ProductResult.createRoute(barcode))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ProductResult.route,
            arguments = listOf(navArgument("barcode") { type = NavType.StringType })
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
            ProductResultScreen(
                barcode = barcode,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAlternative = { altBarcode ->
                    navController.navigate(Screen.ProductResult.createRoute(altBarcode))
                }
            )
        }

        composable(
            route = Screen.AddMeal.route,
            arguments = listOf(
                navArgument("mealType") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("date") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val mealType = backStackEntry.arguments?.getString("mealType")
            val date = backStackEntry.arguments?.getString("date")
            AddMealScreen(
                mealType = mealType,
                date = date,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.GoalEdit.route) {
            GoalEditScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
