package com.mpaitier.parcoeur.features.account.domain.repositories

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    // Empty profile when nothing was saved yet, or when signed out
    val profile: Flow<Profile>

    // true while the signed-in user has no username: the profile step is shown.
    // null while it is not known yet.
    val needsSetup: Flow<Boolean?>

    // Saves the school and the promo; the username is only changed by claimUsername
    suspend fun saveProfile(profile: Profile)

    // Reserves the username (already validated) and frees the previous one.
    // Fails with a UsernameException (TAKEN, NETWORK).
    suspend fun claimUsername(username: String): Result<Unit>
}
