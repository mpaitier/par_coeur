package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.NO_TEACHER_GROUP_ID
import com.mpaitier.parcoeur.features.chapter.domain.entities.TeacherGroup
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher

// Groups the chapters of a course by teacher, in the order of the teachers of
// the course, then the chapters without a teacher. A chapter with several
// teachers is in each of their groups, and keeps its place in every group.
// Teachers no longer in the course do not count, and empty groups are left
// out. null when no chapter has a teacher of the course: there is nothing to
// group. Same as groupByTeacher on the site.
class GroupChaptersByTeacherUseCase {
    operator fun <T> invoke(
        items: List<T>,
        teachers: List<Teacher>,
        teacherIdsOf: (T) -> List<String>
    ): List<TeacherGroup<T>>? {
        val known = teachers.map { it.id }.toSet()
        val withoutTeacher = items.filter { item -> teacherIdsOf(item).none { it in known } }
        if (withoutTeacher.size == items.size) return null
        val byTeacher = teachers.map { teacher ->
            TeacherGroup(
                teacherId = teacher.id,
                name = teacher.name,
                items = items.filter { teacher.id in teacherIdsOf(it) }
            )
        }
        val others = TeacherGroup(teacherId = NO_TEACHER_GROUP_ID, name = "", items = withoutTeacher)
        return (byTeacher + others).filter { it.items.isNotEmpty() }
    }
}
