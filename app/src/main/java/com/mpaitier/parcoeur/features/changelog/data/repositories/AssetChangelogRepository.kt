package com.mpaitier.parcoeur.features.changelog.data.repositories

import android.content.Context
import com.mpaitier.parcoeur.features.changelog.domain.repositories.ChangelogRepository
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Reads the CHANGELOG.md that Gradle copies into the assets of the app (task
// copyChangelog of app/build.gradle.kts)
class AssetChangelogRepository(private val context: Context) : ChangelogRepository {
    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        try {
            context.assets.open(FILE_NAME).bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            null
        }
    }

    private companion object {
        const val FILE_NAME = "CHANGELOG.md"
    }
}
