package com.mpaitier.parcoeur.features.account.domain.repositories

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // Empty profile when nothing was saved yet, or when signed out
    val profile: Flow<Profile>

    suspend fun saveProfile(profile: Profile)
}
