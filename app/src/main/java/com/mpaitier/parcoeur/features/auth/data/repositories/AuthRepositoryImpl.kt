package com.mpaitier.parcoeur.features.auth.data.repositories

import com.mpaitier.parcoeur.features.auth.data.datasources.AuthDataSource
import com.mpaitier.parcoeur.features.auth.data.mappers.toEntity
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import com.mpaitier.parcoeur.features.auth.domain.entities.User
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(private val dataSource: AuthDataSource) : AuthRepository {
    override val currentUser: Flow<User?> = dataSource.currentUser.map { it?.toEntity() }

    override suspend fun signInWithEmail(email: String, password: String): Result<User> =
        authResult { dataSource.signInWithEmail(email, password).toEntity() }

    override suspend fun signUpWithEmail(email: String, password: String): Result<User> =
        authResult { dataSource.signUpWithEmail(email, password).toEntity() }

    override suspend fun signInWithGoogle(idToken: String): Result<User> =
        authResult { dataSource.signInWithGoogle(idToken).toEntity() }

    override suspend fun linkPassword(password: String): Result<Unit> = authResult { dataSource.linkPassword(password) }

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        authResult { dataSource.sendPasswordReset(email) }

    override suspend fun signOut() = dataSource.signOut()

    override suspend fun refreshUser(): Result<Unit> = authResult { dataSource.reloadUser() }

    override suspend fun sendEmailVerification(): Result<Unit> = authResult { dataSource.sendEmailVerification() }

    override suspend fun reauthenticate(reauthentication: Reauthentication): Result<Unit> = authResult {
        when (reauthentication) {
            is Reauthentication.Password -> dataSource.reauthenticateWithPassword(reauthentication.password)
            is Reauthentication.Google -> dataSource.reauthenticateWithGoogle(reauthentication.idToken)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> = authResult { dataSource.deleteUser() }
}

// Like runCatching, but lets cancellation through and guarantees that every
// failure is an AuthException
private suspend fun <T> authResult(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: AuthException) {
    Result.failure(e)
} catch (e: Exception) {
    Result.failure(AuthException(AuthError.UNKNOWN, e))
}
