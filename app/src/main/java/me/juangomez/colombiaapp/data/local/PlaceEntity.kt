package me.juangomez.colombiaapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import me.juangomez.colombiaapp.model.Place
import me.juangomez.colombiaapp.model.PlaceScene

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val department: String,
    val rating: Double,
    val review: String,
    val scene: String,
    val photoFileName: String,
    val imageUri: String?,
    val isSharedWithCommunity: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

fun PlaceEntity.toDomain(): Place = Place(
    id = id,
    name = name,
    department = department,
    rating = rating,
    review = review,
    scene = runCatching { PlaceScene.valueOf(scene) }.getOrDefault(PlaceScene.GUATAPE),
    photoFileName = photoFileName,
    imageUri = imageUri,
    isSharedWithCommunity = isSharedWithCommunity
)

fun Place.toEntity(createdAt: Long = System.currentTimeMillis()): PlaceEntity = PlaceEntity(
    id = id,
    name = name,
    department = department,
    rating = rating,
    review = review,
    scene = scene.name,
    photoFileName = photoFileName,
    imageUri = imageUri,
    isSharedWithCommunity = isSharedWithCommunity,
    createdAt = createdAt
)
