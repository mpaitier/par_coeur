package com.mpaitier.parcoeur.features.account.data.repositories

import com.mpaitier.parcoeur.features.account.data.datasources.SchoolDataSource
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository
import kotlinx.coroutines.flow.Flow

class SchoolRepositoryImpl(private val dataSource: SchoolDataSource) : SchoolRepository {
    override val schools: Flow<List<String>> = dataSource.observeSchools()

    override suspend fun addSchool(name: String) = dataSource.add(name)
}
