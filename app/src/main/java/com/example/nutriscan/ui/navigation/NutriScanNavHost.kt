package com.example.nutriscan.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.nutriscan.ui.Screen
import com.example.nutriscan.ui.diary.state_holder.DiaryViewModel
import com.example.nutriscan.ui.diary.ui_elements.AddMealScreen
import com.example.nutriscan.ui.diary.ui_elements.DiaryScreen
import com.example.nutriscan.ui.diary.ui_elements.HomeScreen
import com.example.nutriscan.ui.profile.state_holder.ProfileViewModel
import com.example.nutriscan.ui.profile.ui_elements.GoalEditScreen
import com.example.nutriscan.ui.profile.ui_elements.ProfileScreen
import com.example.nutriscan.ui.progress.state_holder.ProgressViewModel
import com.example.nutriscan.ui.progress.ui_elements.HistoryScreen
import com.example.nutriscan.ui.progress.ui_elements.StatisticsScreen
import com.example.nutriscan.ui.scan.state_holder.ScanViewModel
import com.example.nutriscan.ui.scan.ui_elements.BarcodeScannerScreen
import com.example.nutriscan.ui.scan.ui_elements.MealResultScreen
import com.example.nutriscan.ui.scan.ui_elements.MealScanScreen
import com.example.nutriscan.ui.scan.ui_elements.ProductResultScreen
import com.example.nutriscan.ui.scan.ui_elements.ScanHistoryScreen
import com.example.nutriscan.ui.scan.ui_elements.SearchScreen

/**
 * Graphe de navigation centralisé de l'application NutriScan.
 * Regroupe les écrans par contexte fonctionnel dans des graphes imbriqués afin de partager
 * une instance unique de ViewModel par contexte tout en gardant les composables d'écran stateless.
 */
@Composable
fun NutriScanNavHost(
    navController: NavHostController,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "diary_graph",
        modifier = modifier
    ) {
        // Contexte Journal & Accueil (partage une unique instance de DiaryViewModel)
        navigation(
            startDestination = Screen.Home.route,
            route = "diary_graph"
        ) {
            composable(Screen.Home.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("diary_graph")
                }
                val viewModel: DiaryViewModel = hiltViewModel(parentEntry)
                HomeScreen(
                    state = viewModel.state.value,
                    onDeleteMeal = viewModel::deleteMeal,
                    onNavigateToScan = { navController.navigate(Screen.Scanner.route) },
                    onNavigateToMealScan = { navController.navigate(Screen.MealScan.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToDiary = { navController.navigate(Screen.Diary.route) },
                    onAddWaterMl = viewModel::addWaterMl,
                    onEditMeal = { meal ->
                        navController.navigate(
                            Screen.AddMeal.createRoute(
                                mealType = meal.mealType.name,
                                date = meal.date,
                                mealId = meal.id
                            )
                        )
                    }
                )
            }

            composable(Screen.Diary.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("diary_graph")
                }
                val viewModel: DiaryViewModel = hiltViewModel(parentEntry)
                DiaryScreen(
                    state = viewModel.state.value,
                    onGoToToday = viewModel::goToToday,
                    onChangeDateBy = viewModel::changeDateBy,
                    onDeleteMeal = viewModel::deleteMeal,
                    onNavigateToAddMeal = { mealType, date ->
                        navController.navigate(Screen.AddMeal.createRoute(mealType, date))
                    },
                    onEditMeal = { meal ->
                        navController.navigate(
                            Screen.AddMeal.createRoute(
                                mealType = meal.mealType.name,
                                date = meal.date,
                                mealId = meal.id
                            )
                        )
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
                    },
                    navArgument("mealId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("diary_graph")
                }
                val viewModel: DiaryViewModel = hiltViewModel(parentEntry)
                val mealType = backStackEntry.arguments?.getString("mealType")
                val date = backStackEntry.arguments?.getString("date")
                val mealId = backStackEntry.arguments?.getLong("mealId")?.takeIf { it > 0L }
                AddMealScreen(
                    state = viewModel.state.value,
                    onAddCustomMeal = viewModel::addCustomMeal,
                    onNavigateBack = { navController.popBackStack() },
                    mealType = mealType,
                    date = date,
                    mealId = mealId,
                    onLoadMealForEdit = viewModel::loadMealForEdit,
                    onUpdateCustomMeal = viewModel::updateCustomMeal
                )
            }
        }

        // Contexte Scan, Recherche & IA (partage une unique instance de ScanViewModel)
        navigation(
            startDestination = Screen.Scanner.route,
            route = "scan_graph"
        ) {
            composable(Screen.Scanner.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                BarcodeScannerScreen(
                    state = viewModel.state.value,
                    onBarcodeDetected = { barcode ->
                        viewModel.onBarcodeScanned(barcode)
                        navController.navigate(Screen.ProductResult.createRoute(barcode, isScanned = true))
                    },
                    onNutritionOcrDetected = viewModel::onNutritionOcrDetected,
                    onSetScanMode = viewModel::setScanMode,
                    onToggleTorch = viewModel::toggleTorch,
                    onClearOcrResult = viewModel::clearOcrResult,
                    onSaveOcrToDiary = { foodName, grams, mealType, date, correctedNutriments, onComplete ->
                        viewModel.addOcrProductToDiary(foodName, grams, mealType, date, correctedNutriments, onComplete)
                    },
                    onNavigateToMealScan = { navController.navigate(Screen.MealScan.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                    onNavigateToScanHistory = { navController.navigate(Screen.ScanHistory.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MealScan.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                MealScanScreen(
                    state = viewModel.state.value,
                    onAnalyzeMealPhoto = viewModel::analyzeMealPhoto,
                    onToggleTorch = viewModel::toggleTorch,
                    onPhotoCaptured = { navController.navigate(Screen.MealResult.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.MealResult.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                MealResultScreen(
                    state = viewModel.state.value,
                    onUpdateDetectedFoodGrams = viewModel::updateDetectedFoodGrams,
                    onLogDetectedMeal = viewModel::logDetectedMeal,
                    onNavigateToDiary = {
                        navController.navigate(Screen.Diary.route) {
                            popUpTo(Screen.Home.route)
                        }
                    },
                    onNavigateBack = { navController.popBackStack() },
                    onUpdateDetectedFood = viewModel::updateDetectedFood,
                    onRemoveDetectedFood = viewModel::removeDetectedFood
                )
            }

            composable(Screen.Search.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                SearchScreen(
                    state = viewModel.state.value,
                    onSearchProducts = viewModel::searchProducts,
                    onNavigateToProduct = { barcode ->
                        navController.navigate(Screen.ProductResult.createRoute(barcode))
                    },
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToScanHistory = { navController.navigate(Screen.ScanHistory.route) }
                )
            }

            composable(Screen.ScanHistory.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                ScanHistoryScreen(
                    products = viewModel.state.value.scanHistory,
                    onProductClick = { barcode ->
                        navController.navigate(Screen.ProductResult.createRoute(barcode))
                    },
                    onDeleteItem = viewModel::deleteScanHistoryItem,
                    onNavigateBack = { navController.popBackStack() },
                    allergenAlertsByBarcode = viewModel.state.value.historyAllergenAlertsByBarcode,
                    isLoading = viewModel.state.value.isLoading
                )
            }

            composable(
                route = Screen.ProductResult.route,
                arguments = listOf(
                    navArgument("barcode") { type = NavType.StringType },
                    navArgument("isScanned") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("scan_graph")
                }
                val viewModel: ScanViewModel = hiltViewModel(parentEntry)
                val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                val isScanned = backStackEntry.arguments?.getBoolean("isScanned") ?: false
                ProductResultScreen(
                    barcode = barcode,
                    isScanned = isScanned,
                    state = viewModel.state.value,
                    onLoadProduct = viewModel::loadProduct,
                    onAddProductToDiary = viewModel::addProductToDiary,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAlternative = { altBarcode ->
                        navController.navigate(Screen.ProductResult.createRoute(altBarcode))
                    }
                )
            }
        }

        // Contexte Progression & Historique (partage une unique instance de ProgressViewModel)
        navigation(
            startDestination = Screen.Progress.route,
            route = "progress_graph"
        ) {
            composable(Screen.Progress.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("progress_graph")
                }
                val viewModel: ProgressViewModel = hiltViewModel(parentEntry)
                StatisticsScreen(
                    state = viewModel.state.value,
                    onNavigateToHistory = { navController.navigate(Screen.History.route) },
                    onExportPdf = viewModel::exportPdfReport,
                    onDownloadPdf = viewModel::downloadExportedPdf,
                    onClearExportedPdf = viewModel::clearExportedPdf
                )
            }

            composable(Screen.History.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("progress_graph")
                }
                val viewModel: ProgressViewModel = hiltViewModel(parentEntry)
                HistoryScreen(
                    state = viewModel.state.value,
                    onDeleteMeal = viewModel::deleteMeal,
                    onNavigateBack = { navController.popBackStack() },
                    onEditMeal = { meal ->
                        navController.navigate(
                            Screen.AddMeal.createRoute(
                                mealType = meal.mealType.name,
                                date = meal.date,
                                mealId = meal.id
                            )
                        )
                    }
                )
            }
        }

        // Contexte Profil & Objectifs (partage une unique instance de ProfileViewModel)
        navigation(
            startDestination = Screen.Profile.route,
            route = "profile_graph"
        ) {
            composable(Screen.Profile.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("profile_graph")
                }
                val viewModel: ProfileViewModel = hiltViewModel(parentEntry)
                ProfileScreen(
                    state = viewModel.state.value,
                    onToggleNotifications = viewModel::toggleNotifications,
                    onToggleWalkReminders = viewModel::toggleWalkReminders,
                    onToggleWaterReminders = viewModel::toggleWaterReminders,
                    onSyncReminders = viewModel::syncRemindersNow,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onSelectLanguage = viewModel::selectLanguage,
                    onUpdateProfilePhoto = viewModel::updateProfilePhoto,
                    onRemoveProfilePhoto = viewModel::removeProfilePhoto,
                    onToggleHealthCondition = viewModel::toggleHealthCondition,
                    onNavigateToGoalEdit = { navController.navigate(Screen.GoalEdit.route) },
                    onLogout = onLogout
                )
            }

            composable(Screen.GoalEdit.route) { backStackEntry ->
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("profile_graph")
                }
                val viewModel: ProfileViewModel = hiltViewModel(parentEntry)
                GoalEditScreen(
                    state = viewModel.state.value,
                    onUpdateUserName = viewModel::updateUserName,
                    onUpdateGender = viewModel::updateGender,
                    onUpdateWeight = viewModel::updateWeight,
                    onUpdateHeight = viewModel::updateHeight,
                    onUpdateAge = viewModel::updateAge,
                    onUpdateActivityLevel = viewModel::updateActivityLevel,
                    onUpdateGoalType = viewModel::updateGoalType,
                    onCalculateMifflinStJeor = viewModel::calculateWithMifflinStJeor,
                    onUpdateCalories = viewModel::updateCalories,
                    onUpdateProteins = viewModel::updateProteins,
                    onUpdateCarbs = viewModel::updateCarbs,
                    onUpdateFat = viewModel::updateFat,
                    onToggleAllergy = viewModel::toggleAllergy,
                    onSaveGoal = viewModel::saveGoal,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
