package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import java.util.UUID

// clock gives the current time in epoch milliseconds; tests replace it
class AddYearUseCase(
    private val repository: YearRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(level: StudyLevel, naming: LevelNaming, color: Int, periodType: PeriodType): StudyYear {
        val year = StudyYear(
            id = UUID.randomUUID().toString(),
            level = level,
            naming = naming,
            color = color,
            periodType = periodType,
            createdAt = clock()
        )
        repository.addYear(year)
        return year
    }
}
