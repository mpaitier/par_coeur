package com.mpaitier.parcoeur.features.chapter.data.mappers

import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter

fun ChapterModel.toEntity(): Chapter = Chapter(
    id = id,
    courseId = courseId,
    title = title,
    position = position,
    createdAt = createdAt,
    teacherIds = teacherIds
)

fun Chapter.toModel(): ChapterModel = ChapterModel(
    id = id,
    courseId = courseId,
    title = title,
    position = position,
    createdAt = createdAt,
    teacherIds = teacherIds
)
