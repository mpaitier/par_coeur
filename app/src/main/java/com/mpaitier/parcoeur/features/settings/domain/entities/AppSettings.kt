package com.mpaitier.parcoeur.features.settings.domain.entities

enum class ThemeMode {
    // Follows the phone setting
    SYSTEM,
    LIGHT,
    DARK
}

// vibrationsEnabled: the phone vibrates on a mistake (a flashcard saved without its answer...)
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val vibrationsEnabled: Boolean = true
)
