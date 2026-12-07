package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileUseCasesTest {
    private val repository = object : ProfileRepository {
        override val profile = MutableStateFlow(Profile())

        override suspend fun saveProfile(profile: Profile) {
            this.profile.value = profile
        }
    }

    @Test
    fun `the profile starts empty`() = runTest {
        assertEquals(Profile(), GetProfileUseCase(repository)().first())
    }

    @Test
    fun `saved fields are trimmed`() = runTest {
        SaveProfileUseCase(repository)("  ISEN Nantes ", " M2 2026")

        assertEquals(Profile(school = "ISEN Nantes", promo = "M2 2026"), GetProfileUseCase(repository)().first())
    }
}
