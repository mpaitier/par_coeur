package com.mpaitier.parcoeur.features.library

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository

// Shared items kept in maps; an unknown id fails like a private item would
class FakeLibraryRepository(
    private val entries: List<LibraryEntry> = emptyList(),
    private val courses: Map<String, PublicCourse> = emptyMap(),
    private val chapters: Map<String, PublicChapter> = emptyMap(),
    private val definitions: Map<String, PublicDefinition> = emptyMap(),
    private val flashcards: Map<String, PublicFlashcard> = emptyMap()
) : LibraryRepository {
    override suspend fun search(tokens: List<String>): Result<List<LibraryEntry>> =
        Result.success(entries.filter { entry -> tokens.all { it in entry.keywords } })

    override suspend fun getAuthorEntries(ownerId: String): Result<List<LibraryEntry>> =
        Result.success(entries.filter { it.ownerId == ownerId })

    override suspend fun getCourse(courseId: String): Result<PublicCourse> = find(courses, courseId)

    override suspend fun getChapter(chapterId: String): Result<PublicChapter> = find(chapters, chapterId)

    override suspend fun getDefinition(definitionId: String): Result<PublicDefinition> = find(definitions, definitionId)

    override suspend fun getFlashcard(flashcardId: String): Result<PublicFlashcard> = find(flashcards, flashcardId)

    private fun <T> find(map: Map<String, T>, id: String): Result<T> =
        map[id]?.let { Result.success(it) } ?: Result.failure(IllegalStateException("$id is not shared"))
}
