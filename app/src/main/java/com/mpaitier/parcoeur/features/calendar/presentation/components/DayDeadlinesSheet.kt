package com.mpaitier.parcoeur.features.calendar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.shared.components.countdownLabel
import com.mpaitier.parcoeur.shared.components.rememberFullDateFormatter
import java.time.LocalDate

// Sheet stuck to the bottom of the screen with the deadlines of one day
// and, for each of them, the chapters to revise. A tap on a deadline opens its edition.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDeadlinesSheet(
    date: LocalDate,
    today: LocalDate,
    deadlines: List<DeadlineDetails>,
    onAddDeadline: () -> Unit,
    onEditDeadline: (DeadlineDetails) -> Unit,
    onDismiss: () -> Unit
) {
    val formatter = rememberFullDateFormatter()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = formatter.format(date).replaceFirstChar { it.titlecase() },
                style = MaterialTheme.typography.titleMedium
            )
            deadlines.forEach { details ->
                DeadlineBlock(details = details, today = today, onClick = { onEditDeadline(details) })
            }
            if (!date.isBefore(today)) {
                TextButton(onClick = onAddDeadline) {
                    Text(text = stringResource(R.string.calendar_add_on_day))
                }
            }
        }
    }
}

@Composable
private fun DeadlineBlock(details: DeadlineDetails, today: LocalDate, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color = Color(details.course.color), shape = CircleShape)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(text = details.deadline.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = details.course.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = countdownLabel(details.deadline.date, today),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                painter = painterResource(R.drawable.ic_edit),
                contentDescription = stringResource(R.string.deadline_edit),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (details.chapters.isEmpty()) {
            Text(
                text = stringResource(R.string.calendar_no_chapter),
                modifier = Modifier.padding(start = 24.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        details.chapters.forEach { chapter ->
            Text(
                text = stringResource(R.string.calendar_chapter_item, chapter.title),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
