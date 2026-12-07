package com.mpaitier.parcoeur.features.account.domain.repositories

import kotlinx.coroutines.flow.Flow

// School names typed by every user, offered as suggestions in the profile
interface SchoolRepository {
    val schools: Flow<List<String>>

    suspend fun addSchool(name: String)
}
