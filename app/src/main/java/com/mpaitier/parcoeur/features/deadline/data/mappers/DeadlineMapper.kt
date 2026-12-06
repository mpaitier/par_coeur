package com.mpaitier.parcoeur.features.deadline.data.mappers

import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import java.time.LocalDate

fun DeadlineModel.toEntity(): Deadline = Deadline(
    id = id,
    courseId = courseId,
    title = title,
    date = LocalDate.parse(date),
    chapterIds = chapterIds,
    reminderDays = reminderDays
)

fun Deadline.toModel(): DeadlineModel = DeadlineModel(
    id = id,
    courseId = courseId,
    title = title,
    date = date.toString(),
    chapterIds = chapterIds,
    reminderDays = reminderDays
)
