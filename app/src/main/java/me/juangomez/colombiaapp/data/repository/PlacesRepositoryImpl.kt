package me.juangomez.colombiaapp.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import me.juangomez.colombiaapp.data.local.PlaceDao
import me.juangomez.colombiaapp.data.local.toDomain
import me.juangomez.colombiaapp.data.local.toEntity
import me.juangomez.colombiaapp.model.CommunityPost
import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.model.PlaceScene
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlacesRepositoryImpl @Inject constructor(
    private val placeDao: PlaceDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : PlacesRepository {

    override fun observeMyPlaces(): Flow<List<Place>> {
        return placeDao.observePlaces().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observePlaceById(placeId: String): Flow<Place?> {
        return placeDao.observePlaceById(placeId).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun savePlace(place: Place): Result<Unit> {
        return try {
            val existingCreatedAt = placeDao.getPlaceById(place.id)?.createdAt
                ?: System.currentTimeMillis()
            placeDao.upsertPlace(place.toEntity(createdAt = existingCreatedAt))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePlace(placeId: String): Result<Unit> {
        return try {
            placeDao.deletePlaceById(placeId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeCommunityPosts(): Flow<Result<List<CommunityPost>>> = callbackFlow {
        val listenerRegistration = firestore.collection(COMMUNITY_COLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(Exception(mapFirestoreError(error))))
                    return@addSnapshotListener
                }
                if (snapshot == null) {
                    return@addSnapshotListener
                }
                if (snapshot.isEmpty && snapshot.metadata.isFromCache) {
                    trySend(
                        Result.failure(
                            Exception("Sin conexión a internet. Conéctate para cargar los aportes de la comunidad.")
                        )
                    )
                    return@addSnapshotListener
                }
                val posts = snapshot.documents.mapNotNull { doc ->
                    val placeName = doc.getString("placeName") ?: return@mapNotNull null
                    val department = doc.getString("department").orEmpty()
                    val authorName = doc.getString("authorName") ?: "Viajero"
                    val review = doc.getString("review").orEmpty()
                    val rating = doc.getDouble("rating") ?: 4.5
                    val sceneName = doc.getString("scene") ?: PlaceScene.GUATAPE.name
                    val scene = runCatching { PlaceScene.valueOf(sceneName) }
                        .getOrDefault(PlaceScene.GUATAPE)
                    val timestamp = doc.getTimestamp("createdAt")
                    CommunityPost(
                        id = doc.id,
                        authorName = authorName,
                        timeAgo = formatRelativeTime(timestamp),
                        placeName = placeName,
                        department = department,
                        rating = rating,
                        review = review,
                        scene = scene
                    )
                }
                trySend(Result.success(posts))
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override suspend fun sharePlaceWithCommunity(place: Place): Result<Unit> {
        val currentUser = firebaseAuth.currentUser
            ?: return Result.failure(
                IllegalStateException("Inicia sesión con tu cuenta para compartir en la comunidad.")
            )

        return try {
            val authorName = currentUser.displayName?.takeIf { it.isNotBlank() }
                ?: currentUser.email?.substringBefore("@")
                    ?.replaceFirstChar { it.uppercase() }
                ?: "Viajero"

            val postPayload = hashMapOf(
                "authorId" to currentUser.uid,
                "authorName" to authorName,
                "placeId" to place.id,
                "placeName" to place.name,
                "department" to place.department,
                "rating" to place.rating,
                "review" to place.review,
                "scene" to place.scene.name,
                "photoFileName" to place.photoFileName,
                "createdAt" to FieldValue.serverTimestamp()
            )

            withTimeout(10_000L) {
                firestore.collection(COMMUNITY_COLLECTION)
                    .add(postPayload)
                    .await()
            }
            placeDao.markAsShared(place.id)
            Result.success(Unit)
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseFirestoreException -> mapFirestoreError(e)
                is kotlinx.coroutines.TimeoutCancellationException ->
                    "No se pudo conectar con Firestore. Verifica tu conexión a internet."
                else -> e.localizedMessage ?: "No se pudo compartir el sitio con la comunidad."
            }
            Result.failure(Exception(message))
        }
    }

    private fun mapFirestoreError(error: FirebaseFirestoreException): String {
        return when (error.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Inicia sesión o revisa los permisos de Firestore para acceder a la comunidad."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Comunidad no disponible sin conexión a internet."
            else -> error.localizedMessage ?: "Error al comunicarse con la comunidad."
        }
    }

    private fun formatRelativeTime(timestamp: Timestamp?): String {
        if (timestamp == null) return "Ahora"
        val diffMillis = (System.currentTimeMillis() - timestamp.toDate().time).coerceAtLeast(0L)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis)
        val hours = TimeUnit.MILLISECONDS.toHours(diffMillis)
        val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
        return when {
            minutes < 5 -> "Ahora"
            hours < 24 -> "Hoy"
            days == 1L -> "Ayer"
            else -> "Hace $days d"
        }
    }

    private companion object {
        const val COMMUNITY_COLLECTION = "community_places"
    }
}
