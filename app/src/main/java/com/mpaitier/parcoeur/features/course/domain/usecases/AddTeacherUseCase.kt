package com.mpaitier.parcoeur.features.course.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import java.util.UUID
import kotlinx.coroutines.flow.first

class AddTeacherUseCase(private val repository: CourseRepository) {
    // A blank name or a name already in the course adds nothing
    suspend operator fun invoke(courseId: String, name: String) {
        val trimmed = name.trim()
        val course = repository.getCourseById(courseId).first() ?: return
        if (trimmed.isEmpty() || course.teachers.any { it.name.equals(trimmed, ignoreCase = true) }) return
        repository.updateTeachers(
            courseId,
            course.teachers + Teacher(id = UUID.randomUUID().toString(), name = trimmed)
        )
    }
}
