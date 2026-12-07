package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.repositories.UserDataRepository
import com.mpaitier.parcoeur.features.auth.FakeAuthRepository
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import com.mpaitier.parcoeur.features.auth.domain.entities.Reauthentication
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteAccountUseCaseTest {
    private val authRepository = FakeAuthRepository()
    private var dataFailure: AuthError? = null
    private val dataRepository = object : UserDataRepository {
        override suspend fun deleteAllData(): Result<Unit> {
            authRepository.calls += "deleteData"
            return dataFailure?.let { Result.failure(AuthException(it)) } ?: Result.success(Unit)
        }
    }
    private val deleteAccount = DeleteAccountUseCase(authRepository, dataRepository)

    @Test
    fun `reauthenticates, deletes the data, then the account`() = runTest {
        val result = deleteAccount(Reauthentication.Password("secret"))

        assertTrue(result.isSuccess)
        assertEquals(listOf("reauthenticate:Password", "deleteData", "deleteAccount"), authRepository.calls)
    }

    @Test
    fun `a failed reauthentication deletes nothing`() = runTest {
        authRepository.reauthenticationFailure = AuthException(AuthError.INVALID_CREDENTIALS)

        val result = deleteAccount(Reauthentication.Password("wrong"))

        assertEquals(AuthError.INVALID_CREDENTIALS, (result.exceptionOrNull() as? AuthException)?.error)
        assertEquals(listOf("reauthenticate:Password"), authRepository.calls)
    }

    @Test
    fun `the account is kept when the data could not be deleted`() = runTest {
        dataFailure = AuthError.NETWORK

        val result = deleteAccount(Reauthentication.Google("token"))

        assertEquals(AuthError.NETWORK, (result.exceptionOrNull() as? AuthException)?.error)
        assertEquals(listOf("reauthenticate:Google", "deleteData"), authRepository.calls)
    }
}
