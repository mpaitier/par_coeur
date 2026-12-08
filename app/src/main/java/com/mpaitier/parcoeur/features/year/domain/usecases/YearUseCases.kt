package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.flow.Flow

class GetYearsUseCase(private val repository: YearRepository) {
    operator fun invoke(): Flow<List<StudyYear>> = repository.getYears()
}

class GetYearUseCase(private val repository: YearRepository) {
    operator fun invoke(id: String): Flow<StudyYear?> = repository.getYear(id)
}
