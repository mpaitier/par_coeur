package com.mpaitier.parcoeur.features.chapter.presentation.components

import androidx.compose.foundation.BorderStroke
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
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.learning.presentation.components.LearnedLines
import com.mpaitier.parcoeur.features.learning.presentation.components.LearnedTitle
import com.mpaitier.parcoeur.features.learning.presentation.components.groupReviewLabel
import com.mpaitier.parcoeur.shared.components.IconLine
import com.mpaitier.parcoeur.shared.components.ItemAction
import com.mpaitier.parcoeur.shared.components.ItemActionsMenu
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.visibilityAction

private val HIGHLIGHT_BORDER_WIDTH = 2.dp

// number is shown before the title when the course numbers its chapters.
// highlighted draws a thick border: the chapter is to revise for the deadline shown.
// A badge follows the title once everything is learned. The learned definitions
// and flashcards have the icons of the course card, a
// line only when there are some. The teachers show only when there are
// several: the list is already grouped by teacher, one name alone would only
// repeat its group.
@Composable
fun ChapterCard(
    chapter: Chapter,
    number: Int?,
    progress: LearningProgress,
    stats: ReviewStats,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onEditTeachers: () -> Unit,
    onToggleVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    teacherNames: List<String> = emptyList(),
    highlighted: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        border = if (highlighted) BorderStroke(HIGHLIGHT_BORDER_WIDTH, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                LearnedTitle(title = chapterTitle(chapter, number), isLearned = stats.mastery.isAllLearned)
                LearnedLines(progress = progress, stats = stats)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = groupReviewLabel(stats.lastReviewedAt),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VisibilityLabel(isShared = chapter.isShared, isPublic = chapter.isPublic)
                }
                if (teacherNames.size > 1) {
                    IconLine(
                        iconRes = R.drawable.ic_school,
                        text = teacherNames.joinToString(),
                        iconDescription = stringResource(R.string.chapter_teachers)
                    )
                }
            }
            ItemActionsMenu(
                editLabel = stringResource(R.string.action_rename),
                onEdit = onRename,
                onDelete = onDelete,
                extraActions = listOf(
                    ItemAction(
                        text = stringResource(R.string.chapter_teachers),
                        iconRes = R.drawable.ic_school,
                        onClick = onEditTeachers
                    ),
                    visibilityAction(isPublic = chapter.isPublic, onToggle = onToggleVisibility)
                )
            )
        }
    }
}

// "3. Title" when the chapter has a number, "Title" otherwise
@Composable
fun chapterTitle(chapter: Chapter, number: Int?): String =
    if (number == null) chapter.title else stringResource(R.string.chapter_numbered_title, number, chapter.title)
