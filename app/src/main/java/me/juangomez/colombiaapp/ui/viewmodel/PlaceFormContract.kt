package me.juangomez.colombiaapp.ui.viewmodel

import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.model.PlaceScene

data class PlaceFormUiState(
    val editingPlaceId: String? = null,
    val isSharedWithCommunity: Boolean = false,
    val name: String = "",
    val department: String = "Antioquia",
    val ratingText: String = "4,9",
    val review: String = "",
    val scene: PlaceScene = PlaceScene.GUATAPE,
    val photoFileName: String = "nuevo_sitio.jpg",
    val imageUri: String? = null,
    val errorMessage: String? = null,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = editingPlaceId != null

    companion object {
        fun fromPlace(place: Place): PlaceFormUiState = PlaceFormUiState(
            editingPlaceId = place.id,
            isSharedWithCommunity = place.isSharedWithCommunity,
            name = place.name,
            department = place.department,
            ratingText = place.rating.toString().replace('.', ','),
            review = place.review,
            scene = place.scene,
            photoFileName = place.photoFileName,
            imageUri = place.imageUri
        )
    }
}

sealed interface PlaceFormEvent {
    data class OnNameChanged(val name: String) : PlaceFormEvent
    data class OnDepartmentChanged(val department: String) : PlaceFormEvent
    data class OnRatingChanged(val ratingText: String) : PlaceFormEvent
    data class OnReviewChanged(val review: String) : PlaceFormEvent
    data class OnPhotoSelected(val uri: String, val fileName: String) : PlaceFormEvent
    data object OnSaveClicked : PlaceFormEvent
    data object OnDismiss : PlaceFormEvent
}
