package me.juangomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import me.juangomez.colombiaapp.data.repository.AuthRepository
import me.juangomez.colombiaapp.data.repository.PlacesRepository
import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.ui.components.MainTab
import java.util.UUID
import javax.inject.Inject

data class MyPlacesUiState(
    val places: List<Place> = emptyList(),
    val isUserAuthenticated: Boolean = false,
    val isSheetOpen: Boolean = false,
    val formState: PlaceFormUiState = PlaceFormUiState(),
    val feedbackMessage: String? = null
)

sealed interface MyPlacesEvent {
    data class OnPlaceClicked(val placeId: String) : MyPlacesEvent
    data object OnAddPlaceClicked : MyPlacesEvent
    data class OnTabSelected(val tab: MainTab) : MyPlacesEvent
    data object OnAuthActionClicked : MyPlacesEvent
    data class OnFormEvent(val formEvent: PlaceFormEvent) : MyPlacesEvent
    data object OnClearFeedback : MyPlacesEvent
}

sealed interface MyPlacesEffect {
    data class NavigateToDetail(val placeId: String) : MyPlacesEffect
    data object NavigateToCommunity : MyPlacesEffect
    data object NavigateToLogin : MyPlacesEffect
}

@HiltViewModel
class MyPlacesViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val isSheetOpen = MutableStateFlow(false)
    private val formState = MutableStateFlow(PlaceFormUiState())
    private val feedbackMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MyPlacesUiState> = combine(
        placesRepository.observeMyPlaces(),
        authRepository.currentUser,
        isSheetOpen,
        formState,
        feedbackMessage
    ) { places, currentUser, sheetOpen, form, message ->
        MyPlacesUiState(
            places = places,
            isUserAuthenticated = currentUser != null,
            isSheetOpen = sheetOpen,
            formState = form,
            feedbackMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MyPlacesUiState(
            isUserAuthenticated = authRepository.getCurrentUser() != null
        )
    )

    private val _effects = Channel<MyPlacesEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: MyPlacesEvent) {
        when (event) {
            is MyPlacesEvent.OnPlaceClicked -> {
                viewModelScope.launch {
                    _effects.send(MyPlacesEffect.NavigateToDetail(event.placeId))
                }
            }

            MyPlacesEvent.OnAddPlaceClicked -> {
                formState.value = PlaceFormUiState()
                isSheetOpen.value = true
            }

            is MyPlacesEvent.OnTabSelected -> {
                if (event.tab == MainTab.COMMUNITY) {
                    viewModelScope.launch {
                        _effects.send(MyPlacesEffect.NavigateToCommunity)
                    }
                }
            }

            MyPlacesEvent.OnAuthActionClicked -> {
                if (authRepository.getCurrentUser() != null) {
                    authRepository.signOut()
                }
                viewModelScope.launch {
                    _effects.send(MyPlacesEffect.NavigateToLogin)
                }
            }

            is MyPlacesEvent.OnFormEvent -> handleFormEvent(event.formEvent)

            MyPlacesEvent.OnClearFeedback -> {
                feedbackMessage.value = null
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

            PlaceFormEvent.OnSaveClicked -> saveNewPlace()
        }
    }

    private fun saveNewPlace() {
        val current = formState.value
        val parsedRating = current.ratingText
            .replace(',', '.')
            .toDoubleOrNull()
            ?.coerceIn(1.0, 5.0)
            ?: 4.5

        val newPlace = Place(
            id = current.editingPlaceId ?: UUID.randomUUID().toString(),
            name = current.name.trim().ifBlank { "Nuevo lugar en ${current.department}" },
            department = current.department,
            rating = parsedRating,
            review = current.review.trim().ifBlank { "Lugar recomendado en ${current.department}." },
            scene = current.scene,
            photoFileName = current.photoFileName,
            imageUri = current.imageUri,
            isSharedWithCommunity = current.isSharedWithCommunity
        )

        viewModelScope.launch {
            formState.update { it.copy(isSaving = true) }
            placesRepository.savePlace(newPlace)
                .onSuccess {
                    formState.update { it.copy(isSaving = false) }
                    isSheetOpen.value = false
                    feedbackMessage.value = "Lugar guardado en tu bitácora local."
                }
                .onFailure { error ->
                    formState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "No se pudo guardar el lugar."
                        )
                    }
                }
        }
    }
}
