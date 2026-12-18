package com.mpaitier.parcoeur.features.library.data.repositories

import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PUBLIC
import com.mpaitier.parcoeur.core.session.UserSession
import com.mpaitier.parcoeur.features.course.data.mappers.toEntity
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardTextModel
import com.mpaitier.parcoeur.features.image.data.mappers.toImageEntities
import com.mpaitier.parcoeur.features.library.data.datasources.LibraryDataSource
import com.mpaitier.parcoeur.features.library.data.datasources.OwnedEntry
import com.mpaitier.parcoeur.features.library.data.mappers.toEntity
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import kotlin.coroutines.cancellation.CancellationException

class LibraryRepositoryImpl(private val dataSource: LibraryDataSource, private val session: UserSession) :
    LibraryRepository {

    // Firestore matches one keyword per query: the longest word, the most
    // selective, is asked for and the others are checked here
    override suspend fun search(tokens: List<String>): Result<List<LibraryEntry>> = result {
        val mainToken = tokens.maxByOrNull { it.length } ?: return@result emptyList()
        val userId = session.currentUserId()
        dataSource.search(mainToken)
            .filter { it.ownerId != userId }
            .mapNotNull { it.toEntity() }
            .filter { entry -> tokens.all { it in entry.keywords } }
    }

    override suspend fun getAuthorEntries(ownerId: String): Result<List<LibraryEntry>> = result {
        dataSource.entriesOf(ownerId).mapNotNull { it.toEntity() }
    }

    override suspend fun getCourse(courseId: String): Result<PublicCourse> = result {
        val course = checkNotNull(dataSource.course(courseId)?.takeIf { it.visibility == VISIBILITY_PUBLIC }) {
            "Course $courseId is not shared"
        }.toEntity()
        PublicCourse(
            id = course.id,
            name = course.name,
            color = course.color,
            numberedChapters = course.numberedChapters,
            chapterSortOrder = course.chapterSortOrder,
            teachers = course.teachers,
            chapters = dataSource.publicChapters(courseId).map { chapter ->
                PublicChapter(
                    id = chapter.id,
                    title = chapter.title,
                    position = chapter.position,
                    teacherIds = chapter.teacherIds,
                    definitions = dataSource.publicDefinitions(chapter.id).map { it.toPublic() },
                    flashcards = dataSource.publicFlashcards(chapter.id).map { it.toPublic() }
                )
            }
        )
    }

    override suspend fun getChapter(chapterId: String): Result<PublicChapter> = result {
        val chapter = checkNotNull(dataSource.chapter(chapterId)?.takeIf { it.visibility == VISIBILITY_PUBLIC }) {
            "Chapter $chapterId is not shared"
        }
        PublicChapter(
            id = chapter.id,
            title = chapter.title,
            position = chapter.position,
            definitions = dataSource.publicDefinitions(chapterId).map { it.toPublic() },
            flashcards = dataSource.publicFlashcards(chapterId).map { it.toPublic() }
        )
    }

    override suspend fun getDefinition(definitionId: String): Result<PublicDefinition> = result {
        checkNotNull(dataSource.definition(definitionId)?.takeIf { it.visibility == VISIBILITY_PUBLIC }) {
            "Definition $definitionId is not shared"
        }.toPublic()
    }

    override suspend fun getFlashcard(flashcardId: String): Result<PublicFlashcard> = result {
        checkNotNull(dataSource.flashcard(flashcardId)?.takeIf { it.visibility == VISIBILITY_PUBLIC }) {
            "Flashcard $flashcardId is not shared"
        }.toPublic()
    }
}

private fun OwnedEntry.toEntity(): LibraryEntry? = entry.toEntity()?.copy(ownerId = ownerId.orEmpty())

private fun DefinitionTextModel.toPublic() =
    PublicDefinition(id = id, term = term, content = content, images = images.toImageEntities())

private fun FlashcardTextModel.toPublic() = PublicFlashcard(
    id = id,
    question = question,
    answer = answer,
    images = images.toImageEntities(),
    hint = hint,
    answerTemplate = answerTemplate
)

// Like runCatching, but lets cancellation through
private suspend fun <T> result(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
