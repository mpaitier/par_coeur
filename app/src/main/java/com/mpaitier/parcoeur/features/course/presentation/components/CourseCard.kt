package com.mpaitier.parcoeur.features.course.presentation.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.learning.presentation.components.groupReviewLabel
import com.mpaitier.parcoeur.shared.components.ItemAction
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.countdownLabel
import com.mpaitier.parcoeur.shared.components.visibilityAction
import java.time.LocalDate

// Width of the colored stripe of a course card
val CourseStripeWidth = 12.dp

// Colored stripe, name, learned definitions and flashcards, last review,
// visibility and next deadline of a course
@Composable
fun CourseCard(
    course: Course,
    progress: LearningProgress,
    stats: ReviewStats,
    nextDeadline: Deadline?,
    today: LocalDate,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleVisibility: () -> Unit,
    onMove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(CourseStripeWidth)
                    .fillMaxHeight()
                    .background(Color(course.color))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = course.name, style = MaterialTheme.typography.titleMedium)
                IconLine(
                    iconRes = R.drawable.ic_description,
                    text = stringResource(R.string.definitions_learned, progress.learned, progress.total)
                )
                if (stats.flashcards.total > 0) {
                    IconLine(
                        iconRes = R.drawable.ic_flip,
                        text = stringResource(
                            R.string.flashcards_learned,
                            stats.flashcards.learned,
                            stats.flashcards.total
                        )
                    )
                }
                Row(modifier = Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = groupReviewLabel(stats.lastReviewedAt),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VisibilityLabel(isShared = course.isPublic, isPublic = course.isPublic)
                }
                if (nextDeadline != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconLine(
                            iconRes = R.drawable.ic_event,
                            text = nextDeadline.title,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = countdownLabel(nextDeadline.date, today),
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            ItemActionsMenu(
                editLabel = stringResource(R.string.action_edit),
                onEdit = onEdit,
                onDelete = onDelete,
                modifier = Modifier.padding(top = 4.dp),
                extraActions = listOf(
                    ItemAction(
                        text = stringResource(R.string.course_move),
                        iconRes = R.drawable.ic_move,
                        onClick = onMove
                    ),
                    visibilityAction(isPublic = course.isPublic, onToggle = onToggleVisibility)
                )
            )
        }
    }
}

@Composable
private fun IconLine(@DrawableRes iconRes: Int, text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            modifier = Modifier.padding(start = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
