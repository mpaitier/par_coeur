package com.mpaitier.parcoeur.features.image.data.mappers

import com.mpaitier.parcoeur.core.firebase.fromFirestoreMap
import com.mpaitier.parcoeur.core.firebase.toFirestoreMap
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageMapperTest {
    @Test
    fun `an unknown origin is read as a link without file`() {
        val image = ImageModel(url = "https://a.png", origin = "SOMETHING", path = "images/x.jpg").toEntity()

        assertEquals(ElementImage(url = "https://a.png", origin = ImageOrigin.LINK), image)
    }

    @Test
    fun `an image without address is dropped`() {
        val images = listOf(ImageModel(url = ""), ImageModel(url = "https://a.png")).toImageEntities()

        assertEquals(listOf("https://a.png"), images.map { it.url })
    }

    @Test
    fun `the images of a definition go through Firestore and back`() {
        val model = DefinitionTextModel(
            id = "d1",
            chapterId = "c1",
            term = "Cellule",
            content = "Unité du vivant",
            images = listOf(
                ImageModel(url = "https://a.png"),
                ImageModel(url = "https://storage/b.jpg", origin = "UPLOAD", path = "images/me/b.jpg")
            )
        )
        val serializer = DefinitionTextModel.serializer()

        assertEquals(model, serializer.fromFirestoreMap(serializer.toFirestoreMap(model)))
    }

    @Test
    fun `a definition saved before the images has none`() {
        val data = mapOf<String, Any?>("id" to "d1", "chapterId" to "c1", "term" to "T", "content" to "C")

        assertEquals(emptyList<ImageModel>(), DefinitionTextModel.serializer().fromFirestoreMap(data)?.images)
    }
}
