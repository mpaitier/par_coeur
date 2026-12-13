package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.entities.TermsOfUse
import com.mpaitier.parcoeur.features.moderation.domain.repositories.TermsRepository

class AcceptTermsUseCase(private val repository: TermsRepository) {
    suspend operator fun invoke() = repository.accept(TermsOfUse.VERSION)
}
