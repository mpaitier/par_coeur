package com.mpaitier.parcoeur.features.moderation.domain.entities

// An author the user does not want to see in the library any more. username
// is the one shown when they were blocked, to list them in the settings.
data class BlockedUser(val id: String, val userId: String, val username: String, val blockedAt: Long)
