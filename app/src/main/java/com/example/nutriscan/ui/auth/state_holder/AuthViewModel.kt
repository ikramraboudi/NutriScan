package com.example.nutriscan.ui.auth.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutriscan.common.Resource
import com.example.nutriscan.domain.use_cases.GetCurrentUserUseCase
import com.example.nutriscan.domain.use_cases.LoginUserUseCase
import com.example.nutriscan.domain.use_cases.LogoutUseCase
import com.example.nutriscan.domain.use_cases.ObserveLanguageUseCase
import com.example.nutriscan.domain.use_cases.RegisterUserUseCase
import com.example.nutriscan.domain.use_cases.SetLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

/**
 * ViewModel contextuel gérant la session active, la connexion, l'inscription et la déconnexion.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val loginUserUseCase: LoginUserUseCase,
    private val registerUserUseCase: RegisterUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val observeLanguageUseCase: ObserveLanguageUseCase,
    private val setLanguageUseCase: SetLanguageUseCase
) : ViewModel() {

    private val _state = mutableStateOf(AuthState())
    val state: State<AuthState> = _state

    init {
        observeSession()
        observeLanguage()
    }

    /** Écoute la session active dans Room pour basculer entre Auth et App principale. */
    private fun observeSession() {
        getCurrentUserUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> Unit
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isCheckingSession = false,
                        currentUser = result.data
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isCheckingSession = false,
                        currentUser = null
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Synchronise le code langue courant avant même la connexion. */
    private fun observeLanguage() {
        observeLanguageUseCase().onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(languageCode = result.data ?: "fr")
            }
        }.launchIn(viewModelScope)
    }

    /** Change la langue sélectionnée depuis l'écran de connexion. */
    fun selectLanguage(languageCode: String) {
        _state.value = _state.value.copy(languageCode = languageCode)
        setLanguageUseCase(languageCode).launchIn(viewModelScope)
    }

    /** Met à jour le champ identifiant (pseudo ou email) et efface l'erreur. */
    fun onIdentifierChange(value: String) {
        _state.value = _state.value.copy(identifier = value, errorCode = null)
    }

    /** Met à jour le nom complet saisi à l'inscription. */
    fun onFullNameChange(value: String) {
        _state.value = _state.value.copy(fullName = value, errorCode = null)
    }

    /** Met à jour le pseudo saisi à l'inscription. */
    fun onUsernameChange(value: String) {
        _state.value = _state.value.copy(username = value, errorCode = null)
    }

    /** Met à jour l'email saisi à l'inscription. */
    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(email = value, errorCode = null)
    }

    /** Met à jour le champ mot de passe et efface l'erreur. */
    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, errorCode = null)
    }

    /** Met à jour la confirmation de mot de passe. */
    fun onConfirmPasswordChange(value: String) {
        _state.value = _state.value.copy(confirmPassword = value, errorCode = null)
    }

    /** Réinitialise les mots de passe saisis et les erreurs lors d'un changement d'écran. */
    fun clearFormErrors() {
        _state.value = _state.value.copy(
            password = "",
            confirmPassword = "",
            errorCode = null
        )
    }

    /** Lance la connexion utilisateur via LoginUserUseCase. */
    fun login() {
        val current = _state.value
        loginUserUseCase(
            identifier = current.identifier,
            password = current.password
        ).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true, errorCode = null)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        currentUser = result.data,
                        password = "",
                        confirmPassword = "",
                        errorCode = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorCode = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Lance l'inscription d'un nouveau compte isolé via RegisterUserUseCase. */
    fun register() {
        val current = _state.value
        registerUserUseCase(
            fullName = current.fullName,
            username = current.username,
            email = current.email,
            password = current.password,
            confirmPassword = current.confirmPassword
        ).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true, errorCode = null)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        currentUser = result.data,
                        password = "",
                        confirmPassword = "",
                        errorCode = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorCode = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    /** Déconnecte le compte courant sans effacer ses données locales. */
    fun logout() {
        logoutUseCase().onEach { result ->
            if (result is Resource.Success) {
                _state.value = _state.value.copy(
                    currentUser = null,
                    password = "",
                    confirmPassword = "",
                    errorCode = null,
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }
}
