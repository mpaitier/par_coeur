package com.mpaitier.parcoeur.features.moderation.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.moderation.data.mappers.toEntity
import com.mpaitier.parcoeur.features.moderation.data.mappers.toModel
import com.mpaitier.parcoeur.features.moderation.data.models.ReportModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.Report
import com.mpaitier.parcoeur.features.moderation.domain.repositories.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Reads and writes go through a ListStore: Firestore in the app, memory in tests
class ReportRepositoryImpl(private val store: ListStore<ReportModel>) : ReportRepository {
    override fun getReports(): Flow<List<Report>> = store.items.map { models -> models.mapNotNull { it.toEntity() } }

    override suspend fun addReport(report: Report) {
        store.update { it + report.toModel() }
    }
}
