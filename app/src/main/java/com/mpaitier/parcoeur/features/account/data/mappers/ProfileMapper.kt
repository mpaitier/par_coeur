package com.mpaitier.parcoeur.features.account.data.mappers

import com.mpaitier.parcoeur.features.account.data.models.ProfileModel
import com.mpaitier.parcoeur.features.account.domain.entities.Profile

fun ProfileModel.toEntity(): Profile = Profile(username = username, school = school, promo = promo)

fun Profile.toModel(): ProfileModel = ProfileModel(username = username, school = school, promo = promo)
