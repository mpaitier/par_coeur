package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.flow.first

// Changing semesters for trimesters (or back) moves each course of the year
// to the period of the same season: S1 <-> T1, S2 <-> T3, T2 -> S2
class UpdateYearUseCase(private val repository: YearRepository, private val courseRepository: CourseRepository) {
    suspend operator fun invoke(
        id: String,
        level: StudyLevel,
        naming: LevelNaming,
        color: Int,
        periodType: PeriodType
    ) {
        val previous = repository.getYear(id).first() ?: return
        repository.updateYear(id, level, naming, color, periodType)
        if (previous.periodType == periodType) return
        courseRepository.getCourses().first()
            .filter { it.yearId == id }
            .forEach { course ->
                val period = previous.periodType.convert(course.period, periodType)
                if (period != course.period) courseRepository.moveCourse(course.id, id, period)
            }
    }
}
