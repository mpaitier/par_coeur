package com.mpaitier.parcoeur.features.update.domain.entities

// Where the installed app stands compared with the last version published
sealed interface UpdateStatus {
    // The server could not be read and nothing is in the cache: nothing to say
    data object Unknown : UpdateStatus

    data object UpToDate : UpdateStatus

    // A newer version exists, and this one keeps working
    data class Available(val versionName: String, val updateUrl: String) : UpdateStatus

    // This version no longer works with the data online: the app cannot be used
    data class Required(val versionName: String, val updateUrl: String) : UpdateStatus
}
