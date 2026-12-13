package com.mpaitier.parcoeur.features.moderation.domain.repositories

import kotlinx.coroutines.flow.Flow

interface TermsRepository {
    // Last version of the terms accepted by the signed-in user, 0 when none.
    // null while it is not known yet, or when signed out.
    val acceptedVersion: Flow<Int?>

    suspend fun accept(version: Int)
}
