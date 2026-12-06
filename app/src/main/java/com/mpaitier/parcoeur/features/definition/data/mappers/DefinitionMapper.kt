package com.mpaitier.parcoeur.features.definition.data.mappers

import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// An unknown level (old or corrupted data) is read as NEW instead of crashing
fun DefinitionModel.toEntity(): Definition = Definition(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    level = LearningLevel.entries.firstOrNull { it.name == level } ?: LearningLevel.NEW
)

fun Definition.toModel(): DefinitionModel = DefinitionModel(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    level = level.name
)
