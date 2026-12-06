package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import kotlinx.coroutines.flow.Flow

class GetChapterUseCase(private val repository: ChapterRepository) {
    operator fun invoke(id: String): Flow<Chapter?> = repository.getChapter(id)
}
