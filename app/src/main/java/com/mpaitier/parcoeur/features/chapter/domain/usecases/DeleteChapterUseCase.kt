package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository

class DeleteChapterUseCase(private val chapterRepository: ChapterRepository) {
    suspend operator fun invoke(id: String) {
        chapterRepository.deleteChapter(id)
    }
}
