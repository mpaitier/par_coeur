package com.mpaitier.parcoeur.features.account.data.repositories

import com.mpaitier.parcoeur.features.account.data.datasources.UserDataDataSource
import com.mpaitier.parcoeur.features.account.domain.repositories.UserDataRepository
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthError
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthException
import kotlin.coroutines.cancellation.CancellationException

// deleteImages removes the files of the user in Firebase Storage, before the
// documents: once the account is gone, the rules would refuse it
class UserDataRepositoryImpl(
    private val dataSource: UserDataDataSource,
    private val deleteImages: suspend () -> Unit = {}
) : UserDataRepository {
    override suspend fun deleteAllData(): Result<Unit> = try {
        deleteImages()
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
