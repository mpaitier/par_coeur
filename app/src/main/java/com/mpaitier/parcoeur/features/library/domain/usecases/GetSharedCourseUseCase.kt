package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository

// A course shared by another user with its public chapters, definitions and
// flashcards, to be read on their page. The chapters come in their order.
class GetSharedCourseUseCase(private val repository: LibraryRepository) {
    suspend operator fun invoke(courseId: String): Result<PublicCourse> = repository.getCourse(courseId)
        .map { course -> course.copy(chapters = course.chapters.sortedBy { it.position }) }
}
