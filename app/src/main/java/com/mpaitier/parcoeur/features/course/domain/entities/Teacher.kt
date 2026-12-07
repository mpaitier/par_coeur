package com.mpaitier.parcoeur.features.course.domain.entities

// A teacher of a course. Chapters point to it by id, so renaming it keeps them linked.
data class Teacher(val id: String, val name: String)
