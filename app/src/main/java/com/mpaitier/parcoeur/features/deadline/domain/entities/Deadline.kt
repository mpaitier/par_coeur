package com.mpaitier.parcoeur.features.deadline.domain.entities

import java.time.LocalDate

// Exam, test or oral linked to a course
data class Deadline(val id: String, val courseId: String, val title: String, val date: LocalDate)
