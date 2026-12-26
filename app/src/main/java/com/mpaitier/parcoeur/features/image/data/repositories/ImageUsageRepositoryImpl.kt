package com.mpaitier.parcoeur.features.image.data.repositories

import com.mpaitier.parcoeur.features.image.data.datasources.ImageUsageDataSource
import com.mpaitier.parcoeur.features.image.domain.repositories.ImageUsageRepository
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ImageUsageRepositoryImpl(
    private val dataSource: ImageUsageDataSource,
    private val today: () -> LocalDate = { LocalDate.now() }
) : ImageUsageRepository {
    // A count saved during another week is worth nothing any more
    override val sentThisWeek: Flow<Int> = dataSource.observe().map { if (it.week == currentWeek()) it.count else 0 }

    override suspend fun recordSent(count: Int) {
        val week = currentWeek()
        val isNewWeek = dataSource.observe().first().week != week
        dataSource.add(week = week, count = count, isNewWeek = isNewWeek)
    }

    // Date of the Monday, as 2026-12-21
    private fun currentWeek(): String = today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
}
