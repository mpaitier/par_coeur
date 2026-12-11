package com.mpaitier.parcoeur.features.image.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.usecases.countUploads

private const val SEPARATOR = "\t"
private const val EXISTING = "E"
private const val DEVICE = "D"

// Keeps the images of an editor when the screen is rotated or the app is
// put in the background. Each image becomes one line of text.
val ImageInputListSaver: Saver<List<ImageInput>, Any> = listSaver(
    save = { list -> list.map { it.encode() } },
    restore = { lines -> lines.mapNotNull { it.decodeImageInput() } }
)

private fun ImageInput.encode(): String = when (this) {
    is ImageInput.Existing -> listOf(EXISTING, image.origin.name, image.storagePath, image.url).joinToString(SEPARATOR)
    is ImageInput.Device -> listOf(DEVICE, uri).joinToString(SEPARATOR)
}

private fun String.decodeImageInput(): ImageInput? {
    val parts = split(SEPARATOR, limit = 4)
    return when (parts.firstOrNull()) {
        EXISTING -> parts.takeIf { it.size == 4 }?.let { (_, origin, path, url) ->
            val imageOrigin = ImageOrigin.entries.firstOrNull { it.name == origin } ?: ImageOrigin.LINK
            ImageInput.Existing(ElementImage(url = url, origin = imageOrigin, storagePath = path))
        }

        DEVICE -> parts.getOrNull(1)?.let { ImageInput.Device(it) }

        else -> null
    }
}

fun List<ElementImage>.toImageInputs(): List<ImageInput> = map { ImageInput.Existing(it) }

// What Coil loads: the web address, or the file picked on the device
val ImageInput.displayModel: Any
    get() = when (this) {
        is ImageInput.Existing -> image.url
        is ImageInput.Device -> uri.toUri()
    }

// Images the user will have sent once this editor is saved: the current count,
// without the sent images removed from the element, with the new files
fun uploadsAfterSave(uploadedCount: Int, original: List<ElementImage>, inputs: List<ImageInput>): Int {
    val kept = inputs.filterIsInstance<ImageInput.Existing>().map { it.image }
    val removed = countUploads(original) - countUploads(original.filter { it in kept })
    return uploadedCount - removed + inputs.count { it is ImageInput.Device }
}

@Composable
fun imageErrorMessage(error: ImageError): String = when (error) {
    ImageError.QUOTA_REACHED -> stringResource(R.string.image_error_quota, ImageLimits.MAX_UPLOADS_PER_USER)
    ImageError.TOO_MANY -> stringResource(R.string.image_error_too_many, ImageLimits.MAX_PER_ELEMENT)
    ImageError.NETWORK -> stringResource(R.string.image_error_network)
    ImageError.UNREADABLE -> stringResource(R.string.image_error_unreadable)
}
