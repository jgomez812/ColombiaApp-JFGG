package me.juangomez.colombiaapp.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import me.juangomez.colombiaapp.model.SampleData

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ColombiaDatabase : RoomDatabase() {
    abstract fun placeDao(): PlaceDao

    class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val now = System.currentTimeMillis()
            SampleData.initialPlaces.forEachIndexed { index, place ->
                val values = ContentValues().apply {
                    put("id", place.id)
                    put("name", place.name)
                    put("department", place.department)
                    put("rating", place.rating)
                    put("review", place.review)
                    put("scene", place.scene.name)
                    put("photoFileName", place.photoFileName)
                    put("imageUri", place.imageUri)
                    put("isSharedWithCommunity", if (place.isSharedWithCommunity) 1 else 0)
                    put("createdAt", now - (index * 1000L))
                }
                db.insert("places", SQLiteDatabase.CONFLICT_IGNORE, values)
            }
        }
    }
}
