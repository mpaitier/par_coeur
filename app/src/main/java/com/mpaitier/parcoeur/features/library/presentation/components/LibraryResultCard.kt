package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType

@Composable
fun LibraryResultCard(entry: LibraryEntry, enabled: Boolean, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(typeLabel(entry.type)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = entry.title, style = MaterialTheme.typography.titleMedium)
            placeLabel(entry)?.let { SecondaryText(text = it) }
            if (entry.detail.isNotEmpty()) {
                Text(
                    text = entry.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (entry.teachers.isNotEmpty()) {
                SecondaryText(text = stringResource(R.string.teachers_list, entry.teachers.joinToString()))
            }
            val studies = listOf(entry.school, entry.promo).filter { it.isNotBlank() }
            if (studies.isNotEmpty()) SecondaryText(text = studies.joinToString(" · "))
            TextButton(onClick = onAdd, enabled = enabled, modifier = Modifier.align(Alignment.End)) {
                Text(text = stringResource(addLabel(entry.type)))
            }
        }
    }
}

@Composable
private fun SecondaryText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// Where the item comes from: the course of a chapter, the course and chapter of a definition
@Composable
private fun placeLabel(entry: LibraryEntry): String? = when (entry.type) {
    LibraryItemType.COURSE -> null
    LibraryItemType.CHAPTER -> entry.courseName
    LibraryItemType.DEFINITION -> stringResource(R.string.library_place, entry.courseName, entry.chapterTitle)
}

@StringRes
fun typeLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_type_course
    LibraryItemType.CHAPTER -> R.string.library_type_chapter
    LibraryItemType.DEFINITION -> R.string.library_type_definition
}

@StringRes
private fun addLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_add_course
    LibraryItemType.CHAPTER -> R.string.library_add_chapter
    LibraryItemType.DEFINITION -> R.string.library_add_definition
}
