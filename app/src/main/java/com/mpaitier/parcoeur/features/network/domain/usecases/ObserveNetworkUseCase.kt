package com.mpaitier.parcoeur.features.network.domain.usecases

import com.mpaitier.parcoeur.features.network.domain.repositories.NetworkRepository
import kotlinx.coroutines.flow.StateFlow

// true while the phone can reach the internet. Offline, what the user writes
// stays in the Firestore cache and is sent once the network is back; only the
// library, which reads what others share, needs the network.
class ObserveNetworkUseCase(private val repository: NetworkRepository) {
    operator fun invoke(): StateFlow<Boolean> = repository.isOnline
}
