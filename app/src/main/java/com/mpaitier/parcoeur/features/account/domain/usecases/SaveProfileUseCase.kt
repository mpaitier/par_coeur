package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository

class SaveProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(school: String, promo: String) {
        repository.saveProfile(Profile(school = school.trim(), promo = promo.trim()))
    }
}
