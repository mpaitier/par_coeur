package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import kotlinx.coroutines.flow.Flow

class GetChaptersUseCase(private val repository: ChapterRepository) {
    operator fun invoke(courseId: String): Flow<List<Chapter>> = repository.getChapters(courseId)
}
