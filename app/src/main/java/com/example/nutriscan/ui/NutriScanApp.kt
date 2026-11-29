package com.example.nutriscan.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutriscan.common.NetworkConnectivityObserver
import com.example.nutriscan.ui.auth.state_holder.AuthViewModel
import com.example.nutriscan.ui.auth.ui_elements.LoginScreen
import com.example.nutriscan.ui.auth.ui_elements.RegisterScreen
import com.example.nutriscan.ui.components.OfflineBanner
import com.example.nutriscan.ui.navigation.NutriBottomBar
import com.example.nutriscan.ui.navigation.NutriScanNavHost
import com.example.nutriscan.ui.theme.PrimaryGreen

/**
 * Composant racine de l'application NutriScan contenant le contrôle de session,
 * la structure Scaffold, la bannière hors ligne, la barre inférieure et les graphes de navigation.
 */
@Composable
fun NutriScanApp(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.state
    var showWelcomeSplash by rememberSaveable { mutableStateOf(true) }

    Crossfade(
        targetState = showWelcomeSplash,
        label = "splash_gate"
    ) { showingSplash ->
        if (showingSplash) {
            SplashScreen(
                onGetStarted = { showWelcomeSplash = false }
            )
            return@Crossfade
        }

        if (authState.isCheckingSession) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
            return@Crossfade
        }

        val activeUser = authState.currentUser
        if (activeUser == null) {
            val authNavController = rememberNavController()
            NavHost(
                navController = authNavController,
                startDestination = Screen.Login.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Login.route) {
                    LoginScreen(
                        state = authState,
                        onIdentifierChange = authViewModel::onIdentifierChange,
                        onPasswordChange = authViewModel::onPasswordChange,
                        onSelectLanguage = authViewModel::selectLanguage,
                        onLoginClick = authViewModel::login,
                        onNavigateToRegister = {
                            authViewModel.clearFormErrors()
                            authNavController.navigate(Screen.Register.route)
                        }
                    )
                }
                composable(Screen.Register.route) {
                    RegisterScreen(
                        state = authState,
                        onFullNameChange = authViewModel::onFullNameChange,
                        onUsernameChange = authViewModel::onUsernameChange,
                        onEmailChange = authViewModel::onEmailChange,
                        onPasswordChange = authViewModel::onPasswordChange,
                        onConfirmPasswordChange = authViewModel::onConfirmPasswordChange,
                        onRegisterClick = authViewModel::register,
                        onNavigateToLogin = {
                            authViewModel.clearFormErrors()
                            authNavController.popBackStack()
                        }
                    )
                }
            }
            return@Crossfade
        }

        // key(activeUser.userId) force la recréation des ViewModels contextuels lors d'un changement de compte
        key(activeUser.userId) {
            val context = LocalContext.current
            val connectivityObserver = remember { NetworkConnectivityObserver(context) }
            val isOnline by connectivityObserver.isOnline.collectAsState(initial = true)

            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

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
                    onLogout = authViewModel::logout,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
