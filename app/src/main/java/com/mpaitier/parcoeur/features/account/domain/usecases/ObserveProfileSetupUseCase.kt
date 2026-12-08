package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

// Whether to show the profile step: true until a username is chosen, also for
// the accounts created before usernames existed. null while it is not known.
class ObserveProfileSetupUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<Boolean?> = repository.needsSetup.distinctUntilChanged()
}
