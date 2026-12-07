package com.mpaitier.parcoeur.features.auth

import com.mpaitier.parcoeur.features.auth.domain.entities.AuthProvider
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Records the calls and signs in whoever asks
class FakeAuthRepository : AuthRepository {
    private val user = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = user

    val calls = mutableListOf<String>()

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        calls += "signIn:$email"
        return Result.success(signIn(email, AuthProvider.PASSWORD))
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        calls += "signUp:$email"
        return Result.success(signIn(email, AuthProvider.PASSWORD))
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        calls += "google:$idToken"
        return Result.success(signIn("google@example.com", AuthProvider.GOOGLE))
    }

    override suspend fun linkPassword(password: String): Result<Unit> {
        calls += "linkPassword"
        return Result.success(Unit)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        calls += "reset:$email"
        return Result.success(Unit)
    }

    override suspend fun signOut() {
        calls += "signOut"
        user.value = null
    }

    override suspend fun refreshUser(): Result<Unit> {
        calls += "refresh"
        return Result.success(Unit)
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        calls += "verification"
        return Result.success(Unit)
    }

    // Set to make the next reauthentication fail
    var reauthenticationFailure: Throwable? = null

    override suspend fun reauthenticate(reauthentication: Reauthentication): Result<Unit> {
        calls += "reauthenticate:${reauthentication::class.simpleName}"
        return reauthenticationFailure?.let { Result.failure(it) } ?: Result.success(Unit)
    }

    override suspend fun deleteAccount(): Result<Unit> {
        calls += "deleteAccount"
        user.value = null
        return Result.success(Unit)
    }

    private fun signIn(email: String, provider: AuthProvider): User =
        User(id = "user-1", email = email, isEmailVerified = false, providers = setOf(provider))
            .also { user.value = it }
}
