package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu

private val StripeWidth = 12.dp

// Colored stripe, level and number of courses of a year, then one button per
// period in the color of its season, its number of courses below. A tap on a
// period opens its courses.
@Composable
fun YearCard(
    year: StudyYear,
    courseCounts: Map<Int, Int>,
    onOpenPeriod: (period: Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val courseCount = courseCounts.values.sum()
    YearCardLayout(
        title = stringResource(
            R.string.year_summary,
            yearLabel(year),
            pluralStringResource(R.plurals.year_course_count, courseCount, courseCount)
        ),
        color = Color(year.color),
        onClick = null,
        modifier = modifier,
        actions = {
            ItemActionsMenu(
                editLabel = stringResource(R.string.action_edit),
                onEdit = onEdit,
                onDelete = onDelete,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            year.periodType.periods.forEach { period ->
                PeriodButton(
                    label = periodLabel(year.periodType, period),
                    courseCount = courseCounts[period] ?: 0,
                    color = seasonColor(year.periodType.season(period)),
                    onClick = { onOpenPeriod(period) }
                )
            }
        }
    }
}

@Composable
private fun PeriodButton(label: String, courseCount: Int, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = color,
            contentColor = SeasonContentColor
        ) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                style = MaterialTheme.typography.titleSmall
            )
        }
        Text(
            text = pluralStringResource(R.plurals.year_course_count, courseCount, courseCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The courses that belong to no year, listed after the years
@Composable
fun UnplacedCard(courseCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    YearCardLayout(
        title = stringResource(R.string.year_unplaced),
        color = MaterialTheme.colorScheme.outlineVariant,
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = pluralStringResource(R.plurals.year_course_count, courseCount, courseCount),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// onClick is null when the card itself does nothing, its content reacting instead
@Composable
private fun YearCardLayout(
    title: String,
    color: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    val body: @Composable () -> Unit = {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(StripeWidth)
                    .fillMaxHeight()
                    .background(color)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                content()
            }
            actions()
        }
    }
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth()) { body() }
    } else {
        Card(modifier = modifier.fillMaxWidth()) { body() }
    }
}
