package com.mpaitier.parcoeur.features.year.data.mappers

import com.mpaitier.parcoeur.features.year.data.models.YearModel
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear

// An unknown value (written by a newer version) falls back to the first one
fun YearModel.toEntity(): StudyYear = StudyYear(
    id = id,
    level = StudyLevel.entries.firstOrNull { it.name == level } ?: StudyLevel.FIRST,
    naming = LevelNaming.entries.firstOrNull { it.name == naming } ?: LevelNaming.DEGREE,
    color = color,
    periodType = PeriodType.entries.firstOrNull { it.name == periodType } ?: PeriodType.SEMESTER,
    createdAt = createdAt
)

fun StudyYear.toModel(): YearModel = YearModel(
    id = id,
    level = level.name,
    naming = naming.name,
    color = color,
    periodType = periodType.name,
    createdAt = createdAt
)
