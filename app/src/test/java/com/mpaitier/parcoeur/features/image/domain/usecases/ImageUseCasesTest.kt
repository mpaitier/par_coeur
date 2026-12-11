package com.mpaitier.parcoeur.features.image.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.flashcard.inMemoryFlashcardRepository
import com.mpaitier.parcoeur.features.image.FakeImageRepository
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageException
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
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
    private val countUploads = ObserveUploadedImageCountUseCase(definitionRepository, flashcardRepository)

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

    // Fills the account with sent images, spread over definitions and flashcards
    private suspend fun alreadyUploaded(count: Int) {
        val half = count / 2
        definitionRepository.addDefinition("c", "Terme", "Texte", images = (0 until half).map { uploaded(it) })
        flashcardRepository.addFlashcard("c", "Q", "R", images = (half until count).map { uploaded(it) })
    }

    @Test
    fun `only the images sent from the device count`() = runTest {
        definitionRepository.addDefinition("c", "Terme", "Texte", images = listOf(link, uploaded(0), copied))
        flashcardRepository.addFlashcard("c", "Q", "R", images = listOf(uploaded(1)))

        assertEquals(2, countUploads().first())
    }

    @Test
    fun `picked files are sent and the other images are kept, in order`() = runTest {
        val images = FakeImageRepository()

        val result = PrepareImagesUseCase(images, countUploads)(
            original = listOf(link),
            inputs = listOf(
                ImageInput.Device("content://a"),
                ImageInput.Existing(link),
                ImageInput.Device("content://b")
            )
        ).getOrThrow()

        assertEquals(listOf(ImageOrigin.UPLOAD, ImageOrigin.LINK, ImageOrigin.UPLOAD), result.map { it.origin })
        assertEquals(2, images.files.size)
    }

    @Test
    fun `a new file is refused once the limit is reached`() = runTest {
        alreadyUploaded(ImageLimits.MAX_UPLOADS_PER_USER)
        val images = FakeImageRepository()

        val result = PrepareImagesUseCase(images, countUploads)(emptyList(), listOf(ImageInput.Device("content://a")))

        assertEquals(ImageError.QUOTA_REACHED, (result.exceptionOrNull() as ImageException).error)
        assertTrue(images.files.isEmpty())
    }

    @Test
    fun `links can still be added once the limit is reached`() = runTest {
        alreadyUploaded(ImageLimits.MAX_UPLOADS_PER_USER)

        val result = PrepareImagesUseCase(FakeImageRepository(), countUploads)(
            emptyList(),
            listOf(ImageInput.Existing(link))
        )

        assertEquals(listOf(link), result.getOrThrow())
    }

    @Test
    fun `replacing a sent image of the element frees its place`() = runTest {
        alreadyUploaded(ImageLimits.MAX_UPLOADS_PER_USER)

        val result = PrepareImagesUseCase(FakeImageRepository(), countUploads)(
            original = listOf(uploaded(0)),
            inputs = listOf(ImageInput.Device("content://a"))
        )

        assertTrue(result.isSuccess)
    }

    @Test
    fun `an element has at most a few images`() = runTest {
        val inputs = List(ImageLimits.MAX_PER_ELEMENT + 1) { ImageInput.Existing(link) }

        val result = PrepareImagesUseCase(FakeImageRepository(), countUploads)(emptyList(), inputs)

        assertEquals(ImageError.TOO_MANY, (result.exceptionOrNull() as ImageException).error)
    }

    @Test
    fun `when a file fails, the files already sent are deleted`() = runTest {
        val images = FakeImageRepository(failingUris = setOf("content://bad"))

        val result = PrepareImagesUseCase(images, countUploads)(
            emptyList(),
            listOf(ImageInput.Device("content://good"), ImageInput.Device("content://bad"))
        )

        assertEquals(ImageError.NETWORK, (result.exceptionOrNull() as ImageException).error)
        assertTrue(images.files.isEmpty())
        assertEquals(1, images.deleted.size)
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

        val copies = CopyImagesUseCase(images)(listOf(uploaded(0), link))

        assertEquals(ImageOrigin.COPY, copies[0].origin)
        assertTrue(copies[0].storagePath in images.files)
        assertEquals(link, copies[1])
    }

    @Test
    fun `an image that cannot be duplicated points to the original`() = runTest {
        val copies = CopyImagesUseCase(FakeImageRepository(failCopies = true))(listOf(uploaded(0)))

        assertEquals(listOf(ElementImage(url = uploaded(0).url, origin = ImageOrigin.LINK)), copies)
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
