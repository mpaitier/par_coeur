package com.mpaitier.parcoeur.features.year.domain.usecases

import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.repositories.LastPlaceRepository

// Where the app opens: the last period shown, unless the user went back to the years
class GetLastPlaceUseCase(private val repository: LastPlaceRepository) {
    operator fun invoke(): YearPlace? = repository.get()
}

class SaveLastPlaceUseCase(private val repository: LastPlaceRepository) {
    operator fun invoke(place: YearPlace) = repository.set(place)
}

class ClearLastPlaceUseCase(private val repository: LastPlaceRepository) {
    operator fun invoke() = repository.clear()
}
