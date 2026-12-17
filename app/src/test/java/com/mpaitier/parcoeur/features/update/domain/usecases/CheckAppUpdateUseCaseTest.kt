package com.mpaitier.parcoeur.features.update.domain.usecases

import com.mpaitier.parcoeur.features.update.domain.entities.AppVersionInfo
import com.mpaitier.parcoeur.features.update.domain.entities.UpdateStatus
import com.mpaitier.parcoeur.features.update.domain.repositories.AppVersionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckAppUpdateUseCaseTest {
    private val info = AppVersionInfo(
        latestVersionCode = 9,
        latestVersionName = "0.5.1",
        minVersionCode = 8,
        updateUrl = "https://example.com/app"
    )

    @Test
    fun `a version below the minimum must be updated`() {
        assertEquals(UpdateStatus.Required("0.5.1", "https://example.com/app"), updateStatusOf(7, info))
    }

    @Test
    fun `a version allowed but not the last one is offered an update`() {
        assertEquals(UpdateStatus.Available("0.5.1", "https://example.com/app"), updateStatusOf(8, info))
    }

    @Test
    fun `the last version, or a newer one being tested, is up to date`() {
        assertEquals(UpdateStatus.UpToDate, updateStatusOf(9, info))
        assertEquals(UpdateStatus.UpToDate, updateStatusOf(10, info))
    }

    @Test
    fun `nothing is known when the server cannot be read`() = runTest {
        val unreadable = object : AppVersionRepository {
            override suspend fun getVersionInfo(): AppVersionInfo? = null
        }
        val readable = object : AppVersionRepository {
            override suspend fun getVersionInfo(): AppVersionInfo = info
        }

        assertEquals(UpdateStatus.Unknown, CheckAppUpdateUseCase(unreadable, currentVersionCode = 7)())
        assertEquals(UpdateStatus.UpToDate, CheckAppUpdateUseCase(readable, currentVersionCode = 9)())
    }
}
