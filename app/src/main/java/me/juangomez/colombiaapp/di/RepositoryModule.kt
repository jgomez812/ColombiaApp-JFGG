package me.juangomez.colombiaapp.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.juangomez.colombiaapp.data.repository.AuthRepository
import me.juangomez.colombiaapp.data.repository.FirebaseAuthRepository
import me.juangomez.colombiaapp.data.repository.PlacesRepository
import me.juangomez.colombiaapp.data.repository.PlacesRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPlacesRepository(
        impl: PlacesRepositoryImpl
    ): PlacesRepository
}
