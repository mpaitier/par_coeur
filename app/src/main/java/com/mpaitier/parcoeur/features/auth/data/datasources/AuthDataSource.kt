package com.mpaitier.parcoeur.features.auth.data.datasources

import com.mpaitier.parcoeur.features.auth.data.models.UserModel
import kotlinx.coroutines.flow.Flow

// Firebase Authentication in the app. Every function throws an AuthException
// when it fails.
interface AuthDataSource {
    val currentUser: Flow<UserModel?>

    suspend fun signInWithEmail(email: String, password: String): UserModel

    suspend fun signUpWithEmail(email: String, password: String): UserModel

    suspend fun signInWithGoogle(idToken: String): UserModel

    suspend fun linkPassword(password: String)

    suspend fun sendPasswordReset(email: String)

    fun signOut()

    suspend fun reloadUser()

    suspend fun sendEmailVerification()

    suspend fun reauthenticateWithPassword(password: String)

    suspend fun reauthenticateWithGoogle(idToken: String)

    suspend fun deleteUser()
}
