package me.juangomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.juangomez.colombiaapp.data.repository.AuthRepository
import javax.inject.Inject

data class LoginUiState(
    val email: String = "camila@parche.co",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

sealed interface LoginEvent {
    data class OnEmailChanged(val email: String) : LoginEvent
    data class OnPasswordChanged(val password: String) : LoginEvent
    data object OnTogglePasswordVisibility : LoginEvent
    data object OnSubmitLogin : LoginEvent
    data object OnForgotPasswordClicked : LoginEvent
    data object OnRegisterClicked : LoginEvent
    data object OnContinueOfflineClicked : LoginEvent
    data object OnClearMessages : LoginEvent
}

sealed interface LoginEffect {
    data object NavigateToMyPlaces : LoginEffect
    data object NavigateToRegister : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.OnEmailChanged -> {
                _uiState.update { it.copy(email = event.email, errorMessage = null, infoMessage = null) }
            }

            is LoginEvent.OnPasswordChanged -> {
                _uiState.update { it.copy(password = event.password, errorMessage = null, infoMessage = null) }
            }

            LoginEvent.OnTogglePasswordVisibility -> {
                _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
            }

            LoginEvent.OnSubmitLogin -> submitLogin()

            LoginEvent.OnForgotPasswordClicked -> sendPasswordReset()

            LoginEvent.OnRegisterClicked -> {
                viewModelScope.launch {
                    _effects.send(LoginEffect.NavigateToRegister)
                }
            }

            LoginEvent.OnContinueOfflineClicked -> {
                viewModelScope.launch {
                    _effects.send(LoginEffect.NavigateToMyPlaces)
                }
            }

            LoginEvent.OnClearMessages -> {
                _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
            }
        }
    }

    private fun submitLogin() {
        val current = _uiState.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Ingresa tu correo electrónico y contraseña.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.signIn(current.email, current.password)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _effects.send(LoginEffect.NavigateToMyPlaces)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al iniciar sesión."
                    )
                }
            }
        }
    }

    private fun sendPasswordReset() {
        val email = _uiState.value.email.trim()
        if (email.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Escribe tu correo electrónico para enviarte la recuperación.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val result = authRepository.sendPasswordReset(email)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        infoMessage = "Enviamos un enlace de recuperación a $email."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "No se pudo enviar el correo de recuperación."
                    )
                }
            }
        }
    }
}
