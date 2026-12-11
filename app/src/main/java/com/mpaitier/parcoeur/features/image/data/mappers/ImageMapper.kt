package com.mpaitier.parcoeur.features.image.data.mappers

import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin

// An unknown origin (corrupted data) is read as a link: the image still shows
// and never counts in the limit
fun ImageModel.toEntity(): ElementImage {
    val imageOrigin = ImageOrigin.entries.firstOrNull { it.name == origin } ?: ImageOrigin.LINK
    return ElementImage(
        url = url,
        origin = imageOrigin,
        storagePath = if (imageOrigin == ImageOrigin.LINK) "" else path
    )
}

fun ElementImage.toModel(): ImageModel = ImageModel(url = url, origin = origin.name, path = storagePath)

fun List<ImageModel>.toImageEntities(): List<ElementImage> = filter { it.url.isNotBlank() }.map { it.toEntity() }

fun List<ElementImage>.toImageModels(): List<ImageModel> = map { it.toModel() }
