package com.mpaitier.parcoeur.features.account.data.datasources

import kotlinx.coroutines.flow.Flow

interface SchoolDataSource {
    fun observeSchools(): Flow<List<String>>

    fun add(name: String)
}
