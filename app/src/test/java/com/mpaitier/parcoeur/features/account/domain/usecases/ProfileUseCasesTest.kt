package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileUseCasesTest {
    private val repository = object : ProfileRepository {
        override val profile = MutableStateFlow(Profile())
        override val needsSetup = MutableStateFlow<Boolean?>(true)

        override suspend fun saveProfile(profile: Profile) {
            this.profile.value = profile
            needsSetup.value = false
        }
    }

    private val schoolRepository = object : SchoolRepository {
        override val schools = MutableStateFlow(emptyList<String>())

        override suspend fun addSchool(name: String) {
            schools.value += name
        }
    }

    private val save = SaveProfileUseCase(repository, schoolRepository)

    @Test
    fun `the profile starts empty`() = runTest {
        assertEquals(Profile(), GetProfileUseCase(repository)().first())
    }

    @Test
    fun `saved fields are trimmed`() = runTest {
        save("  ISEN Nantes ", " M2 2026")

        assertEquals(Profile(school = "ISEN Nantes", promo = "M2 2026"), GetProfileUseCase(repository)().first())
    }

    @Test
    fun `the school joins the shared list, an empty one does not`() = runTest {
        save("", "")
        assertEquals(emptyList<String>(), schoolRepository.schools.value)

        save(" ISEN Nantes ", "")
        assertEquals(listOf("ISEN Nantes"), schoolRepository.schools.value)
    }

    @Test
    fun `saving a profile, even empty, ends the profile step`() = runTest {
        save("", "")

        assertEquals(false, ObserveProfileSetupUseCase(repository)().first())
    }
}
