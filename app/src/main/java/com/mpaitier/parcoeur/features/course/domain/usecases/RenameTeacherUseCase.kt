package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import kotlinx.coroutines.flow.first

// The chapters keep the teacher: they point to its id, not its name
class RenameTeacherUseCase(private val repository: CourseRepository) {
    suspend operator fun invoke(courseId: String, teacherId: String, name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val course = repository.getCourseById(courseId).first() ?: return
        repository.updateTeachers(
            courseId,
            course.teachers.map { if (it.id == teacherId) it.copy(name = trimmed) else it }
        )
    }
}
