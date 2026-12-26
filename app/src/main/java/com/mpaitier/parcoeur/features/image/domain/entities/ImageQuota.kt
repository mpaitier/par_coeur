package com.mpaitier.parcoeur.features.image.domain.entities

// Where the user stands: images sent from their device since Monday, and
// images stored for them (sent ones and copies from the library). Links never count.
data class ImageQuota(val sentThisWeek: Int = 0, val stored: Int = 0) {
    // Images that can still be sent before next Monday
    val leftThisWeek: Int get() = (ImageLimits.MAX_SENT_PER_WEEK - sentThisWeek).coerceAtLeast(0)

    val isWeekReached: Boolean get() = sentThisWeek >= ImageLimits.MAX_SENT_PER_WEEK

    val isStorageFull: Boolean get() = stored >= ImageLimits.MAX_STORED

    // The quota once an editor is saved. Removing an image frees its place in
    // the storage, but not in the week: it was sent all the same. original is
    // what the element had when the editor opened.
    fun afterSave(original: List<ElementImage>, inputs: List<ImageInput>): ImageQuota {
        val kept = inputs.filterIsInstance<ImageInput.Existing>().map { it.image }
        val removed = countStored(original.filterNot { it in kept })
        val added = inputs.count { it is ImageInput.Device }
        return ImageQuota(sentThisWeek = sentThisWeek + added, stored = stored - removed + added)
    }
}

fun countStored(images: List<ElementImage>): Int = images.count { it.isStored }
