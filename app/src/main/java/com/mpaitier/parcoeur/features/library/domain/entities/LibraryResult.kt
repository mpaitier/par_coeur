package com.mpaitier.parcoeur.features.library.domain.entities

// A search result and whether the user already has a copy of it
data class LibraryResult(val entry: LibraryEntry, val alreadyAdded: Boolean)
