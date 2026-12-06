package com.mpaitier.parcoeur.features.calendar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.utils.monthGrid
import com.mpaitier.parcoeur.core.utils.weekDays
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields

private const val PAST_ALPHA = 0.35f
private const val LUMINANCE_THRESHOLD = 0.5f

// Month view: header with arrows, week days, then one cell per day.
// A day with deadlines takes the color of their courses (one band per course),
// past days are greyed out and today is outlined.
@Composable
fun CalendarMonth(
    month: YearMonth,
    today: LocalDate,
    deadlinesByDate: Map<LocalDate, List<DeadlineDetails>>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    // Observable locale: the screen updates if the user changes the phone language
    val locale = LocalLocale.current.platformLocale
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val titleFormatter = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPreviousMonth) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = stringResource(R.string.calendar_previous_month)
                )
            }
            Text(
                text = titleFormatter.format(month).replaceFirstChar { it.titlecase(locale) },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onNextMonth) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.calendar_next_month)
                )
            }
        }
        Row {
            weekDays(firstDayOfWeek).forEach { day ->
                Text(
                    text = day.getDisplayName(TextStyle.NARROW, locale),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        monthGrid(month, firstDayOfWeek).chunked(7).forEach { week ->
            Row {
                week.forEach { date ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp)
                    ) {
                        if (date != null) {
                            DayCell(
                                date = date,
                                today = today,
                                courseColors = deadlinesByDate[date].orEmpty().map { it.course.color }.distinct(),
                                onClick = { onDayClick(date) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, today: LocalDate, courseColors: List<Int>, onClick: () -> Unit) {
    val isPast = date.isBefore(today)
    val alpha = if (isPast) PAST_ALPHA else 1f
    val shape = RoundedCornerShape(8.dp)
    val colors = courseColors.map { Color(it).copy(alpha = alpha) }
    val textColor = when {
        colors.isEmpty() -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (isPast) PAST_ALPHA else 1f)
        colors.first().luminance() > LUMINANCE_THRESHOLD -> Color.Black
        else -> Color.White
    }
    val todayBorder = if (date == today) {
        Modifier.border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = shape)
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .then(todayBorder)
            .clickable(enabled = colors.isNotEmpty(), onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // One vertical band per course having a deadline that day
        Row(modifier = Modifier.fillMaxSize()) {
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(color)
                )
            }
        }
        Text(
            text = date.dayOfMonth.toString(),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
