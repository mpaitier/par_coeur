package com.mpaitier.parcoeur.features.image.data.sync

import android.content.SharedPreferences
import androidx.core.content.edit

// When the images of each user were last cleaned up from this phone, in ms (0 = never)
interface ImageCleanupDates {
    fun get(userId: String): Long

    fun set(userId: String, millis: Long)
}

class ImageCleanupDatesImpl(private val preferences: SharedPreferences) : ImageCleanupDates {
    override fun get(userId: String): Long = preferences.getLong(key(userId), 0L)

    override fun set(userId: String, millis: Long) = preferences.edit { putLong(key(userId), millis) }

    private fun key(userId: String) = "$KEY_PREFIX$userId"

    private companion object {
        const val KEY_PREFIX = "image_cleanup_"
    }
}
