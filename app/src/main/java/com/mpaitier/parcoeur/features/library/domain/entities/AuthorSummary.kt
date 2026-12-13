package com.mpaitier.parcoeur.features.library.domain.entities

// A user found by their username in the library, before their page is opened
data class AuthorSummary(val ownerId: String, val username: String, val school: String, val promo: String)
