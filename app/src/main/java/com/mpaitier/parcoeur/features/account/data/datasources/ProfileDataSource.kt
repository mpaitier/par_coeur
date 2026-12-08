package com.mpaitier.parcoeur.features.account.data.datasources

import com.mpaitier.parcoeur.features.account.data.models.ProfileModel
import kotlinx.coroutines.flow.Flow

interface ProfileDataSource {
    // null when there is no profile yet, or when signed out
    fun observeProfile(): Flow<ProfileModel?>

    // Whether the user still has to choose a username; null while unknown
    fun observeNeedsSetup(): Flow<Boolean?>

    // Writes the school and the promo, never the username
    fun save(profile: ProfileModel)

    // true once the username is reserved for the user, false when another
    // user has it. Throws when the server cannot be reached.
    suspend fun claimUsername(username: String): Boolean
}
