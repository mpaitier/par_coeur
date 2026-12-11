package com.mpaitier.parcoeur.features.definition.domain.entities

import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel

// isPublic is the choice made on the definition (public unless made private);
// isShared tells whether it is really in the library: its chapter is shared too.
// practiceDates holds the time (epoch milliseconds) of every exercise done on the definition.
// images are shown with the content, in this order.
data class Definition(
    val id: String,
    val chapterId: String,
    val term: String,
    val content: String,
    val level: LearningLevel,
    val practiceDates: List<Long> = emptyList(),
    val isPublic: Boolean = true,
    val isShared: Boolean = false,
    // Id of the library item it was copied from; empty when the user created it
    val sourceId: String = "",
    val images: List<ElementImage> = emptyList()
) {
    val lastPracticedAt: Long? get() = practiceDates.maxOrNull()
}
