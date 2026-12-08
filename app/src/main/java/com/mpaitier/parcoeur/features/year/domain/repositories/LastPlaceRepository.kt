package com.mpaitier.parcoeur.features.year.domain.repositories

import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace

// Last period opened, kept on the phone: the app opens there at launch.
// Cleared when the user goes back to the list of years.
interface LastPlaceRepository {
    fun get(): YearPlace?

    fun set(place: YearPlace)

    fun clear()
}
