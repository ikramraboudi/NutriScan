package com.example.nutriscan.common

/**
 * Codes d'erreur standardisés pour l'authentification afin de permettre une traduction
 * fidèle dans la couche UI (Français, Anglais, Arabe).
 */
enum class AuthErrorCode {
    INVALID_FULL_NAME,
    INVALID_USERNAME,
    INVALID_EMAIL,
    WEAK_PASSWORD,
    PASSWORD_MISMATCH,
    ACCOUNT_ALREADY_EXISTS,
    EMPTY_IDENTIFIER,
    EMPTY_PASSWORD,
    INVALID_CREDENTIALS
}

/**
 * Exception métier levée lors d'un échec de validation ou d'authentification.
 */
class AuthException(
    val errorCode: AuthErrorCode,
    message: String = errorCode.name
) : Exception(message)
