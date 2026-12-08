package com.mpaitier.parcoeur.features.chapter.data.mappers

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PUBLIC
import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter

fun ChapterModel.toEntity(): Chapter = Chapter(
    id = id,
    courseId = courseId,
    title = title,
    position = position,
    createdAt = createdAt,
    teacherIds = teacherIds,
    isPublic = isPublic,
    isShared = visibility == VISIBILITY_PUBLIC,
    sourceId = sourceId
)

fun Chapter.toModel(): ChapterModel = ChapterModel(
    id = id,
    courseId = courseId,
    title = title,
    position = position,
    createdAt = createdAt,
    teacherIds = teacherIds,
    isPublic = isPublic,
    visibility = visibilityOf(isShared),
    sourceId = sourceId
)
