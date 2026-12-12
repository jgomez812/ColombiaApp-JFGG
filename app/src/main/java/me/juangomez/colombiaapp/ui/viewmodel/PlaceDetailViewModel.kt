package me.juangomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.juangomez.colombiaapp.data.repository.PlacesRepository
import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.ui.components.MainTab
import me.juangomez.colombiaapp.ui.navigation.AppRoute
import javax.inject.Inject

data class PlaceDetailUiState(
    val place: Place? = null,
    val isLoading: Boolean = true,
    val isSharing: Boolean = false,
    val isSheetOpen: Boolean = false,
    val formState: PlaceFormUiState = PlaceFormUiState(),
    val feedbackMessage: String? = null
)

sealed interface PlaceDetailEvent {
    data object OnBackClicked : PlaceDetailEvent
    data object OnShareClicked : PlaceDetailEvent
    data object OnEditClicked : PlaceDetailEvent
    data object OnDeleteClicked : PlaceDetailEvent
    data class OnTabSelected(val tab: MainTab) : PlaceDetailEvent
    data class OnFormEvent(val formEvent: PlaceFormEvent) : PlaceDetailEvent
    data object OnClearFeedback : PlaceDetailEvent
}

sealed interface PlaceDetailEffect {
    data object NavigateBack : PlaceDetailEffect
    data object NavigateToMyPlaces : PlaceDetailEffect
    data object NavigateToCommunity : PlaceDetailEffect
}

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val placesRepository: PlacesRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<AppRoute.PlaceDetail>()

    private val isSharing = MutableStateFlow(false)
    private val isSheetOpen = MutableStateFlow(false)
    private val formState = MutableStateFlow(PlaceFormUiState())
    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PlaceDetailUiState> = combine(
        placesRepository.observePlaceById(route.placeId),
        isSharing,
        isSheetOpen,
        formState,
        feedbackMessage
    ) { place, sharing, sheetOpen, form, message ->
        PlaceDetailUiState(
            place = place,
            isLoading = false,
            isSharing = sharing,
            isSheetOpen = sheetOpen,
            formState = form,
            feedbackMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlaceDetailUiState()
    )

    private val _effects = Channel<PlaceDetailEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: PlaceDetailEvent) {
        when (event) {
            PlaceDetailEvent.OnBackClicked -> {
                viewModelScope.launch { _effects.send(PlaceDetailEffect.NavigateBack) }
            }

            PlaceDetailEvent.OnShareClicked -> shareCurrentPlace()

            PlaceDetailEvent.OnEditClicked -> {
                val currentPlace = uiState.value.place ?: return
                formState.value = PlaceFormUiState.fromPlace(currentPlace)
                isSheetOpen.value = true
            }

            PlaceDetailEvent.OnDeleteClicked -> deleteCurrentPlace()

            is PlaceDetailEvent.OnTabSelected -> {
                viewModelScope.launch {
                    if (event.tab == MainTab.COMMUNITY) {
                        _effects.send(PlaceDetailEffect.NavigateToCommunity)
                    } else {
                        _effects.send(PlaceDetailEffect.NavigateToMyPlaces)
                    }
                }
            }

            is PlaceDetailEvent.OnFormEvent -> handleFormEvent(event.formEvent)

            PlaceDetailEvent.OnClearFeedback -> {
                feedbackMessage.value = null
            }
        }
    }

    private fun shareCurrentPlace() {
        val currentPlace = uiState.value.place ?: return
        if (currentPlace.isSharedWithCommunity || isSharing.value) return

        viewModelScope.launch {
            isSharing.value = true
            placesRepository.sharePlaceWithCommunity(currentPlace)
                .onSuccess {
                    isSharing.value = false
                    feedbackMessage.value = "Sitio compartido con la comunidad."
                }
                .onFailure { error ->
                    isSharing.value = false
                    feedbackMessage.value = error.message
                        ?: "No se pudo compartir con la comunidad."
                }
        }
    }

    private fun deleteCurrentPlace() {
        val currentPlace = uiState.value.place ?: return
        viewModelScope.launch {
            placesRepository.deletePlace(currentPlace.id)
                .onSuccess {
                    _effects.send(PlaceDetailEffect.NavigateBack)
                }
                .onFailure { error ->
                    feedbackMessage.value = error.message ?: "No se pudo eliminar el lugar."
                }
        }
    }

    private fun handleFormEvent(formEvent: PlaceFormEvent) {
        when (formEvent) {
            is PlaceFormEvent.OnNameChanged -> {
                formState.update { it.copy(name = formEvent.name, errorMessage = null) }
            }

            is PlaceFormEvent.OnDepartmentChanged -> {
                formState.update { it.copy(department = formEvent.department) }
            }

            is PlaceFormEvent.OnRatingChanged -> {
                formState.update { it.copy(ratingText = formEvent.ratingText, errorMessage = null) }
            }

            is PlaceFormEvent.OnReviewChanged -> {
                formState.update { it.copy(review = formEvent.review) }
            }

            is PlaceFormEvent.OnPhotoSelected -> {
                formState.update {
                    it.copy(
                        imageUri = formEvent.uri,
                        photoFileName = formEvent.fileName
                    )
                }
            }

            PlaceFormEvent.OnDismiss -> {
                isSheetOpen.value = false
            }

            PlaceFormEvent.OnSaveClicked -> saveEditedPlace()
        }
    }

    private fun saveEditedPlace() {
        val existingPlace = uiState.value.place ?: return
        val current = formState.value
        val parsedRating = current.ratingText
            .replace(',', '.')
            .toDoubleOrNull()
            ?.coerceIn(1.0, 5.0)
            ?: existingPlace.rating

        val updated = existingPlace.copy(
            name = current.name.trim().ifBlank { existingPlace.name },
            department = current.department,
            rating = parsedRating,
            review = current.review.trim().ifBlank { existingPlace.review },
            photoFileName = current.photoFileName,
            imageUri = current.imageUri
        )

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true) }
            placesRepository.savePlace(updated)
                .onSuccess {
                    formState.update { it.copy(isSaving = false) }
                    isSheetOpen.value = false
                    feedbackMessage.value = "Cambios guardados en tu dispositivo."
                }
                .onFailure { error ->
                    formState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "No se pudieron guardar los cambios."
                        )
                    }
                }
        }
    }
}
