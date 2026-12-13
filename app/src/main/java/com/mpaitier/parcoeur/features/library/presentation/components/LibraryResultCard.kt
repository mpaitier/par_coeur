package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.year.presentation.components.levelLabel
import com.mpaitier.parcoeur.features.year.presentation.components.periodLabel

// alreadyAdded replaces the add button by a disabled "already added" one.
// The menu at the top right reports the item or its author, or blocks the author.
@Composable
fun LibraryResultCard(
    entry: LibraryEntry,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    onReport: (ReportTarget) -> Unit,
    onBlockAuthor: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        // fillMaxWidth puts the button at the right edge of every card, whatever the length of the texts
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val type = stringResource(typeLabel(entry.type))
            val place = entryPlaceLabel(entry)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (place == null) type else stringResource(R.string.library_type_place, type, place),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                LibraryEntryMenu(entry = entry, onReport = onReport, onBlockAuthor = onBlockAuthor)
            }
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
            if (entry.author.isNotBlank()) {
                IconText(
                    iconRes = R.drawable.ic_person,
                    iconDescription = stringResource(R.string.library_author),
                    text = entry.author
                )
            }
            if (entry.teachers.isNotEmpty()) {
                IconText(
                    iconRes = R.drawable.ic_school,
                    iconDescription = stringResource(R.string.library_teachers),
                    text = entry.teachers.joinToString()
                )
            }
            val studies = listOf(entry.school, entry.promo).filter { it.isNotBlank() }
            if (studies.isNotEmpty()) SecondaryText(text = studies.joinToString(" · "))
            TextButton(
                onClick = onAdd,
                enabled = enabled && !alreadyAdded,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(text = stringResource(if (alreadyAdded) addedLabel(entry.type) else addLabel(entry.type)))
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

// Author and teachers: an icon instead of a label, the same as on the course screens
@Composable
private fun IconText(@DrawableRes iconRes: Int, iconDescription: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = iconDescription,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SecondaryText(text = text)
    }
}

// "L1 · S1": the year and period where the author keeps the item, null without a year
@Composable
fun entryPlaceLabel(entry: LibraryEntry): String? {
    val level = entry.level ?: return null
    val levelText = levelLabel(level, entry.naming)
    val periodType = entry.periodType
    if (periodType == null || entry.period !in periodType.periods) return levelText
    return stringResource(R.string.year_place, levelText, periodLabel(periodType, entry.period))
}

// Where the item comes from: the course of a chapter, the course and chapter of a definition or a flashcard
@Composable
private fun placeLabel(entry: LibraryEntry): String? = when (entry.type) {
    LibraryItemType.COURSE -> null

    LibraryItemType.CHAPTER -> entry.courseName

    LibraryItemType.DEFINITION, LibraryItemType.FLASHCARD ->
        stringResource(R.string.library_place, entry.courseName, entry.chapterTitle)
}

@StringRes
fun typeLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_type_course
    LibraryItemType.CHAPTER -> R.string.library_type_chapter
    LibraryItemType.DEFINITION -> R.string.library_type_definition
    LibraryItemType.FLASHCARD -> R.string.library_type_flashcard
}

@StringRes
private fun addLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_add_course
    LibraryItemType.CHAPTER -> R.string.library_add_chapter
    LibraryItemType.DEFINITION, LibraryItemType.FLASHCARD -> R.string.library_add_definition
}

@StringRes
private fun addedLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_added_course
    LibraryItemType.CHAPTER -> R.string.library_added_chapter
    LibraryItemType.DEFINITION -> R.string.library_added_definition
    LibraryItemType.FLASHCARD -> R.string.library_added_flashcard
}
