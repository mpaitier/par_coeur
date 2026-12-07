package com.mpaitier.parcoeur.features.auth.domain.repositories

import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import kotlinx.coroutines.flow.Flow

// Failures are AuthException, so the screens can show the right message
interface AuthRepository {
    // null when signed out
    val currentUser: Flow<User?>

    suspend fun signInWithEmail(email: String, password: String): Result<User>

    // Also sends the verification email
    suspend fun signUpWithEmail(email: String, password: String): Result<User>

    suspend fun signInWithGoogle(idToken: String): Result<User>

    // Adds an email/password login to an account created with Google
    suspend fun linkPassword(password: String): Result<Unit>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun signOut()

    // Reads the account again from the server (email verified since...)
    suspend fun refreshUser(): Result<Unit>

    suspend fun sendEmailVerification(): Result<Unit>

    suspend fun reauthenticate(reauthentication: Reauthentication): Result<Unit>

    // Deletes the account itself, not the data: see DeleteAccountUseCase
    suspend fun deleteAccount(): Result<Unit>
}
