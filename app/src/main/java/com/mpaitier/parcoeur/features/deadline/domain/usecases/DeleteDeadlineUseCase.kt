package com.mpaitier.parcoeur.features.deadline.domain.usecases

import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository

class DeleteDeadlineUseCase(private val repository: DeadlineRepository) {
    suspend operator fun invoke(id: String) {
        repository.deleteDeadline(id)
    }
}
