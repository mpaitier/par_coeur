package com.mpaitier.parcoeur.features.image.data.models

import kotlinx.serialization.Serializable

// An image in the "images" list of a definition or a flashcard (Firestore).
// origin is the ImageOrigin name; path is the file in Firebase Storage,
// empty for a link.
@Serializable
data class ImageModel(val url: String, val origin: String = "LINK", val path: String = "")
