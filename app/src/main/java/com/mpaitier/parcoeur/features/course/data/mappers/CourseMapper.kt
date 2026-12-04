package com.mpaitier.parcoeur.features.course.data.mappers

import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.course.domain.entities.Course

fun CourseModel.toEntity(): Course = Course(id = id, name = name)

fun Course.toModel(): CourseModel = CourseModel(id = id, name = name)
