package com.mpaitier.parcoeur.features.moderation.data.datasources

import kotlinx.coroutines.flow.Flow

interface TermsDataSource {
    // Version accepted by the signed-in user, 0 when none, null while unknown
    fun observeAcceptedVersion(): Flow<Int?>

    fun accept(version: Int)
}
