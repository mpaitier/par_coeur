package com.mpaitier.parcoeur.features.year.domain.repositories

import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import kotlinx.coroutines.flow.Flow

interface YearRepository {
    // Sorted by level, then by creation
    fun getYears(): Flow<List<StudyYear>>

    fun getYear(id: String): Flow<StudyYear?>

    suspend fun addYear(year: StudyYear)

    suspend fun updateYear(id: String, level: StudyLevel, naming: LevelNaming, color: Int, periodType: PeriodType)

    suspend fun deleteYear(id: String)
}
