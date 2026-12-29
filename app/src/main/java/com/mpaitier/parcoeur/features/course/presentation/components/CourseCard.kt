package com.mpaitier.parcoeur.features.course.presentation.components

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
import com.mpaitier.parcoeur.features.learning.presentation.components.LearnedLines
import com.mpaitier.parcoeur.features.learning.presentation.components.LearnedTitle
import com.mpaitier.parcoeur.features.learning.presentation.components.groupReviewLabel
import com.mpaitier.parcoeur.shared.components.IconLine
import com.mpaitier.parcoeur.shared.components.ItemAction
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.countdownLabel
import com.mpaitier.parcoeur.shared.components.visibilityAction
import java.time.LocalDate

// Width of the colored stripe of a course card
val CourseStripeWidth = 12.dp

// Colored stripe, name with a badge once everything is learned, learned definitions and flashcards (a line only when
// there are some), last review, visibility, then teachers and next deadline on
// one line, the countdown right after the name of the deadline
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
                LearnedTitle(title = course.name, isLearned = stats.mastery.isAllLearned)
                LearnedLines(progress = progress, stats = stats)
                Row(modifier = Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = groupReviewLabel(stats.lastReviewedAt),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VisibilityLabel(isShared = course.isPublic, isPublic = course.isPublic)
                }
                TeachersAndDeadline(
                    teacherNames = course.teachers.map { it.name },
                    deadline = nextDeadline,
                    today = today
                )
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

// Teachers on the left, next deadline against the right edge, under the
// visibility; either one alone takes the line, nothing at all leaves it out. Too long, the names end with "…" but the
// countdown always shows.
@Composable
private fun TeachersAndDeadline(teacherNames: List<String>, deadline: Deadline?, today: LocalDate) {
    if (teacherNames.isEmpty() && deadline == null) return
    Row(
        modifier = Modifier.padding(end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (teacherNames.isNotEmpty()) {
            IconLine(
                iconRes = R.drawable.ic_school,
                text = teacherNames.joinToString(),
                iconDescription = stringResource(R.string.chapter_teachers),
                modifier = Modifier.weight(1f)
            )
        }
        if (deadline != null) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = if (teacherNames.isEmpty()) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_event),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = deadline.title,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .weight(1f, fill = false),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = countdownLabel(deadline.date, today),
                    modifier = Modifier.padding(start = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }
    }
}
