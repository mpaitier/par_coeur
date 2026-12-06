package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository

class RenameChapterUseCase(private val repository: ChapterRepository) {
    suspend operator fun invoke(id: String, title: String) {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Chapter title must not be blank" }
        repository.renameChapter(id, trimmed)
    }
}
