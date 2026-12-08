package com.mpaitier.parcoeur.features.deadline.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.shared.components.countdownLabel
import java.time.LocalDate

// Strip showing an upcoming deadline of a course. A tap opens the deadlines.
// index and count place it among several deadlines: "2 / 3" on the left,
// and only the first one is called the next.
@Composable
fun NextDeadlineBanner(
    deadline: Deadline,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0,
    count: Int = 1
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (count > 1) {
                Text(
                    text = stringResource(R.string.deadline_banner_position, index + 1, count),
                    modifier = Modifier.padding(end = 12.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Icon(painter = painterResource(R.drawable.ic_event), contentDescription = null)
            Text(
                text = stringResource(
                    if (index == 0) R.string.next_deadline_banner else R.string.deadline_banner,
                    deadline.title
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = countdownLabel(deadline.date, today),
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
