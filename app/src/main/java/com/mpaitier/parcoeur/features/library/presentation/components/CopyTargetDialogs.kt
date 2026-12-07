package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.CopyTarget

// Chooses the course where a chapter is copied
@Composable
fun CourseTargetDialog(targets: List<CopyTarget>, onPick: (Course) -> Unit, onDismiss: () -> Unit) {
    TargetDialog(
        title = stringResource(R.string.library_pick_course),
        emptyMessage = stringResource(R.string.library_no_course).takeIf { targets.isEmpty() },
        onDismiss = onDismiss
    ) {
        targets.forEach { target -> TargetRow(text = target.course.name, onClick = { onPick(target.course) }) }
    }
}

// Chooses the chapter where a definition is copied, grouped by course
@Composable
fun ChapterTargetDialog(targets: List<CopyTarget>, onPick: (Chapter) -> Unit, onDismiss: () -> Unit) {
    val withChapters = targets.filter { it.chapters.isNotEmpty() }
    TargetDialog(
        title = stringResource(R.string.library_pick_chapter),
        emptyMessage = stringResource(R.string.library_no_chapter).takeIf { withChapters.isEmpty() },
        onDismiss = onDismiss
    ) {
        withChapters.forEachIndexed { index, target ->
            if (index > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = target.course.name,
                modifier = Modifier.padding(vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            target.chapters.forEach { chapter -> TargetRow(text = chapter.title, onClick = { onPick(chapter) }) }
        }
    }
}

// emptyMessage replaces the list when there is nothing to choose
@Composable
private fun TargetDialog(title: String, emptyMessage: String?, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (emptyMessage != null) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    content()
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun TargetRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge
    )
}
