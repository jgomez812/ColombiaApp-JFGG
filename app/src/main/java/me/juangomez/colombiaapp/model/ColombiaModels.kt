package me.juangomez.colombiaapp.model

import java.util.UUID

enum class PlaceScene {
    GUATAPE,
    GETSEMANI,
    JARDIN,
    COCORA,
    VILLA_DE_LEYVA
}

data class Place(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val department: String,
    val rating: Double,
    val review: String,
    val scene: PlaceScene = PlaceScene.GUATAPE,
    val photoFileName: String = "foto_lugar.jpg",
    val imageUri: String? = null,
    val isSharedWithCommunity: Boolean = false
)

data class CommunityPost(
    val id: String = UUID.randomUUID().toString(),
    val authorName: String,
    val timeAgo: String,
    val placeName: String,
    val department: String,
    val rating: Double,
    val review: String,
    val scene: PlaceScene,
    val imageUri: String? = null
)

data class AuthUser(
    val uid: String,
    val name: String,
    val email: String
)

val ColombianDepartments = listOf(
    "Antioquia",
    "Atlántico",
    "Bogotá D.C.",
    "Bolívar",
    "Boyacá",
    "Caldas",
    "Cauca",
    "Cundinamarca",
    "Huila",
    "Magdalena",
    "Meta",
    "Nariño",
    "Quindío",
    "Risaralda",
    "Santander",
    "Tolima",
    "Valle del Cauca"
)

object SampleData {
    val initialPlaces = listOf(
        Place(
            id = "1",
            name = "Piedra del Peñol, Guatapé",
            department = "Antioquia",
            rating = 4.9,
            review = "Subir los 700 escalones vale cada segundo por la vista panorámica del embalse y las islas verdes al atardecer.",
            scene = PlaceScene.GUATAPE,
            photoFileName = "guatape_piedra.jpg",
            isSharedWithCommunity = false
        ),
        Place(
            id = "2",
            name = "Calles de Getsemaní",
            department = "Bolívar",
            rating = 4.8,
            review = "Callejones llenos de murales, música en vivo, sombrillas de colores y una brisa caribeña inolvidable.",
            scene = PlaceScene.GETSEMANI,
            photoFileName = "getsemani_cartagena.jpg",
            isSharedWithCommunity = true
        ),
        Place(
            id = "3",
            name = "Parque Principal de Jardín",
            department = "Antioquia",
            rating = 4.7,
            review = "Balcones coloridos frente a la basílica rodeada de montañas cafeteras y el mejor tinto de la tarde.",
            scene = PlaceScene.JARDIN,
            photoFileName = "jardin_parque.jpg",
            isSharedWithCommunity = false
        ),
        Place(
            id = "4",
            name = "Valle de Cocora, Salento",
            department = "Quindío",
            rating = 5.0,
            review = "Caminar entre las palmas de cera más altas del mundo cubiertas de neblina es una experiencia mágica.",
            scene = PlaceScene.COCORA,
            photoFileName = "valle_cocora.jpg",
            isSharedWithCommunity = true
        )
    )

    val initialCommunityPosts = listOf(
        CommunityPost(
            id = "c1",
            authorName = "Camila Restrepo",
            timeAgo = "Hoy",
            placeName = "Plaza Mayor de Villa de Leyva",
            department = "Boyacá",
            rating = 4.9,
            review = "Una de las plazas empedradas más grandes de América, rodeada de arquitectura colonial y montañas.",
            scene = PlaceScene.VILLA_DE_LEYVA
        ),
        CommunityPost(
            id = "c2",
            authorName = "Mateo Valencia",
            timeAgo = "Ayer",
            placeName = "Calles de Getsemaní",
            department = "Bolívar",
            rating = 4.8,
            review = "Callejones llenos de murales, música en vivo, sombrillas de colores y una brisa caribeña inolvidable.",
            scene = PlaceScene.GETSEMANI
        ),
        CommunityPost(
            id = "c3",
            authorName = "Camila Restrepo",
            timeAgo = "Hace 3 d",
            placeName = "Valle de Cocora, Salento",
            department = "Quindío",
            rating = 5.0,
            review = "Caminar entre las palmas de cera más altas del mundo cubiertas de neblina es una experiencia mágica.",
            scene = PlaceScene.COCORA
        )
    )
}
