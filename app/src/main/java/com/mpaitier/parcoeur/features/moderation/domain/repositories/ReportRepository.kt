package com.mpaitier.parcoeur.features.moderation.domain.repositories

import com.mpaitier.parcoeur.features.moderation.domain.entities.Report
import kotlinx.coroutines.flow.Flow

// The reports sent by the signed-in user. Nobody else can read them: they are
// reviewed from the Firebase console.
interface ReportRepository {
    fun getReports(): Flow<List<Report>>

    suspend fun addReport(report: Report)
}
