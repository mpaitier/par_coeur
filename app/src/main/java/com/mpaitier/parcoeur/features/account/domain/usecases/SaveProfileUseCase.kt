package com.mpaitier.parcoeur.features.account.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.account.domain.repositories.SchoolRepository

// Saves the school and the promo. The school also joins the shared list, so
// the next users find it.
class SaveProfileUseCase(private val repository: ProfileRepository, private val schoolRepository: SchoolRepository) {
    suspend operator fun invoke(school: String, promo: String) {
        val profile = Profile(school = school.trim(), promo = promo.trim())
        repository.saveProfile(profile)
        if (profile.school.isNotEmpty()) schoolRepository.addSchool(profile.school)
    }
}
