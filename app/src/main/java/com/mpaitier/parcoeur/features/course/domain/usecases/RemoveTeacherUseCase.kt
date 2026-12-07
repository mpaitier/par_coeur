package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// Removes the teacher from the course and from the chapters it taught
class RemoveTeacherUseCase(
    private val courseRepository: CourseRepository,
    private val chapterRepository: ChapterRepository
) {
    suspend operator fun invoke(courseId: String, teacherId: String) {
        val course = courseRepository.getCourseById(courseId).first() ?: return
        courseRepository.updateTeachers(courseId, course.teachers.filterNot { it.id == teacherId })
        chapterRepository.getChapters(courseId).first()
            .filter { teacherId in it.teacherIds }
            .forEach { chapterRepository.setTeachers(it.id, it.teacherIds - teacherId) }
    }
}
