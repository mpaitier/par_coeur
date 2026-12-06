package com.mpaitier.parcoeur.features.deadline.domain.entities

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course

// A deadline with its course (name, color) and the chapters it lists, for the calendar
data class DeadlineDetails(val deadline: Deadline, val course: Course, val chapters: List<Chapter>)
