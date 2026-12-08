package com.mpaitier.parcoeur.features.year.data.repositories

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.year.data.mappers.toEntity
import com.mpaitier.parcoeur.features.year.data.mappers.toModel
import com.mpaitier.parcoeur.features.year.data.models.YearModel
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Reads and writes go through a ListStore: Firestore in the app, memory in tests
class YearRepositoryImpl(private val store: ListStore<YearModel>) : YearRepository {
    override fun getYears(): Flow<List<StudyYear>> = store.items.map { models ->
        models.map { it.toEntity() }.sortedWith(compareBy({ it.level.number }, { it.createdAt }))
    }

    override fun getYear(id: String): Flow<StudyYear?> =
        store.items.map { models -> models.firstOrNull { it.id == id }?.toEntity() }

    override suspend fun addYear(year: StudyYear) {
        store.update { it + year.toModel() }
    }

    override suspend fun updateYear(
        id: String,
        level: StudyLevel,
        naming: LevelNaming,
        color: Int,
        periodType: PeriodType
    ) {
        store.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(level = level.name, naming = naming.name, color = color, periodType = periodType.name)
                } else {
                    it
                }
            }
        }
    }

    override suspend fun deleteYear(id: String) {
        store.update { list -> list.filterNot { it.id == id } }
    }
}
