package com.mpaitier.parcoeur.features.account.domain.entities

// What the user tells about themselves, shown later with the items they share.
// username is unique among all users and case sensitive; empty until chosen.
data class Profile(val username: String = "", val school: String = "", val promo: String = "")
