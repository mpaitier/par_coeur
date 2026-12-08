package com.mpaitier.parcoeur.core.firebase

import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardProgressModel
import com.mpaitier.parcoeur.features.flashcard.data.models.FlashcardReviewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FirestoreMappingTest {
    private val definition = DefinitionModel(
        id = "d1",
        chapterId = "c1",
        term = "Mitose",
        content = "Division cellulaire",
        level = "LEVEL_2_MANY_BLANKS",
        practiceDates = listOf(1_700_000_000_000L, 1_700_000_100_000L)
    )

    @Test
    fun `a model goes to Firestore and back unchanged`() {
        val map = DefinitionModel.serializer().toFirestoreMap(definition)

        assertEquals(definition, DefinitionModel.serializer().fromFirestoreMap(map))
    }

    @Test
    fun `the reviews of a flashcard go to Firestore as a list of maps and back`() {
        val progress = FlashcardProgressModel(
            flashcardId = "f1",
            reviews = listOf(FlashcardReviewModel("WRONG", 1_700_000_000_000L), FlashcardReviewModel("RIGHT", 2L))
        )

        val map = FlashcardProgressModel.serializer().toFirestoreMap(progress)

        assertEquals(
            listOf(
                mapOf("result" to "WRONG", "reviewedAt" to 1_700_000_000_000L),
                mapOf(
                    "result" to "RIGHT",
                    "reviewedAt" to 2L
                )
            ),
            map["reviews"]
        )
        assertEquals(progress, FlashcardProgressModel.serializer().fromFirestoreMap(map))
    }

    @Test
    fun `numbers are written as Long, the type Firestore gives back`() {
        val map = DeadlineModel.serializer().toFirestoreMap(
            DeadlineModel(
                id = "e1",
                courseId = "c1",
                title = "Partiel",
                date = "2027-01-12",
                reminderDays = listOf(7, 1)
            )
        )

        assertEquals(listOf(7L, 1L), map["reminderDays"])
    }

    @Test
    fun `extra fields are ignored and missing ones take their default value`() {
        val map = mapOf(
            "id" to "d1",
            "chapterId" to "c1",
            "term" to "Mitose",
            "content" to "Division cellulaire",
            "level" to "NOT_STARTED",
            OWNER_ID_FIELD to "user-1"
        )

        assertEquals(emptyList<Long>(), DefinitionModel.serializer().fromFirestoreMap(map)?.practiceDates)
    }

    @Test
    fun `a document that does not match the model is skipped`() {
        assertNull(DefinitionModel.serializer().fromFirestoreMap(mapOf("id" to "d1")))
    }
}
