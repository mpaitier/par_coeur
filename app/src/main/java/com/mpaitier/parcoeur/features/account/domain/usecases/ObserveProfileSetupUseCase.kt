package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

// Whether to offer the profile step (school, class year) after an account is
// created: true until a profile is saved, null while it is not known
class ObserveProfileSetupUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<Boolean?> = repository.needsSetup.distinctUntilChanged()
}
