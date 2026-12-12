package me.juangomez.colombiaapp.data.repository

import kotlinx.coroutines.flow.Flow
import me.juangomez.colombiaapp.model.AuthUser

interface AuthRepository {
    val currentUser: Flow<AuthUser?>
    fun getCurrentUser(): AuthUser?
    suspend fun signIn(email: String, password: String): Result<AuthUser>
    suspend fun register(
        name: String,
        department: String,
        email: String,
        password: String
    ): Result<AuthUser>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun signOut()
}
