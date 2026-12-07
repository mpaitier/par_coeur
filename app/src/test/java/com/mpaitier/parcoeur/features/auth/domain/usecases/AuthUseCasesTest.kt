package com.mpaitier.parcoeur.features.auth.domain.usecases

import com.mpaitier.parcoeur.features.auth.FakeAuthRepository
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {
    private val repository = FakeAuthRepository()

    private fun Result<*>.authError(): AuthError? = (exceptionOrNull() as? AuthException)?.error

    @Test
    fun `sign in trims the email before calling the repository`() = runTest {
        val result = SignInWithEmailUseCase(repository)("  me@example.com ", "secret")

        assertTrue(result.isSuccess)
        assertEquals(listOf("signIn:me@example.com"), repository.calls)
    }

    @Test
    fun `sign in with an empty field fails without calling the repository`() = runTest {
        val result = SignInWithEmailUseCase(repository)("me@example.com", "")

        assertEquals(AuthError.INVALID_CREDENTIALS, result.authError())
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun `sign up refuses a malformed email`() = runTest {
        val signUp = SignUpWithEmailUseCase(repository)

        listOf("", "me", "me@", "@example.com", "me@example", "me@example.", "m e@example.com").forEach {
            assertEquals("for \"$it\"", AuthError.INVALID_EMAIL, signUp(it, "secret").authError())
        }
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun `sign up refuses a password shorter than the minimum`() = runTest {
        val result = SignUpWithEmailUseCase(repository)("me@example.com", "a".repeat(MIN_PASSWORD_LENGTH - 1))

        assertEquals(AuthError.WEAK_PASSWORD, result.authError())
        assertTrue(repository.calls.isEmpty())
    }

    @Test
    fun `sign up with valid fields signs the user in`() = runTest {
        val result = SignUpWithEmailUseCase(repository)("me@example.com", "secret")

        assertTrue(result.isSuccess)
        assertEquals("me@example.com", ObserveCurrentUserUseCase(repository)().first()?.email)
        assertTrue(result.getOrThrow().hasPassword)
    }

    @Test
    fun `password reset needs a valid email`() = runTest {
        val reset = SendPasswordResetUseCase(repository)

        assertEquals(AuthError.INVALID_EMAIL, reset("not an email").authError())
        assertTrue(reset(" me@example.com ").isSuccess)
        assertEquals(listOf("reset:me@example.com"), repository.calls)
    }

    @Test
    fun `sign out clears the current user`() = runTest {
        SignInWithGoogleUseCase(repository)("token")
        SignOutUseCase(repository)()

        assertNull(ObserveCurrentUserUseCase(repository)().first())
    }

    @Test
    fun `a linked password follows the same minimum length`() = runTest {
        val link = LinkPasswordUseCase(repository)

        assertEquals(AuthError.WEAK_PASSWORD, link("abc").authError())
        assertTrue(link("secret").isSuccess)
        assertEquals(listOf("linkPassword"), repository.calls)
    }
}
