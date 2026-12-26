package com.mpaitier.parcoeur.features.image.data.sync

import com.mpaitier.parcoeur.features.image.FakeImageRepository
import com.mpaitier.parcoeur.features.image.domain.usecases.CleanUpImagesUseCase
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

private const val DAY_MS = 24L * 60 * 60 * 1000
private const val NOW = 1_000 * DAY_MS

class ImageCleanupTest {
    private class InMemoryDates : ImageCleanupDates {
        val saved = mutableMapOf<String, Long>()

        override fun get(userId: String): Long = saved[userId] ?: 0L

        override fun set(userId: String, millis: Long) {
            saved[userId] = millis
        }
    }

    private val dates = InMemoryDates()
    private val images = FakeImageRepository()

    private fun cleanup(userId: String = "me") = ImageCleanup(
        userId = flowOf(userId),
        dataLoaded = flowOf(true),
        definitions = flowOf(emptyList()),
        flashcards = flowOf(emptyList()),
        cleanUp = CleanUpImagesUseCase(images),
        dates = dates,
        clock = { NOW }
    )

    @Test
    fun `the first clean-up runs and its date is kept`() = runTest {
        cleanup().run()

        assertNotNull(images.lastUsedPaths)
        assertEquals(NOW, dates.get("me"))
    }

    @Test
    fun `nothing is listed again during the week`() = runTest {
        dates.set("me", NOW - 6 * DAY_MS)

        cleanup().run()

        assertNull(images.lastUsedPaths)
    }

    @Test
    fun `it runs again after a week`() = runTest {
        dates.set("me", NOW - 7 * DAY_MS)

        cleanup().run()

        assertNotNull(images.lastUsedPaths)
    }

    @Test
    fun `each user has their own date`() = runTest {
        dates.set("someone else", NOW)

        cleanup().run()

        assertNotNull(images.lastUsedPaths)
    }
}
