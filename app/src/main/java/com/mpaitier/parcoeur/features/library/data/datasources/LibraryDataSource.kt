package com.mpaitier.parcoeur.features.library.data.datasources

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.mpaitier.parcoeur.core.firebase.OWNER_ID_FIELD
import com.mpaitier.parcoeur.core.firebase.VISIBILITY_PUBLIC
import com.mpaitier.parcoeur.core.firebase.fromFirestoreMap
import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardTextModel
import com.mpaitier.parcoeur.features.library.data.models.LibraryEntryModel
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.KSerializer

// Most results read for one search; the other words of the search are then
// checked on the phone
private const val SEARCH_LIMIT = 100L

// An entry and the id of the user who shared it
data class OwnedEntry(val ownerId: String?, val entry: LibraryEntryModel)

// Reads what the other users shared. Offline, Firestore answers from its cache.
// The queries only ask for PUBLIC documents: the rules refuse any other.
class LibraryDataSource(
    private val firestore: FirebaseFirestore,
    private val libraryCollection: String,
    private val coursesCollection: String,
    private val chaptersCollection: String,
    private val definitionsCollection: String,
    private val flashcardsCollection: String
) {
    suspend fun search(token: String): List<OwnedEntry> = firestore.collection(libraryCollection)
        .whereArrayContains("keywords", token)
        .limit(SEARCH_LIMIT)
        .get()
        .await()
        .documents
        .mapNotNull { document ->
            document.decode(LibraryEntryModel.serializer())?.let { OwnedEntry(document.getString(OWNER_ID_FIELD), it) }
        }

    // Every entry of one user: the rules let any signed-in user read the library
    suspend fun entriesOf(ownerId: String): List<OwnedEntry> = firestore.collection(libraryCollection)
        .whereEqualTo(OWNER_ID_FIELD, ownerId)
        .get()
        .await()
        .documents
        .mapNotNull { document ->
            document.decode(LibraryEntryModel.serializer())?.let { OwnedEntry(document.getString(OWNER_ID_FIELD), it) }
        }

    suspend fun course(courseId: String): CourseModel? =
        firestore.collection(coursesCollection).document(courseId).get().await().decode(CourseModel.serializer())

    suspend fun chapter(chapterId: String): ChapterModel? =
        firestore.collection(chaptersCollection).document(chapterId).get().await().decode(ChapterModel.serializer())

    suspend fun definition(definitionId: String): DefinitionTextModel? = firestore.collection(definitionsCollection)
        .document(definitionId)
        .get()
        .await()
        .decode(DefinitionTextModel.serializer())

    suspend fun flashcard(flashcardId: String): FlashcardTextModel? = firestore.collection(flashcardsCollection)
        .document(flashcardId)
        .get()
        .await()
        .decode(FlashcardTextModel.serializer())

    suspend fun publicChapters(courseId: String): List<ChapterModel> = firestore.collection(chaptersCollection)
        .whereEqualTo("courseId", courseId)
        .whereEqualTo(VISIBILITY_FIELD, VISIBILITY_PUBLIC)
        .get()
        .await()
        .documents
        .mapNotNull { it.decode(ChapterModel.serializer()) }

    suspend fun publicDefinitions(chapterId: String): List<DefinitionTextModel> =
        firestore.collection(definitionsCollection)
            .whereEqualTo("chapterId", chapterId)
            .whereEqualTo(VISIBILITY_FIELD, VISIBILITY_PUBLIC)
            .get()
            .await()
            .documents
            .mapNotNull { it.decode(DefinitionTextModel.serializer()) }

    suspend fun publicFlashcards(chapterId: String): List<FlashcardTextModel> =
        firestore.collection(flashcardsCollection)
            .whereEqualTo("chapterId", chapterId)
            .whereEqualTo(VISIBILITY_FIELD, VISIBILITY_PUBLIC)
            .get()
            .await()
            .documents
            .mapNotNull { it.decode(FlashcardTextModel.serializer()) }

    private companion object {
        const val VISIBILITY_FIELD = "visibility"
    }
}

private fun <T> DocumentSnapshot.decode(serializer: KSerializer<T>): T? = data?.let { serializer.fromFirestoreMap(it) }
