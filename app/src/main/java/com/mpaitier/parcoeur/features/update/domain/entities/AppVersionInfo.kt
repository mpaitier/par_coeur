package com.mpaitier.parcoeur.features.update.domain.entities

// What the server says about the versions of the app (document config/app).
// latestVersionCode is the last version published; minVersionCode the oldest
// one that still works with the data and the rules of Firestore. updateUrl
// opens the page where the app is updated.
data class AppVersionInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val minVersionCode: Int,
    val updateUrl: String
)
