package com.mpaitier.parcoeur.features.course.presentation.components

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
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu
import com.mpaitier.parcoeur.shared.components.countdownLabel
import java.time.LocalDate

// Name of a course and, if there is one, its next deadline
@Composable
fun CourseCard(
    course: Course,
    nextDeadline: Deadline?,
    today: LocalDate,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = course.name, style = MaterialTheme.typography.titleMedium)
                if (nextDeadline != null) {
                    Text(
                        text = stringResource(
                            R.string.course_next_deadline,
                            nextDeadline.title,
                            countdownLabel(nextDeadline.date, today)
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            ItemActionsMenu(
                editLabel = stringResource(R.string.action_rename),
                onEdit = onRename,
                onDelete = onDelete
            )
        }
    }
}
