package com.mpaitier.parcoeur.features.image.data.repositories

import com.mpaitier.parcoeur.features.image.data.datasources.ImageUsageDataSource
import com.mpaitier.parcoeur.features.image.data.models.ImageUsageModel
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageUsageRepositoryTest {
    private class InMemoryDataSource : ImageUsageDataSource {
        val saved = MutableStateFlow(ImageUsageModel())

        override fun observe(): Flow<ImageUsageModel> = saved

        override fun add(week: String, count: Int, isNewWeek: Boolean) {
            saved.value = ImageUsageModel(week, if (isNewWeek) count else saved.value.count + count)
        }
    }

    // A Saturday
    private var today = LocalDate.of(2026, 12, 26)
    private val dataSource = InMemoryDataSource()
    private val repository = ImageUsageRepositoryImpl(dataSource, today = { today })

    @Test
    fun `the images sent add up during the week`() = runTest {
        assertEquals(0, repository.sentThisWeek.first())

        repository.recordSent(3)
        today = LocalDate.of(2026, 12, 27)
        repository.recordSent(2)

        assertEquals(5, repository.sentThisWeek.first())
        assertEquals("2026-12-21", dataSource.saved.value.week)
    }

    @Test
    fun `the count starts again on Monday`() = runTest {
        repository.recordSent(50)
        today = LocalDate.of(2026, 12, 28)

        assertEquals(0, repository.sentThisWeek.first())
        repository.recordSent(1)
        assertEquals(1, repository.sentThisWeek.first())
        assertEquals("2026-12-28", dataSource.saved.value.week)
    }

    @Test
    fun `a week over the new year is a single week`() = runTest {
        today = LocalDate.of(2026, 12, 31)
        repository.recordSent(4)
        today = LocalDate.of(2027, 1, 1)

        assertEquals(4, repository.sentThisWeek.first())
    }
}
