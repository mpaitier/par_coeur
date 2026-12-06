package com.mpaitier.parcoeur.shared.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

// Full date in the device language, for example "lundi 12 janvier 2027"
@Composable
fun rememberFullDateFormatter(): DateTimeFormatter = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL) }

// Time left before a date: "Aujourd’hui", "Demain", "J-5", or "Passée"
@Composable
fun countdownLabel(date: LocalDate, today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        days < 0 -> stringResource(R.string.countdown_past)
        days == 0L -> stringResource(R.string.countdown_today)
        days == 1L -> stringResource(R.string.countdown_tomorrow)
        else -> stringResource(R.string.countdown_days, days)
    }
}
