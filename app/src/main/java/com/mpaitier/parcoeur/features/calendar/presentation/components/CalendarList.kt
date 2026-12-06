package com.mpaitier.parcoeur.features.calendar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.core.utils.monthGrid
import com.mpaitier.parcoeur.core.utils.weekDays
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

private const val PAST_ALPHA = 0.4f
private const val LUMINANCE_THRESHOLD = 0.5f

// Months scrolled from top to bottom. The name of the month at the top of the list and
// the week days stay pinned above it. A day with deadlines takes the color of their
// courses (one band per course), past days are greyed out and today is outlined.
@Composable
fun CalendarList(
    months: List<YearMonth>,
    initialMonthIndex: Int,
    today: LocalDate,
    deadlinesByDate: Map<LocalDate, List<DeadlineDetails>>,
    onDayClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    // Observable locale: the screen updates if the user changes the phone language
    val locale = LocalLocale.current.platformLocale
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val titleFormatter = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialMonthIndex)
    // Read through derivedStateOf so that scrolling only recomposes when the month changes
    val visibleMonth by remember(months) { derivedStateOf { months.getOrNull(listState.firstVisibleItemIndex) } }

    Column(modifier = modifier) {
        Text(
            text = visibleMonth?.let { monthTitle(it, titleFormatter, locale) }.orEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        WeekDaysHeader(firstDayOfWeek = firstDayOfWeek, locale = locale)
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            items(items = months, key = { it.toString() }) { month ->
                MonthSection(
                    month = month,
                    title = monthTitle(month, titleFormatter, locale),
                    firstDayOfWeek = firstDayOfWeek,
                    today = today,
                    deadlinesByDate = deadlinesByDate,
                    onDayClick = onDayClick
                )
            }
        }
    }
}

private fun monthTitle(month: YearMonth, formatter: DateTimeFormatter, locale: Locale): String =
    formatter.format(month).replaceFirstChar { it.titlecase(locale) }

@Composable
private fun WeekDaysHeader(firstDayOfWeek: DayOfWeek, locale: Locale) {
    Row(modifier = Modifier.padding(bottom = 4.dp)) {
        weekDays(firstDayOfWeek).forEach { day ->
            Text(
                text = day.getDisplayName(TextStyle.NARROW, locale),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MonthSection(
    month: YearMonth,
    title: String,
    firstDayOfWeek: DayOfWeek,
    today: LocalDate,
    deadlinesByDate: Map<LocalDate, List<DeadlineDetails>>,
    onDayClick: (LocalDate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 8.dp, top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        monthGrid(month, firstDayOfWeek).chunked(7).forEach { week ->
            Row {
                week.forEach { date ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(3.dp)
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
    val shape = RoundedCornerShape(12.dp)
    val colors = courseColors.map { Color(it).copy(alpha = alpha) }
    val emptyBackground = if (isPast) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val textColor = when {
        colors.isEmpty() -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (isPast) PAST_ALPHA * 2 else 1f)
        colors.first().luminance() > LUMINANCE_THRESHOLD -> Color.Black
        else -> Color.White
    }
    val borderModifier = if (date == today) {
        Modifier.border(width = 2.dp, color = MaterialTheme.colorScheme.primary, shape = shape)
    } else {
        Modifier.border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = shape)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(emptyBackground)
            .then(borderModifier)
            .clickable(onClick = onClick),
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
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
