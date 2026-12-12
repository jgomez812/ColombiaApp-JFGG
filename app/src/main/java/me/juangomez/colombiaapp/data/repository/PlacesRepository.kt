package me.juangomez.colombiaapp.data.repository

import kotlinx.coroutines.flow.Flow
import me.juangomez.colombiaapp.model.CommunityPost
import me.juangomez.colombiaapp.model.Place

interface PlacesRepository {
    // Local (Room - disponible sin conexión a internet)
    fun observeMyPlaces(): Flow<List<Place>>
    fun observePlaceById(placeId: String): Flow<Place?>
    suspend fun savePlace(place: Place): Result<Unit>
    suspend fun deletePlace(placeId: String): Result<Unit>

    // Remoto (Cloud Firestore - Comunidad)
    fun observeCommunityPosts(): Flow<Result<List<CommunityPost>>>
    suspend fun sharePlaceWithCommunity(place: Place): Result<Unit>
}
