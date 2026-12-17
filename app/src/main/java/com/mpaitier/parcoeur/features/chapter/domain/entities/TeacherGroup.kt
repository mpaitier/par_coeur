package com.mpaitier.parcoeur.features.chapter.domain.entities

// Id of the group of the chapters without a teacher
const val NO_TEACHER_GROUP_ID = ""

// The chapters of one teacher in the list of a course, or those without a
// teacher (teacherId NO_TEACHER_GROUP_ID, name empty)
data class TeacherGroup<T>(val teacherId: String, val name: String, val items: List<T>)
