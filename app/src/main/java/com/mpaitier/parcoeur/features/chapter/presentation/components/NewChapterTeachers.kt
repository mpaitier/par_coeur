package com.mpaitier.parcoeur.features.chapter.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher

// The teachers of the course under the title of a chapter being created, to
// tick those of the chapter. None is chosen at first.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewChapterTeachers(
    teachers: List<Teacher>,
    selectedIds: Set<String>,
    onToggle: (teacherId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.chapter_new_teachers),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            teachers.forEach { teacher ->
                val selected = teacher.id in selectedIds
                FilterChip(
                    selected = selected,
                    onClick = { onToggle(teacher.id) },
                    label = { Text(text = teacher.name) },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        null
                    }
                )
            }
        }
    }
}
