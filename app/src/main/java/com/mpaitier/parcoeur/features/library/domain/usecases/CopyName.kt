package com.mpaitier.parcoeur.features.library.domain.usecases

// Name given to a copy: the one typed by the user, or the original when left blank
internal fun copyName(name: String?, original: String): String = name?.trim()?.takeIf { it.isNotEmpty() } ?: original
