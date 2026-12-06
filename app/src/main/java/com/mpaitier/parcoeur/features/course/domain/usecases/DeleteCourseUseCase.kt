package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// Deleting a course also deletes its chapters (and what they contain)
class DeleteCourseUseCase(
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository,
    private val deleteChapter: DeleteChapterUseCase
) {
    suspend operator fun invoke(id: String) {
        chapterRepository.getChapters(id).first().forEach { deleteChapter(it.id) }
        courseRepository.deleteCourse(id)
    }
}
