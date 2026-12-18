package com.mpaitier.parcoeur.features.library.domain.entities

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

// What another user shared, read to be copied: only the public parts.
// No progress and no deadlines, they stay with their owner. Each id is the
// one of the original item: the copies keep it as their sourceId.

data class PublicDefinition(
    val id: String,
    val term: String,
    val content: String,
    val images: List<ElementImage> = emptyList()
)

data class PublicFlashcard(
    val id: String,
    val question: String,
    val answer: String,
    val images: List<ElementImage> = emptyList(),
    val hint: String = "",
    val answerTemplate: String = ""
)

// teacherIds point to the teachers of the course the chapter comes from
data class PublicChapter(
    val id: String,
    val title: String,
    val position: Int,
    val teacherIds: List<String> = emptyList(),
    val definitions: List<PublicDefinition> = emptyList(),
    val flashcards: List<PublicFlashcard> = emptyList()
)

data class PublicCourse(
    val id: String,
    val name: String,
    val color: Int,
    val numberedChapters: Boolean,
    val chapterSortOrder: ChapterSortOrder,
    val teachers: List<Teacher>,
    val chapters: List<PublicChapter>
)
