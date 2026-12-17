package com.mpaitier.parcoeur.features.chapter.domain.repositories

// Teacher groups folded in the list of the chapters of a course, kept on the
// phone. NO_TEACHER_GROUP_ID stands for the chapters without a teacher.
interface FoldedTeacherGroupsRepository {
    fun get(courseId: String): Set<String>

    fun set(courseId: String, teacherIds: Set<String>)
}
