package com.mpaitier.parcoeur.core.session

import kotlinx.coroutines.flow.Flow

// Id of the signed-in user, for the data sources that store data per user.
// Kept apart from the auth feature so the data layer of the other features
// does not depend on it.
interface UserSession {
    // null when signed out
    val userId: Flow<String?>

    fun currentUserId(): String?
}
