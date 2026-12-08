package com.mpaitier.parcoeur.features.library.data.models

import kotlinx.serialization.Serializable

// Firestore collection "library": one document per shared item, readable by
// every signed-in user. The type is stored as text (the enum name).
@Serializable
data class LibraryEntryModel(
    val id: String,
    val type: String,
    val itemId: String,
    val title: String,
    val courseName: String = "",
    val chapterTitle: String = "",
    val detail: String = "",
    val teachers: List<String> = emptyList(),
    val school: String = "",
    val promo: String = "",
    val author: String = "",
    val keywords: List<String> = emptyList()
)
