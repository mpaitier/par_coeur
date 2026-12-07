package com.mpaitier.parcoeur.features.account.data.repositories

import com.mpaitier.parcoeur.features.account.data.datasources.UserDataDataSource
import com.mpaitier.parcoeur.features.account.domain.repositories.UserDataRepository
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import kotlin.coroutines.cancellation.CancellationException

class UserDataRepositoryImpl(private val dataSource: UserDataDataSource) : UserDataRepository {
    override suspend fun deleteAllData(): Result<Unit> = try {
        dataSource.deleteAll()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: AuthException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(AuthException(AuthError.UNKNOWN, e))
    }
}
