package com.mpaitier.parcoeur.features.network.domain.repositories

import kotlinx.coroutines.flow.StateFlow

// Whether the phone can reach the internet right now
interface NetworkRepository {
    val isOnline: StateFlow<Boolean>
}
