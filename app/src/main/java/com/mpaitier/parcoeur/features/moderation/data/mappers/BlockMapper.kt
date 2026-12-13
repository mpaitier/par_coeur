package com.mpaitier.parcoeur.features.moderation.data.mappers

import com.mpaitier.parcoeur.features.moderation.data.models.BlockModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.BlockedUser

fun BlockedUser.toModel(): BlockModel = BlockModel(id = id, userId = userId, username = username, blockedAt = blockedAt)

fun BlockModel.toEntity(): BlockedUser =
    BlockedUser(id = id, userId = userId, username = username, blockedAt = blockedAt)
