package com.mpaitier.parcoeur.core.firebase

// Value of the "visibility" field, read by the Firestore rules and the library:
// whether the item is really visible to others, its parents included
const val VISIBILITY_PUBLIC = "PUBLIC"
const val VISIBILITY_PRIVATE = "PRIVATE"

fun visibilityOf(isShared: Boolean): String = if (isShared) VISIBILITY_PUBLIC else VISIBILITY_PRIVATE
