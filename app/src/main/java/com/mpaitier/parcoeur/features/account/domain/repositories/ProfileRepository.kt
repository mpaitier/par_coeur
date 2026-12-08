package com.mpaitier.parcoeur.features.account.domain.repositories

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // Empty profile when nothing was saved yet, or when signed out
    val profile: Flow<Profile>

    // true when the signed-in user has never saved a profile, not even an empty
    // one: the profile step is offered. null while it is not known yet.
    val needsSetup: Flow<Boolean?>

    suspend fun saveProfile(profile: Profile)
}
