package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameError
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameException
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileUseCasesTest {
    // Usernames reserved by other users
    private val takenUsernames = mutableSetOf("Mathias")

    private val repository = object : ProfileRepository {
        override val profile = MutableStateFlow(Profile())
        override val needsSetup = profile.map { it.username.isEmpty() }

        // Keeps the username, like the merge done by Firestore
        override suspend fun saveProfile(profile: Profile) {
            this.profile.value = profile.copy(username = this.profile.value.username)
        }

        override suspend fun claimUsername(username: String): Result<Unit> {
            if (username in takenUsernames) return Result.failure(UsernameException(UsernameError.TAKEN))
            profile.value = profile.value.copy(username = username)
            return Result.success(Unit)
        }
    }

    private val schoolRepository = object : SchoolRepository {
        override val schools = MutableStateFlow(emptyList<String>())

        override suspend fun addSchool(name: String) {
            schools.value += name
        }
    }

    private val save = SaveProfileUseCase(repository, schoolRepository)
    private val claim = ClaimUsernameUseCase(repository)

    @Test
    fun `the profile starts empty`() = runTest {
        assertEquals(Profile(), GetProfileUseCase(repository)().first())
    }

    @Test
    fun `saved fields are trimmed and keep the username`() = runTest {
        claim("Lea")
        save("  ISEN Nantes ", " M2 2026")

        assertEquals(Profile("Lea", "ISEN Nantes", "M2 2026"), GetProfileUseCase(repository)().first())
    }

    @Test
    fun `the school joins the shared list, an empty one does not`() = runTest {
        save("", "")
        assertEquals(emptyList<String>(), schoolRepository.schools.value)

        save(" ISEN Nantes ", "")
        assertEquals(listOf("ISEN Nantes"), schoolRepository.schools.value)
    }

    @Test
    fun `the profile step lasts until a username is chosen`() = runTest {
        save("ISEN Nantes", "M2")
        assertEquals(true, ObserveProfileSetupUseCase(repository)().first())

        claim(" Lea ")
        assertEquals(false, ObserveProfileSetupUseCase(repository)().first())
        assertEquals("Lea", repository.profile.value.username)
    }

    @Test
    fun `a username taken by someone else is refused, but the case makes another one`() = runTest {
        val taken = claim("Mathias")
        assertEquals(UsernameError.TAKEN, (taken.exceptionOrNull() as UsernameException).error)

        assertTrue(claim("mathias").isSuccess)
        assertEquals("mathias", repository.profile.value.username)
    }

    @Test
    fun `an invalid username never reaches the server`() = runTest {
        takenUsernames.clear()

        val result = claim("é")

        assertEquals(UsernameError.TOO_SHORT, (result.exceptionOrNull() as UsernameException).error)
        assertEquals("", repository.profile.value.username)
    }

    @Test
    fun `usernames have 3 to 20 letters without accents, digits, underscores, dots or hyphens`() {
        assertEquals(null, validateUsername("Ma_th.ias-44"))
        assertEquals(UsernameError.TOO_SHORT, validateUsername("ab"))
        assertEquals(UsernameError.TOO_LONG, validateUsername("a".repeat(21)))
        assertEquals(UsernameError.INVALID_CHARACTERS, validateUsername("Léa"))
        assertEquals(UsernameError.INVALID_CHARACTERS, validateUsername("my name"))
        assertEquals(UsernameError.INVALID_CHARACTERS, validateUsername("a/b"))
    }
}
