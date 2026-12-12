package me.juangomez.colombiaapp.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import me.juangomez.colombiaapp.data.local.ColombiaDatabase
import me.juangomez.colombiaapp.data.local.PlaceDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideColombiaDatabase(
        @ApplicationContext context: Context
    ): ColombiaDatabase {
        return Room.databaseBuilder(
            context,
            ColombiaDatabase::class.java,
            "colombia_app.db"
        )
            .addCallback(ColombiaDatabase.SeedCallback())
            .build()
    }

    @Provides
    @Singleton
    fun providePlaceDao(database: ColombiaDatabase): PlaceDao {
        return database.placeDao()
    }
}
