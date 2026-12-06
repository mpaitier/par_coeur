package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository

class SetChapterSortOrderUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(courseId: String, sortOrder: ChapterSortOrder) {
        repository.updateChapterSortOrder(courseId, sortOrder)
    }
}
