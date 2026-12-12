package me.juangomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.juangomez.colombiaapp.data.repository.AuthRepository
import me.juangomez.colombiaapp.data.repository.PlacesRepository
import me.juangomez.colombiaapp.model.CommunityPost
import me.juangomez.colombiaapp.ui.components.MainTab
import javax.inject.Inject

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val isLoading: Boolean = true,
    val isUserAuthenticated: Boolean = false,
    val errorMessage: String? = null
)

sealed interface CommunityEvent {
    data class OnTabSelected(val tab: MainTab) : CommunityEvent
    data object OnRetryClicked : CommunityEvent
    data object OnGoToLoginClicked : CommunityEvent
}

sealed interface CommunityEffect {
    data object NavigateToMyPlaces : CommunityEffect
    data object NavigateToLogin : CommunityEffect
}

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CommunityUiState(isUserAuthenticated = authRepository.getCurrentUser() != null)
    )
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CommunityEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var communityJob: Job? = null

    init {
        observeAuth()
        observeCommunity()
    }

    private fun observeAuth() {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.update { it.copy(isUserAuthenticated = user != null) }
            }
        }
    }

    private fun observeCommunity() {
        communityJob?.cancel()
        communityJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            placesRepository.observeCommunityPosts().collect { result ->
                result.onSuccess { posts ->
                    _uiState.update {
                        it.copy(
                            posts = posts,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }.onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar la comunidad."
                        )
                    }
                }
            }
        }
    }

    fun onEvent(event: CommunityEvent) {
        when (event) {
            is CommunityEvent.OnTabSelected -> {
                if (event.tab == MainTab.MY_PLACES) {
                    viewModelScope.launch {
                        _effects.send(CommunityEffect.NavigateToMyPlaces)
                    }
                }
            }

            CommunityEvent.OnRetryClicked -> observeCommunity()

            CommunityEvent.OnGoToLoginClicked -> {
                viewModelScope.launch {
                    _effects.send(CommunityEffect.NavigateToLogin)
                }
            }
        }
    }
}
