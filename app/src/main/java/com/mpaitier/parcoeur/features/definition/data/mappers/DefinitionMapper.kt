package com.mpaitier.parcoeur.features.definition.data.mappers

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PUBLIC
import com.mpaitier.parcoeur.core.firebase.visibilityOf
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.image.data.mappers.toImageEntities
import com.mpaitier.parcoeur.features.image.data.mappers.toImageModels
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// Level names saved by the alpha, before the 4 levels of fill-in-the-blanks
private val legacyLevels = mapOf(
    "NEW" to LearningLevel.NOT_STARTED,
    "LEARNING" to LearningLevel.LEVEL_1_FEW_BLANKS,
    "FAMILIAR" to LearningLevel.LEVEL_2_MANY_BLANKS,
    "LEARNED" to LearningLevel.LEVEL_4
)

// An unknown level (corrupted data) is read as NOT_STARTED instead of crashing
fun String.toLearningLevel(): LearningLevel =
    LearningLevel.entries.firstOrNull { it.name == this } ?: legacyLevels[this] ?: LearningLevel.NOT_STARTED

fun DefinitionModel.toEntity(): Definition = Definition(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    level = level.toLearningLevel(),
    practiceDates = practiceDates,
    isPublic = isPublic,
    isShared = visibility == VISIBILITY_PUBLIC,
    sourceId = sourceId,
    images = images.toImageEntities(),
    createdAt = createdAt
)

fun Definition.toModel(): DefinitionModel = DefinitionModel(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    level = level.name,
    practiceDates = practiceDates,
    isPublic = isPublic,
    visibility = visibilityOf(isShared),
    sourceId = sourceId,
    images = images.toImageModels(),
    createdAt = createdAt
)
