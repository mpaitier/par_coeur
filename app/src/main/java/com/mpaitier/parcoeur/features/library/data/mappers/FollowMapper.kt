package com.mpaitier.parcoeur.features.library.data.mappers

import com.mpaitier.parcoeur.features.library.data.models.FollowModel
import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser

fun FollowedUser.toModel(): FollowModel =
    FollowModel(id = id, userId = userId, username = username, followedAt = followedAt)

fun FollowModel.toEntity(): FollowedUser =
    FollowedUser(id = id, userId = userId, username = username, followedAt = followedAt)
