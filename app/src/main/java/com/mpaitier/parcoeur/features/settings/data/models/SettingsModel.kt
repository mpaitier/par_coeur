package com.mpaitier.parcoeur.features.settings.data.models

import kotlinx.serialization.Serializable

// The theme is stored as text (the enum name)
@Serializable
data class SettingsModel(
    val themeMode: String = "SYSTEM",
    val notificationsEnabled: Boolean = true,
    val vibrationsEnabled: Boolean = true
)
