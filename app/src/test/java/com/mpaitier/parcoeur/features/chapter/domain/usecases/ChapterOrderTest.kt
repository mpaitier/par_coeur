package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.FakeCourseRepository
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ChapterOrderTest {
    // Each chapter is created one millisecond after the previous one
    private var now = 0L
    private val repository = ChapterRepositoryImpl(ChapterLocalDataSource(InMemoryListStore())) { ++now }
    private val addChapter = AddChapterUseCase(repository, FakeCourseRepository())
    private val getChapters = GetChaptersUseCase(repository)
    private val sortChapters = SortChaptersUseCase()
    private val getNumbers = GetChapterNumbersUseCase()
    private val reorderChapters = ReorderChaptersUseCase(repository)

    @Test
    fun `chapters can be sorted by creation, title or number`() = runTest {
        val zoology = addChapter("course", "Zoologie")
        val anatomy = addChapter("course", "Anatomie")
        val ecology = addChapter("course", "Écologie")
        reorderChapters(listOf(ecology, zoology, anatomy))
        val chapters = getChapters("course").first()

        assertEquals(
            listOf("Zoologie", "Anatomie", "Écologie"),
            sortChapters(chapters, ChapterSortOrder.CREATION).map { it.title }
        )
        assertEquals(
            listOf("Anatomie", "Écologie", "Zoologie"),
            sortChapters(chapters, ChapterSortOrder.ALPHABETICAL).map { it.title }
        )
        assertEquals(
            listOf("Écologie", "Zoologie", "Anatomie"),
            sortChapters(chapters, ChapterSortOrder.NUMBER).map { it.title }
        )
    }

    @Test
    fun `numbers have no gap after a deletion`() = runTest {
        val first = addChapter("course", "Un")
        val second = addChapter("course", "Deux")
        val third = addChapter("course", "Trois")
        repository.deleteChapter(second)

        assertEquals(mapOf(first to 1, third to 2), getNumbers(getChapters("course").first()))
    }

    @Test
    fun `progress is counted per chapter`() = runTest {
        val definitions = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
        val learned = definitions.addDefinition("chapter-a", "Atome", "…")
        definitions.addDefinition("chapter-a", "Noyau", "…")
        definitions.addDefinition("chapter-b", "Contrat", "…")
        definitions.updateLevel(learned, LearningLevel.LEVEL_4)

        val progress = GetChaptersProgressUseCase(definitions)().first()
        assertEquals(LearningProgress(learned = 1, total = 2), progress["chapter-a"])
        assertEquals(LearningProgress(learned = 0, total = 1), progress["chapter-b"])
    }
}
