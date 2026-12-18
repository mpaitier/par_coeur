package com.mpaitier.parcoeur.features.changelog.data.repositories

import android.content.SharedPreferences
import androidx.core.content.edit
import com.mpaitier.parcoeur.features.changelog.domain.repositories.NewsAnnouncementRepository

// In the SharedPreferences of the phone: the window shows once per phone
class NewsAnnouncementRepositoryImpl(private val preferences: SharedPreferences) : NewsAnnouncementRepository {
    override fun lastAnnouncedVersion(): String? = preferences.getString(KEY, null)

    override fun setLastAnnouncedVersion(version: String) = preferences.edit { putString(KEY, version) }

    private companion object {
        const val KEY = "last_announced_news_version"
    }
}
