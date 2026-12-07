package com.mpaitier.parcoeur.features.account.domain.repositories

// Everything stored for the signed-in user: courses, chapters, definitions,
// progress, deadlines and profile. Failures are AuthException.
interface UserDataRepository {
    // Needs the network: refused offline rather than left waiting
    suspend fun deleteAllData(): Result<Unit>
}
