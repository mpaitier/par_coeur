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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu

private val StripeWidth = 12.dp

// Colored stripe, level, split and number of courses of a year
@Composable
fun YearCard(
    year: StudyYear,
    courseCount: Int,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    YearCardLayout(
        title = yearLabel(year),
        subtitle = stringResource(
            R.string.year_summary,
            periodTypeLabel(year.periodType),
            pluralStringResource(R.plurals.year_course_count, courseCount, courseCount)
        ),
        color = Color(year.color),
        onClick = onClick,
        modifier = modifier
    ) {
        ItemActionsMenu(
            editLabel = stringResource(R.string.action_edit),
            onEdit = onEdit,
            onDelete = onDelete,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// The courses that belong to no year, listed after the years
@Composable
fun UnplacedCard(courseCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    YearCardLayout(
        title = stringResource(R.string.year_unplaced),
        subtitle = pluralStringResource(R.plurals.year_course_count, courseCount, courseCount),
        color = MaterialTheme.colorScheme.outlineVariant,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun YearCardLayout(
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {}
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            actions()
        }
    }
}
