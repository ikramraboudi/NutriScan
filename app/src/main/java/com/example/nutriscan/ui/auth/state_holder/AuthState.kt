package com.example.nutriscan.ui.auth.state_holder

import com.example.nutriscan.domain.models.User

/**
 * État immuable de l'authentification et de la session utilisateur.
 */
data class AuthState(
    val isCheckingSession: Boolean = true,
    val currentUser: User? = null,
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val identifier: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val languageCode: String = "fr",
    val isLoading: Boolean = false,
    val errorCode: String? = null
)
