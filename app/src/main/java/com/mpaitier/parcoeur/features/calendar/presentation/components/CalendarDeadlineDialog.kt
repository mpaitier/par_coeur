package com.mpaitier.parcoeur.features.calendar.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.presentation.components.DeadlineDialog
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineForm
import com.mpaitier.parcoeur.shared.components.ColorSwatch
import java.time.LocalDate

// New deadline from the calendar: the course is chosen first, its chapters are then
// offered, followed by the usual fields of a deadline
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarDeadlineDialog(
    courses: List<Course>,
    chaptersByCourse: Map<String, List<Chapter>>,
    initialDate: LocalDate,
    onConfirm: (courseId: String, form: DeadlineForm) -> Unit,
    onDismiss: () -> Unit
) {
    // Already chosen when there is a single course
    var courseId by rememberSaveable { mutableStateOf(courses.singleOrNull()?.id) }
    val selectedCourseId = courseId

    DeadlineDialog(
        title = stringResource(R.string.deadline_add),
        confirmLabel = stringResource(R.string.action_create),
        chapters = selectedCourseId?.let { chaptersByCourse[it] }.orEmpty(),
        initialDate = initialDate,
        onConfirm = { form -> selectedCourseId?.let { onConfirm(it, form) } },
        onDismiss = onDismiss,
        canConfirm = selectedCourseId != null,
        header = {
            Text(text = stringResource(R.string.calendar_course_label), style = MaterialTheme.typography.titleSmall)
            if (courses.isEmpty()) {
                Text(
                    text = stringResource(R.string.calendar_no_course),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                courses.forEach { course ->
                    FilterChip(
                        selected = course.id == selectedCourseId,
                        onClick = { courseId = course.id },
                        label = { Text(text = course.name) },
                        leadingIcon = { ColorSwatch(color = course.color, size = 12.dp) }
                    )
                }
            }
        }
    )
}
