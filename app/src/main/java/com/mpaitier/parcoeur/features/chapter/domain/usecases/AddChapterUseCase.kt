package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import kotlinx.coroutines.flow.first

// A new chapter goes at the end of the course
class AddChapterUseCase(private val repository: ChapterRepository) {
    suspend operator fun invoke(courseId: String, title: String): String {
        val trimmed = title.trim()
        require(trimmed.isNotEmpty()) { "Chapter title must not be blank" }
        val lastPosition = repository.getChapters(courseId).first().maxOfOrNull { it.position } ?: 0
        return repository.addChapter(courseId = courseId, title = trimmed, position = lastPosition + 1)
    }
}
