package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import kotlinx.coroutines.flow.Flow

// Chapters of every course
class GetAllChaptersUseCase(private val repository: ChapterRepository) {
    operator fun invoke(): Flow<List<Chapter>> = repository.getAllChapters()
}
