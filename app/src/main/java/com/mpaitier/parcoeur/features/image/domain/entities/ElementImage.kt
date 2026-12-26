package com.mpaitier.parcoeur.features.image.domain.entities

// Where an image comes from. An UPLOAD counts in the limit of the week, a COPY
// (a file duplicated from the library) only in the stored images, and a LINK
// (a web address) in neither. See ImageQuota.
enum class ImageOrigin {
    LINK,
    UPLOAD,
    COPY
}

// An image shown with a definition or with the question of a flashcard.
// url is what is displayed; storagePath is the file in Firebase Storage,
// empty for a link.
data class ElementImage(val url: String, val origin: ImageOrigin, val storagePath: String = "") {
    val isStored: Boolean get() = origin != ImageOrigin.LINK && storagePath.isNotEmpty()
}

// An image in an editor, before saving: already saved (or a link), or a file
// picked on the device that is sent when the element is saved
sealed interface ImageInput {
    data class Existing(val image: ElementImage) : ImageInput

    // uri is the content:// address given by the photo picker
    data class Device(val uri: String) : ImageInput
}

object ImageLimits {
    // Images sent from the device, from Monday to Sunday
    const val MAX_SENT_PER_WEEK = 50

    // Images stored for a user, sent or copied from the library
    const val MAX_STORED = 1000

    // Images of one definition or of one flashcard question
    const val MAX_PER_ELEMENT = 5
}

enum class ImageError {
    // The user already sent MAX_SENT_PER_WEEK images this week
    WEEK_REACHED,

    // MAX_STORED images are already stored for the user
    STORAGE_FULL,

    // More than MAX_PER_ELEMENT images on the element
    TOO_MANY,

    // Offline, or Firebase Storage did not answer
    NETWORK,

    // The picked file could not be read as an image
    UNREADABLE
}

class ImageException(val error: ImageError, cause: Throwable? = null) : Exception(error.name, cause)

// Only http and https links are kept: the other schemes cannot be loaded or are unsafe
fun isValidImageLink(link: String): Boolean {
    val trimmed = link.trim()
    val scheme = trimmed.substringBefore("://", missingDelimiterValue = "").lowercase()
    return (scheme == "http" || scheme == "https") &&
        trimmed.length > scheme.length + 3 &&
        trimmed.none { it.isWhitespace() }
}
