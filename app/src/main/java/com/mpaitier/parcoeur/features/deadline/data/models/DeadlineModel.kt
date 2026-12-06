package com.mpaitier.parcoeur.features.deadline.data.models

// date is an ISO-8601 string (2027-01-12)
data class DeadlineModel(val id: String, val courseId: String, val title: String, val date: String)
