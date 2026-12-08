package com.mpaitier.parcoeur.features.year.data.repositories

import android.content.SharedPreferences
import androidx.core.content.edit
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.repositories.LastPlaceRepository

// In the SharedPreferences of the phone: each phone opens where it was left
class LastPlaceRepositoryImpl(private val preferences: SharedPreferences) : LastPlaceRepository {
    override fun get(): YearPlace? {
        if (!preferences.contains(PERIOD_KEY)) return null
        return YearPlace(
            yearId = preferences.getString(YEAR_KEY, null).orEmpty(),
            period = preferences.getInt(PERIOD_KEY, 0)
        )
    }

    override fun set(place: YearPlace) = preferences.edit {
        putString(YEAR_KEY, place.yearId)
        putInt(PERIOD_KEY, place.period)
    }

    override fun clear() = preferences.edit {
        remove(YEAR_KEY)
        remove(PERIOD_KEY)
    }

    private companion object {
        const val YEAR_KEY = "last_year_id"
        const val PERIOD_KEY = "last_period"
    }
}
