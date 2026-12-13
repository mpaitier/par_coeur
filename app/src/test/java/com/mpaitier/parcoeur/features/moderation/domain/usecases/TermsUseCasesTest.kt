package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.entities.TermsOfUse
import com.mpaitier.parcoeur.features.moderation.domain.repositories.TermsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TermsUseCasesTest {
    private class FakeTermsRepository(version: Int?) : TermsRepository {
        override val acceptedVersion = MutableStateFlow(version)

        override suspend fun accept(version: Int) {
            acceptedVersion.value = version
        }
    }

    @Test
    fun `nothing is decided while the accepted version is unknown`() = runTest {
        assertNull(ObserveTermsAcceptanceUseCase(FakeTermsRepository(null))().first())
    }

    @Test
    fun `a new account and an older version must accept the terms`() = runTest {
        assertEquals(true, ObserveTermsAcceptanceUseCase(FakeTermsRepository(0))().first())
        assertEquals(true, ObserveTermsAcceptanceUseCase(FakeTermsRepository(TermsOfUse.VERSION - 1))().first())
    }

    @Test
    fun `accepting saves the current version and lets the user in`() = runTest {
        val repository = FakeTermsRepository(0)

        AcceptTermsUseCase(repository)()

        assertEquals(TermsOfUse.VERSION, repository.acceptedVersion.value)
        assertEquals(false, ObserveTermsAcceptanceUseCase(repository)().first())
    }
}
