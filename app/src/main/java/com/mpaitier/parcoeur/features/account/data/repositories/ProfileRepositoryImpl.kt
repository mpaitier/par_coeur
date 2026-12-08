package com.mpaitier.parcoeur.features.account.data.repositories

import com.mpaitier.parcoeur.features.account.data.datasources.ProfileDataSource
import com.mpaitier.parcoeur.features.account.data.mappers.toEntity
import com.mpaitier.parcoeur.features.account.data.mappers.toModel
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepositoryImpl(private val dataSource: ProfileDataSource) : ProfileRepository {
    override val profile: Flow<Profile> = dataSource.observeProfile().map { it?.toEntity() ?: Profile() }

    override val needsSetup: Flow<Boolean?> = dataSource.observeMissing()

    override suspend fun saveProfile(profile: Profile) = dataSource.save(profile.toModel())
}
