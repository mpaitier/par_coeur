package com.mpaitier.parcoeur.features.chapter.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ChapterModel(
    val id: String,
    val courseId: String,
    val title: String,
    val position: Int,
    val createdAt: Long = 0L,
    val teacherIds: List<String> = emptyList()
)
