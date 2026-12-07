package com.mpaitier.parcoeur.features.account.data.datasources

import com.mpaitier.parcoeur.features.account.data.models.ProfileModel
import kotlinx.coroutines.flow.Flow

interface ProfileDataSource {
    // null when there is no profile yet, or when signed out
    fun observeProfile(): Flow<ProfileModel?>

    // Whether the server has no profile for the user; null while unknown
    fun observeMissing(): Flow<Boolean?>

    fun save(profile: ProfileModel)
}
