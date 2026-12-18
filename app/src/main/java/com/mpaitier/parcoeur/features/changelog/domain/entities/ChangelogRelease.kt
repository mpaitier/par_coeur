package com.mpaitier.parcoeur.features.changelog.domain.entities

import java.time.LocalDate

// One version of CHANGELOG.md: its number ("0.5.0-beta.1"), its date (null
// for what is not published yet) and its text in Markdown: a one-line summary,
// then "### Ajouté", "### Modifié" or "### Corrigé" and their lists
data class ChangelogRelease(val version: String, val date: LocalDate?, val body: String) {
    val isUnreleased: Boolean get() = date == null
}
