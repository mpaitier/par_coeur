package com.mpaitier.parcoeur.features.course.data.mappers

import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course

// An unknown sort order is read as CREATION instead of crashing
fun CourseModel.toEntity(): Course = Course(
    id = id,
    name = name,
    color = color,
    numberedChapters = numberedChapters,
    chapterSortOrder = ChapterSortOrder.entries.firstOrNull { it.name == chapterSortOrder } ?: ChapterSortOrder.CREATION
)

fun Course.toModel(): CourseModel = CourseModel(
    id = id,
    name = name,
    color = color,
    numberedChapters = numberedChapters,
    chapterSortOrder = chapterSortOrder.name
)
