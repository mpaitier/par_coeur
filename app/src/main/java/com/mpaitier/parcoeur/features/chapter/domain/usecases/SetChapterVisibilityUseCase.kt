package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.definition.domain.usecases.shareDefinitions
import kotlinx.coroutines.flow.first

// A public chapter is only in the library when its course is public too.
// Its definitions follow it, except the private ones.
class SetChapterVisibilityUseCase(
    private val chapterRepository: ChapterRepository,
    private val courseRepository: CourseRepository,
    private val definitionRepository: DefinitionRepository
) {
    suspend operator fun invoke(chapterId: String, isPublic: Boolean) {
        val chapter = chapterRepository.getChapter(chapterId).first() ?: return
        val courseIsPublic = courseRepository.getCourseById(chapter.courseId).first()?.isPublic == true
        val shared = courseIsPublic && isPublic
        chapterRepository.setVisibility(chapterId, isPublic, shared)
        definitionRepository.shareDefinitions(chapterId, shared)
    }
}
