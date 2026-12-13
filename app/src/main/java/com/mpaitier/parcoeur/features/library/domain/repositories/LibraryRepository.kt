package com.mpaitier.parcoeur.features.library.domain.repositories

import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard

// The items shared by the other users
interface LibraryRepository {
    // Entries whose keywords contain every token (see searchTokens), without
    // those of the signed-in user
    suspend fun search(tokens: List<String>): Result<List<LibraryEntry>>

    // Every entry shared by one user, to show their page
    suspend fun getAuthorEntries(ownerId: String): Result<List<LibraryEntry>>

    suspend fun getCourse(courseId: String): Result<PublicCourse>

    suspend fun getChapter(chapterId: String): Result<PublicChapter>

    suspend fun getDefinition(definitionId: String): Result<PublicDefinition>

    suspend fun getFlashcard(flashcardId: String): Result<PublicFlashcard>
}
