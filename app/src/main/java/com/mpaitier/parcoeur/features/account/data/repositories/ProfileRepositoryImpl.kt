package com.mpaitier.parcoeur.features.account.data.repositories

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.mpaitier.parcoeur.features.account.data.datasources.ProfileDataSource
import com.mpaitier.parcoeur.features.account.data.mappers.toEntity
import com.mpaitier.parcoeur.features.account.data.mappers.toModel
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameError
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameException
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepositoryImpl(private val dataSource: ProfileDataSource) : ProfileRepository {
    override val profile: Flow<Profile> = dataSource.observeProfile().map { it?.toEntity() ?: Profile() }

    override val needsSetup: Flow<Boolean?> = dataSource.observeNeedsSetup()

    override suspend fun saveProfile(profile: Profile) = dataSource.save(profile.toModel())

    override suspend fun claimUsername(username: String): Result<Unit> = try {
        if (dataSource.claimUsername(username)) {
            Result.success(Unit)
        } else {
            Result.failure(UsernameException(UsernameError.TAKEN))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(UsernameException(e.toUsernameError(), e))
    }
}

// Firestore refuses a transaction it cannot send with UNAVAILABLE
private fun Exception.toUsernameError(): UsernameError = when {
    this is FirebaseNetworkException -> UsernameError.NETWORK
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE -> UsernameError.NETWORK
    else -> UsernameError.UNKNOWN
}
