package com.mpaitier.parcoeur.features.library.domain.entities

import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher

// What another user shared, read to be copied: only the public parts.
// No progress and no deadlines, they stay with their owner.

data class PublicDefinition(val term: String, val content: String)

// teacherIds point to the teachers of the course the chapter comes from
data class PublicChapter(
    val title: String,
    val position: Int,
    val teacherIds: List<String> = emptyList(),
    val definitions: List<PublicDefinition> = emptyList()
)

data class PublicCourse(
    val name: String,
    val color: Int,
    val numberedChapters: Boolean,
    val chapterSortOrder: ChapterSortOrder,
    val teachers: List<Teacher>,
    val chapters: List<PublicChapter>
)
