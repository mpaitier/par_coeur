package com.mpaitier.parcoeur.features.image.data.models

// Images sent during a week, named after the date of its Monday (2026-12-21).
// Empty when the user has not sent any image yet.
data class ImageUsageModel(val week: String = "", val count: Int = 0)
