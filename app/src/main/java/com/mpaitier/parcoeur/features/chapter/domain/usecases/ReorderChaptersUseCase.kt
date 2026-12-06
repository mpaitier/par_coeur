package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository

// Saves the order chosen by the user: the first chapter of the list becomes number 1
class ReorderChaptersUseCase(private val repository: ChapterRepository) {
    suspend operator fun invoke(orderedIds: List<String>) {
        repository.reorderChapters(orderedIds)
    }
}
