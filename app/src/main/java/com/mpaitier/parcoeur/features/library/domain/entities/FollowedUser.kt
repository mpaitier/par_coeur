package com.mpaitier.parcoeur.features.library.domain.entities

// A user followed to find their page again from the library. username is the
// one seen last on their page. Nobody is told who follows them.
data class FollowedUser(val id: String, val userId: String, val username: String, val followedAt: Long)
