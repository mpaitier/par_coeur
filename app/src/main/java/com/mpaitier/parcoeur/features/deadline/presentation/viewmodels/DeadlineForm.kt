package com.mpaitier.parcoeur.features.deadline.presentation.viewmodels

import java.time.LocalDate

// What the user entered in the deadline dialog
data class DeadlineForm(
    val title: String,
    val date: LocalDate,
    val chapterIds: List<String>,
    val reminderDays: List<Int>
)
