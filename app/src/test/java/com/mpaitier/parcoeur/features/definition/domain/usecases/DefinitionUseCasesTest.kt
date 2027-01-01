package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.domain.FakeCourseRepository
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.usecases.ResetLearningUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.ReviewDefinitionUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.SetLearningLevelUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefinitionUseCasesTest {
    private val chapterRepository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore()))
    private val repository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val addChapter = AddChapterUseCase(chapterRepository, FakeCourseRepository())
    private val deleteChapter = DeleteChapterUseCase(
        chapterRepository,
        repository,
        DeadlineRepositoryImpl(DeadlineLocalDataSource(InMemoryListStore())),
        inMemoryFlashcardRepository()
    )
    private val getDefinitions = GetDefinitionsUseCase(repository)
    private val getDefinition = GetDefinitionUseCase(repository)
    private val addDefinition = AddDefinitionUseCase(repository, chapterRepository)
    private val updateDefinition = UpdateDefinitionUseCase(repository)
    private val reviewDefinition = ReviewDefinitionUseCase(repository)
    private val setLearningLevel = SetLearningLevelUseCase(repository)
    private val resetLearning = ResetLearningUseCase(repository)

    @Test
    fun newDefinitionIsTrimmedAndStartsAtNew() = runBlocking {
        val id = addDefinition("chapter", "  Atome ", " Plus petite partie d’un élément. ")

        val definition = getDefinition(id).first()
        assertEquals("Atome", definition?.term)
        assertEquals("Plus petite partie d’un élément.", definition?.content)
        assertEquals(LearningLevel.NOT_STARTED, definition?.level)
    }

    @Test
    fun definitionsAreSortedByTerm() = runBlocking {
        addDefinition("chapter", "Noyau", "…")
        addDefinition("chapter", "électron", "…")
        addDefinition("chapter", "Atome", "…")
        addDefinition("other", "Autre chapitre", "…")

        assertEquals(listOf("Atome", "électron", "Noyau"), getDefinitions("chapter").first().map { it.term })
    }

    @Test
    fun updateKeepsTheLevel() = runBlocking {
        val id = addDefinition("chapter", "Atome", "…")
        setLearningLevel(id, LearningLevel.LEVEL_2_MANY_BLANKS)
        updateDefinition(id, "Atome", "Nouvelle définition")

        val definition = getDefinition(id).first()
        assertEquals("Nouvelle définition", definition?.content)
        assertEquals(LearningLevel.LEVEL_2_MANY_BLANKS, definition?.level)
    }

    @Test
    fun reviewStoresTheNewLevel() = runBlocking {
        val id = addDefinition("chapter", "Atome", "…")
        val definition = getDefinition(id).first()!!

        val newLevel = reviewDefinition(definition, known = true)

        assertEquals(LearningLevel.LEVEL_1_FEW_BLANKS, newLevel)
        assertEquals(LearningLevel.LEVEL_1_FEW_BLANKS, getDefinition(id).first()?.level)
    }

    @Test
    fun deleteChapterDeletesItsDefinitions() = runBlocking {
        val chapterId = addChapter("course", "Chapitre")
        addDefinition(chapterId, "Atome", "…")
        addDefinition(chapterId, "Noyau", "…")
        deleteChapter(chapterId)

        assertTrue(getDefinitions(chapterId).first().isEmpty())
    }

    @Test
    fun exerciseIsAddedToTheHistoryEvenWhenFailed() = runBlocking {
        var now = 1_000L
        val review = ReviewDefinitionUseCase(repository) { now }
        val id = addDefinition("chapter", "Atome", "…")
        review(getDefinition(id).first()!!, known = false)
        now = 2_000L
        review(getDefinition(id).first()!!, known = true)

        val definition = getDefinition(id).first()
        assertEquals(listOf(1_000L, 2_000L), definition?.practiceDates)
        assertEquals(2_000L, definition?.lastPracticedAt)
        assertEquals(LearningLevel.LEVEL_1_FEW_BLANKS, definition?.level)
    }

    @Test
    fun resetDefinitionClearsItsLevelAndHistory() = runBlocking {
        val id = addDefinition("chapter", "Atome", "…")
        reviewDefinition(getDefinition(id).first()!!, known = true)
        resetLearning.definition(id)

        val definition = getDefinition(id).first()!!
        assertEquals("Atome", definition.term)
        assertEquals(LearningLevel.NOT_STARTED, definition.level)
        assertTrue(definition.practiceDates.isEmpty())
        assertFalse(definition.hasProgress)
    }

    @Test
    fun resetChapterLeavesTheOtherChapters() = runBlocking {
        addDefinition("chapter", "Atome", "…")
        addDefinition("chapter", "Noyau", "…")
        addDefinition("other", "Autre chapitre", "…")
        (getDefinitions("chapter").first() + getDefinitions("other").first()).forEach {
            setLearningLevel(it.id, LearningLevel.LEVEL_4)
        }
        resetLearning.chapter("chapter")

        assertTrue(getDefinitions("chapter").first().none { it.hasProgress })
        assertEquals(LearningLevel.LEVEL_4, getDefinitions("other").first().single().level)
    }

    @Test
    fun aFailedExerciseCanBeReset() = runBlocking {
        val id = addDefinition("chapter", "Atome", "…")
        assertFalse(getDefinition(id).first()!!.hasProgress)
        reviewDefinition(getDefinition(id).first()!!, known = false)

        assertTrue(getDefinition(id).first()!!.hasProgress)
    }
}
