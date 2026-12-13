package com.mpaitier.parcoeur.features.moderation.data.repositories

import com.mpaitier.parcoeur.features.moderation.data.datasources.TermsDataSource
import com.mpaitier.parcoeur.features.moderation.domain.repositories.TermsRepository
import kotlinx.coroutines.flow.Flow

class TermsRepositoryImpl(private val dataSource: TermsDataSource) : TermsRepository {
    override val acceptedVersion: Flow<Int?> = dataSource.observeAcceptedVersion()

    override suspend fun accept(version: Int) = dataSource.accept(version)
}
