package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.entities.TermsOfUse
import com.mpaitier.parcoeur.features.moderation.domain.repositories.TermsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// Whether the terms must be accepted before the app: true for a new account,
// and for everyone when the version of the terms goes up. null while unknown.
class ObserveTermsAcceptanceUseCase(private val repository: TermsRepository) {
    operator fun invoke(): Flow<Boolean?> = repository.acceptedVersion
        .map { version -> version?.let { it < TermsOfUse.VERSION } }
        .distinctUntilChanged()
}
