package com.mpaitier.parcoeur.features.deadline.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu
import com.mpaitier.parcoeur.shared.components.countdownLabel
import com.mpaitier.parcoeur.shared.components.rememberFullDateFormatter
import java.time.LocalDate

@Composable
fun DeadlineCard(
    deadline: Deadline,
    chapterTitles: List<String>,
    today: LocalDate,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = rememberFullDateFormatter()
    val isPast = deadline.date.isBefore(today)

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = deadline.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatter.format(deadline.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (chapterTitles.isNotEmpty()) {
                    Text(
                        text = chapterTitles.joinToString(separator = ", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = countdownLabel(deadline.date, today),
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = if (isPast) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            ItemActionsMenu(
                editLabel = stringResource(R.string.action_edit),
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}
