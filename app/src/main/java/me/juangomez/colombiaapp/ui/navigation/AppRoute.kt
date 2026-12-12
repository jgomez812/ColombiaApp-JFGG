package me.juangomez.colombiaapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Register : AppRoute

    @Serializable
    data object MyPlaces : AppRoute

    @Serializable
    data object Community : AppRoute

    @Serializable
    data class PlaceDetail(val placeId: String) : AppRoute
}
