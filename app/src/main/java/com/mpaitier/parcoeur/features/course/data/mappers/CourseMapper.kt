package com.mpaitier.parcoeur.features.course.data.mappers

import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.course.data.models.TeacherModel
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher

// An unknown sort order is read as CREATION instead of crashing
fun CourseModel.toEntity(): Course = Course(
    id = id,
    name = name,
    color = color,
    numberedChapters = numberedChapters,
    chapterSortOrder = ChapterSortOrder.entries.firstOrNull {
        it.name == chapterSortOrder
    } ?: ChapterSortOrder.CREATION,
    teachers = teachers.map { Teacher(id = it.id, name = it.name) },
    isPublic = isPublic,
    sourceId = sourceId,
    yearId = yearId,
    period = period
)

fun Course.toModel(): CourseModel = CourseModel(
    id = id,
    name = name,
    color = color,
    numberedChapters = numberedChapters,
    chapterSortOrder = chapterSortOrder.name,
    teachers = teachers.map { TeacherModel(id = it.id, name = it.name) },
    isPublic = isPublic,
    visibility = visibilityOf(isPublic),
    sourceId = sourceId,
    yearId = yearId,
    period = period
)
