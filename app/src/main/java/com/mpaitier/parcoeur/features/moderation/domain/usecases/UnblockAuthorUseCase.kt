package com.mpaitier.parcoeur.features.moderation.domain.usecases

import com.mpaitier.parcoeur.features.moderation.domain.repositories.BlockRepository

class UnblockAuthorUseCase(private val repository: BlockRepository) {
    suspend operator fun invoke(userId: String) = repository.removeBlock(userId)
}
