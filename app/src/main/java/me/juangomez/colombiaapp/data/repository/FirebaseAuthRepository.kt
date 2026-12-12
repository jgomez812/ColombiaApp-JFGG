package me.juangomez.colombiaapp.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import me.juangomez.colombiaapp.model.AuthUser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.toAuthUser())
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    override fun getCurrentUser(): AuthUser? = firebaseAuth.currentUser?.toAuthUser()

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user?.toAuthUser()
                ?: return Result.failure(IllegalStateException("No se pudo obtener el usuario."))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    override suspend fun register(
        name: String,
        department: String,
        email: String,
        password: String
    ): Result<AuthUser> {
        return try {
            val cleanName = name.trim()
            val cleanEmail = email.trim()
            val result = firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = result.user
                ?: return Result.failure(IllegalStateException("No se pudo crear la cuenta."))

            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            val userProfile = hashMapOf(
                "uid" to firebaseUser.uid,
                "name" to cleanName,
                "department" to department,
                "email" to cleanEmail,
                "createdAt" to FieldValue.serverTimestamp()
            )
            withTimeoutOrNull(5_000L) {
                firestore.collection("users")
                    .document(firebaseUser.uid)
                    .set(userProfile)
                    .await()
            }

            Result.success(
                AuthUser(
                    uid = firebaseUser.uid,
                    name = cleanName.ifBlank { cleanEmail.substringBefore("@") },
                    email = cleanEmail
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(mapAuthError(e)))
        }
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    private fun FirebaseUser.toAuthUser(): AuthUser {
        val fallbackName = email?.substringBefore("@")
            ?.replaceFirstChar { it.uppercase() }
            ?: "Viajero"
        return AuthUser(
            uid = uid,
            name = displayName?.takeIf { it.isNotBlank() } ?: fallbackName,
            email = email.orEmpty()
        )
    }

    private fun mapAuthError(exception: Exception): String {
        if (exception is FirebaseNetworkException) {
            return "Sin conexión a internet. Verifica tu red o continúa en modo sin conexión."
        }
        return when ((exception as? FirebaseAuthException)?.errorCode) {
            "ERROR_INVALID_EMAIL" -> "El correo electrónico no tiene un formato válido."
            "ERROR_USER_NOT_FOUND", "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" ->
                "Correo o contraseña incorrectos."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Ya existe una cuenta registrada con este correo."
            "ERROR_WEAK_PASSWORD" -> "La contraseña debe tener al menos 6 caracteres."
            "ERROR_USER_DISABLED" -> "Esta cuenta ha sido deshabilitada."
            "ERROR_TOO_MANY_REQUESTS" -> "Demasiados intentos. Intenta de nuevo en unos minutos."
            else -> exception.localizedMessage ?: "Ocurrió un error al autenticar con Firebase."
        }
    }
}
