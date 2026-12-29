package com.mpaitier.parcoeur.features.flashcard.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SetChapterVisibilityUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.SetCourseVisibilityUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardUseCasesTest {
    private val courseRepository = CourseRepositoryImpl(CourseLocalDataSource(InMemoryListStore()))
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private var now = 1_000L
    private val repository = inMemoryFlashcardRepository { now }
    private val addChapter = AddChapterUseCase(chapterRepository, courseRepository)
    private val addFlashcard = AddFlashcardUseCase(repository, chapterRepository)
    private val updateFlashcard = UpdateFlashcardUseCase(repository)
    private val getFlashcard = GetFlashcardUseCase(repository)
    private val getFlashcards = GetFlashcardsUseCase(repository)
    private val reviewFlashcard = ReviewFlashcardUseCase(repository) { now }

    private suspend fun flashcard(id: String) = checkNotNull(getFlashcard(id).first())

    private suspend fun newChapter(): String {
        courseRepository.addCourse(Course(id = COURSE_ID, name = "Biologie"))
        return addChapter(COURSE_ID, "La cellule")
    }

    @Test
    fun `a new flashcard is trimmed and has no history`() = runTest {
        val id = addFlashcard("chapter", "  Combien de chromosomes ? ", " 46\n")

        val flashcard = flashcard(id)
        assertEquals("Combien de chromosomes ?", flashcard.question)
        assertEquals("46", flashcard.answer)
        assertEquals(FlashcardStatus.NEW, flashcard.status)
        assertNull(flashcard.lastReviewedAt)
        assertEquals(1_000L, flashcard.createdAt)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a flashcard needs an answer`() = runTest {
        addFlashcard("chapter", "Question", "   ")
    }

    @Test
    fun `flashcards of a chapter are sorted by question`() = runTest {
        addFlashcard("chapter", "Noyau ?", "…")
        addFlashcard("other", "Autre chapitre", "…")
        addFlashcard("chapter", "ADN ?", "…")

        assertEquals(listOf("ADN ?", "Noyau ?"), getFlashcards("chapter").first().map { it.question })
    }

    @Test
    fun `each review goes at the end of the history, the arrow shows the last four`() = runTest {
        val id = addFlashcard("chapter", "Question", "Réponse")
        listOf(
            FlashcardResult.WRONG,
            FlashcardResult.ALMOST,
            FlashcardResult.RIGHT,
            FlashcardResult.WRONG,
            FlashcardResult.ALMOST
        ).forEach { result ->
            now += 1
            reviewFlashcard(id, result)
        }

        val flashcard = flashcard(id)
        assertEquals(5, flashcard.reviews.size)
        assertEquals(
            listOf(FlashcardResult.ALMOST, FlashcardResult.RIGHT, FlashcardResult.WRONG, FlashcardResult.ALMOST),
            flashcard.recentResults
        )
        assertEquals(FlashcardStatus.ALMOST, flashcard.status)
        assertEquals(now, flashcard.lastReviewedAt)
    }

    @Test
    fun `editing a flashcard keeps its history`() = runTest {
        val id = addFlashcard("chapter", "Question", "Réponse")
        reviewFlashcard(id, FlashcardResult.RIGHT)

        updateFlashcard(id, " Nouvelle question ", "Nouvelle réponse")

        val flashcard = flashcard(id)
        assertEquals("Nouvelle question", flashcard.question)
        assertEquals(FlashcardStatus.RIGHT, flashcard.status)
    }

    @Test
    fun `a right answer found with the hint has its own status`() = runTest {
        val id = addFlashcard("chapter", "Question", "Réponse", hint = "Indice")

        reviewFlashcard(id, FlashcardResult.HINT)

        assertEquals(FlashcardStatus.HINT, flashcard(id).status)
        assertEquals(listOf(FlashcardResult.HINT), flashcard(id).recentResults)
    }

    @Test
    fun `a hint and an answer template are optional, saved trimmed`() = runTest {
        val plain = addFlashcard("chapter", "Question", "Réponse")
        val advanced = addFlashcard(
            "chapter",
            "Élévateur de la scapula ?",
            "Origine : C1-C4",
            hint = " Muscle du cou \n",
            answerTemplate = "\n- Origine :\n- Trajet :  "
        )

        assertEquals("", flashcard(plain).hint)
        assertEquals("", flashcard(plain).answerTemplate)
        assertEquals("Muscle du cou", flashcard(advanced).hint)
        assertEquals("- Origine :\n- Trajet :", flashcard(advanced).answerTemplate)
    }

    @Test
    fun `editing without a hint keeps it, editing with one replaces it`() = runTest {
        val id = addFlashcard("chapter", "Question", "Réponse", hint = "Indice", answerTemplate = "Modèle")

        updateFlashcard(id, "Question", "Autre réponse")
        assertEquals("Indice", flashcard(id).hint)
        assertEquals("Modèle", flashcard(id).answerTemplate)

        updateFlashcard(id, "Question", "Autre réponse", hint = " ", answerTemplate = "Nouveau modèle")
        assertEquals("", flashcard(id).hint)
        assertEquals("Nouveau modèle", flashcard(id).answerTemplate)
    }

    @Test
    fun `deleting a chapter deletes its flashcards`() = runTest {
        val chapterId = newChapter()
        val id = addFlashcard(chapterId, "Question", "Réponse")
        val deleteChapter = DeleteChapterUseCase(
            chapterRepository,
            definitionRepository,
            DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore())),
            repository
        )

        deleteChapter(chapterId)

        assertNull(getFlashcard(id).first())
    }

    @Test
    fun `flashcards follow the visibility of their chapter, except the private ones`() = runTest {
        val chapterId = newChapter()
        val publicId = addFlashcard(chapterId, "Publique", "Réponse")
        val privateId = addFlashcard(chapterId, "Privée", "Réponse")
        SetFlashcardVisibilityUseCase(repository, chapterRepository)(privateId, isPublic = false)

        SetCourseVisibilityUseCase(courseRepository, chapterRepository, definitionRepository, repository)(
            COURSE_ID,
            isPublic = true
        )

        assertTrue(flashcard(publicId).isShared)
        assertFalse(flashcard(privateId).isShared)

        SetChapterVisibilityUseCase(chapterRepository, courseRepository, definitionRepository, repository)(
            chapterId,
            isPublic = false
        )

        assertFalse(flashcard(publicId).isShared)
        assertTrue(flashcard(publicId).isPublic)
    }

    @Test
    fun `a flashcard added to a shared chapter is shared at once`() = runTest {
        val chapterId = newChapter()
        SetCourseVisibilityUseCase(courseRepository, chapterRepository, definitionRepository, repository)(
            COURSE_ID,
            isPublic = true
        )

        assertTrue(flashcard(addFlashcard(chapterId, "Question", "Réponse")).isShared)
    }

    @Test
    fun `a corrected review keeps its date and the reviews before it`() = runTest {
        val correctReview = CorrectReviewUseCase(repository)
        val id = addFlashcard("chapter", "Question", "Réponse")
        val otherId = addFlashcard("chapter", "Autre question", "Réponse")
        // Nothing to correct yet
        correctReview(id, FlashcardResult.RIGHT)
        assertEquals(emptyList<FlashcardReview>(), flashcard(id).reviews)

        now = 2_000L
        reviewFlashcard(id, FlashcardResult.WRONG)
        reviewFlashcard(otherId, FlashcardResult.WRONG)
        now = 3_000L
        reviewFlashcard(id, FlashcardResult.WRONG)
        now = 4_000L
        correctReview(id, FlashcardResult.ALMOST)

        assertEquals(
            listOf(FlashcardReview(FlashcardResult.WRONG, 2_000L), FlashcardReview(FlashcardResult.ALMOST, 3_000L)),
            flashcard(id).reviews
        )
        assertEquals(FlashcardStatus.WRONG, flashcard(otherId).status)
    }

    private companion object {
        const val COURSE_ID = "course"
    }
}
