package com.mpaitier.parcoeur.features.chapter.data.models

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PRIVATE
import kotlinx.serialization.Serializable

@Serializable
data class ChapterModel(
    val id: String,
    val courseId: String,
    val title: String,
    val position: Int,
    val createdAt: Long = 0L,
    val teacherIds: List<String> = emptyList(),
    val isPublic: Boolean = true,
    // Whether the chapter is really in the library (VISIBILITY_PUBLIC or VISIBILITY_PRIVATE)
    val visibility: String = VISIBILITY_PRIVATE,
    // Id of the library item it was copied from, empty otherwise
    val sourceId: String = ""
)
