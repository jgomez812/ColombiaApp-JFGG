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

data class RegisterUiState(
    val fullName: String = "",
    val department: String = "Antioquia",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface RegisterEvent {
    data class OnFullNameChanged(val fullName: String) : RegisterEvent
    data class OnDepartmentChanged(val department: String) : RegisterEvent
    data class OnEmailChanged(val email: String) : RegisterEvent
    data class OnPasswordChanged(val password: String) : RegisterEvent
    data object OnTogglePasswordVisibility : RegisterEvent
    data object OnSubmitRegister : RegisterEvent
    data object OnNavigateToLoginClicked : RegisterEvent
}

sealed interface RegisterEffect {
    data object NavigateToMyPlaces : RegisterEffect
    data object NavigateBackToLogin : RegisterEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.OnFullNameChanged -> {
                _uiState.update { it.copy(fullName = event.fullName, errorMessage = null) }
            }

            is RegisterEvent.OnDepartmentChanged -> {
                _uiState.update { it.copy(department = event.department, errorMessage = null) }
            }

            is RegisterEvent.OnEmailChanged -> {
                _uiState.update { it.copy(email = event.email, errorMessage = null) }
            }

            is RegisterEvent.OnPasswordChanged -> {
                _uiState.update { it.copy(password = event.password, errorMessage = null) }
            }

            RegisterEvent.OnTogglePasswordVisibility -> {
                _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
            }

            RegisterEvent.OnSubmitRegister -> submitRegister()

            RegisterEvent.OnNavigateToLoginClicked -> {
                viewModelScope.launch {
                    _effects.send(RegisterEffect.NavigateBackToLogin)
                }
            }
        }
    }

    private fun submitRegister() {
        val current = _uiState.value
        if (current.fullName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu nombre completo.") }
            return
        }
        if (current.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Ingresa tu correo electrónico.") }
            return
        }
        if (current.password.length < 8) {
            _uiState.update { it.copy(errorMessage = "La contraseña debe tener al menos 8 caracteres.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(
                name = current.fullName,
                department = current.department,
                email = current.email,
                password = current.password
            )
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
                _effects.send(RegisterEffect.NavigateToMyPlaces)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "No se pudo crear la cuenta."
                    )
                }
            }
        }
    }
}
