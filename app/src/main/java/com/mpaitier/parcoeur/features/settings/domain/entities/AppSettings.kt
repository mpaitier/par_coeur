package com.mpaitier.parcoeur.features.settings.domain.entities

enum class ThemeMode {
    // Follows the phone setting
    SYSTEM,
    LIGHT,
    DARK
}

data class AppSettings(val themeMode: ThemeMode = ThemeMode.SYSTEM, val notificationsEnabled: Boolean = true)
