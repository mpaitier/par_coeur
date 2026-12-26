package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.image.FakeImageRepository
import com.mpaitier.parcoeur.features.image.FakeImageUsageRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.entities.ImageQuota
import com.mpaitier.parcoeur.features.image.domain.entities.isValidImageLink
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageUseCasesTest {
    private val definitionRepository = DefinitionRepositoryImpl(DefinitionLocalDataSource(InMemoryListStore()))
    private val flashcardRepository = inMemoryFlashcardRepository()
    private val usage = FakeImageUsageRepository()
    private val observeQuota = ObserveImageQuotaUseCase(definitionRepository, flashcardRepository, usage)

    private val link = ElementImage(url = "https://example.com/cell.png", origin = ImageOrigin.LINK)

    private fun uploaded(index: Int) = ElementImage(
        url = "https://storage/images/me/old-$index.jpg",
        origin = ImageOrigin.UPLOAD,
        storagePath = "images/me/old-$index.jpg"
    )

    private val copied = ElementImage(
        url = "https://storage/images/me/copy.jpg",
        origin = ImageOrigin.COPY,
        storagePath = "images/me/copy.jpg"
    )

    private fun prepare(images: FakeImageRepository = FakeImageRepository()) =
        PrepareImagesUseCase(images, usage, observeQuota)

    // Fills the account with stored images, spread over definitions and flashcards
    private suspend fun alreadyStored(count: Int) {
        val half = count / 2
        definitionRepository.addDefinition("c", "Terme", "Texte", images = (0 until half).map { uploaded(it) })
        flashcardRepository.addFlashcard("c", "Q", "R", images = (half until count).map { uploaded(it) })
    }

    @Test
    fun `sent images and copies are stored, links are not`() = runTest {
        usage.recordSent(7)
        definitionRepository.addDefinition("c", "Terme", "Texte", images = listOf(link, uploaded(0), copied))
        flashcardRepository.addFlashcard("c", "Q", "R", images = listOf(uploaded(1)))

        assertEquals(ImageQuota(sentThisWeek = 7, stored = 3), observeQuota().first())
    }

    @Test
    fun `picked files are sent and the other images are kept, in order`() = runTest {
        val images = FakeImageRepository()

        val result = prepare(images)(
            original = listOf(link),
            inputs = listOf(
                ImageInput.Device("content://a"),
                ImageInput.Existing(link),
                ImageInput.Device("content://b")
            )
        ).getOrThrow()

        assertEquals(listOf(ImageOrigin.UPLOAD, ImageOrigin.LINK, ImageOrigin.UPLOAD), result.map { it.origin })
        assertEquals(2, images.files.size)
        assertEquals(2, usage.sentThisWeek.value)
    }

    @Test
    fun `a new file is refused once the limit of the week is reached`() = runTest {
        usage.recordSent(ImageLimits.MAX_SENT_PER_WEEK)
        val images = FakeImageRepository()

        val result = prepare(images)(emptyList(), listOf(ImageInput.Device("content://a")))

        assertEquals(ImageError.WEEK_REACHED, (result.exceptionOrNull() as ImageException).error)
        assertTrue(images.files.isEmpty())
    }

    @Test
    fun `links can still be added once the limits are reached`() = runTest {
        usage.recordSent(ImageLimits.MAX_SENT_PER_WEEK)
        alreadyStored(ImageLimits.MAX_STORED)

        val result = prepare()(
            emptyList(),
            listOf(ImageInput.Existing(link))
        )

        assertEquals(listOf(link), result.getOrThrow())
    }

    @Test
    fun `replacing a sent image does not give its place back in the week`() = runTest {
        usage.recordSent(ImageLimits.MAX_SENT_PER_WEEK)

        val result = prepare()(original = listOf(uploaded(0)), inputs = listOf(ImageInput.Device("content://a")))

        assertEquals(ImageError.WEEK_REACHED, (result.exceptionOrNull() as ImageException).error)
    }

    @Test
    fun `once the storage is full, a stored image must be removed to add one`() = runTest {
        alreadyStored(ImageLimits.MAX_STORED)
        val newFile = ImageInput.Device("content://a")

        val refused = prepare()(original = emptyList(), inputs = listOf(newFile))
        val replaced = prepare()(original = listOf(uploaded(0)), inputs = listOf(newFile))

        assertEquals(ImageError.STORAGE_FULL, (refused.exceptionOrNull() as ImageException).error)
        assertTrue(replaced.isSuccess)
    }

    @Test
    fun `an element has at most a few images`() = runTest {
        val inputs = List(ImageLimits.MAX_PER_ELEMENT + 1) { ImageInput.Existing(link) }

        val result = prepare()(emptyList(), inputs)

        assertEquals(ImageError.TOO_MANY, (result.exceptionOrNull() as ImageException).error)
    }

    @Test
    fun `when a file fails, the files already sent are deleted`() = runTest {
        val images = FakeImageRepository(failingUris = setOf("content://bad"))

        val result = prepare(images)(
            emptyList(),
            listOf(ImageInput.Device("content://good"), ImageInput.Device("content://bad"))
        )

        assertEquals(ImageError.NETWORK, (result.exceptionOrNull() as ImageException).error)
        assertTrue(images.files.isEmpty())
        assertEquals(1, images.deleted.size)
        assertEquals(0, usage.sentThisWeek.value)
    }

    @Test
    fun `saving deletes the stored images the element no longer has`() = runTest {
        val images = FakeImageRepository()

        ReleaseImagesUseCase(images)(before = listOf(link, uploaded(0), copied), after = listOf(copied))

        assertEquals(listOf("images/me/old-0.jpg"), images.deleted)
    }

    @Test
    fun `copied images are duplicated, links are kept`() = runTest {
        val images = FakeImageRepository()

        val copies = CopyImagesUseCase(images, observeQuota)(listOf(uploaded(0), link))

        assertEquals(ImageOrigin.COPY, copies[0].origin)
        assertTrue(copies[0].storagePath in images.files)
        assertEquals(link, copies[1])
    }

    @Test
    fun `an image that cannot be duplicated points to the original`() = runTest {
        val images = FakeImageRepository(failCopies = true)

        val copies = CopyImagesUseCase(images, observeQuota)(listOf(uploaded(0)))

        assertEquals(listOf(ElementImage(url = uploaded(0).url, origin = ImageOrigin.LINK)), copies)
    }

    @Test
    fun `once the storage is full, the copied images point to the originals`() = runTest {
        alreadyStored(ImageLimits.MAX_STORED - 1)
        val images = FakeImageRepository()

        val copies = CopyImagesUseCase(images, observeQuota)(listOf(uploaded(0), uploaded(1), link))

        assertEquals(listOf(ImageOrigin.COPY, ImageOrigin.LINK, ImageOrigin.LINK), copies.map { it.origin })
        assertEquals(uploaded(1).url, copies[1].url)
        assertEquals(1, images.files.size)
        // A copy never counts in the week
        assertEquals(0, usage.sentThisWeek.value)
    }

    @Test
    fun `the clean-up keeps the files still used`() = runTest {
        val images = FakeImageRepository()

        CleanUpImagesUseCase(images)(listOf(link, uploaded(0), copied))

        assertEquals(setOf("images/me/old-0.jpg", "images/me/copy.jpg"), images.lastUsedPaths)
    }

    @Test
    fun `only http and https links are accepted`() {
        assertTrue(isValidImageLink("https://example.com/a.png"))
        assertTrue(isValidImageLink("  http://example.com/a  "))
        assertFalse(isValidImageLink("ftp://example.com/a.png"))
        assertFalse(isValidImageLink("javascript:alert(1)"))
        assertFalse(isValidImageLink("https://"))
        assertFalse(isValidImageLink("https://example.com/a b.png"))
        assertFalse(isValidImageLink("example.com/a.png"))
    }
}
