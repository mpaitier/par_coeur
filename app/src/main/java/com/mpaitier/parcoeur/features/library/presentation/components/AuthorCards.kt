package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.annotation.PluralsRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.presentation.components.ImageGallery
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorProfile
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorSummary
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

// Username, school and promo of a user, how much they share, and the button to follow them
@Composable
fun AuthorHeader(
    profile: AuthorProfile,
    isFollowed: Boolean,
    onFollowChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(painter = painterResource(R.drawable.ic_person), contentDescription = null)
            Text(
                text = profile.username.ifBlank { stringResource(R.string.privacy_unknown_author) },
                style = MaterialTheme.typography.headlineSmall
            )
        }
        val studies = listOf(profile.school, profile.promo).filter { it.isNotBlank() }
        if (studies.isNotEmpty()) {
            Text(
                text = studies.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        val counts = LibraryItemType.entries
            .filter { profile.count(it) > 0 }
            .map { type -> pluralStringResource(countLabel(type), profile.count(type), profile.count(type)) }
        if (counts.isNotEmpty()) {
            Text(text = counts.joinToString(" · "), style = MaterialTheme.typography.bodyMedium)
        }
        if (isFollowed) {
            FilledTonalButton(onClick = onFollowChange, modifier = Modifier.padding(top = 4.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text(text = stringResource(R.string.author_following), modifier = Modifier.padding(start = 8.dp))
            }
        } else {
            Button(onClick = onFollowChange, modifier = Modifier.padding(top = 4.dp)) {
                Text(text = stringResource(R.string.author_follow))
            }
        }
    }
}

// A user found in the library search: opens their page
@Composable
fun AuthorResultCard(author: AuthorSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(painter = painterResource(R.drawable.ic_person), contentDescription = null)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = author.username, style = MaterialTheme.typography.titleMedium)
                val studies = listOf(author.school, author.promo).filter { it.isNotBlank() }
                if (studies.isNotEmpty()) {
                    Text(
                        text = studies.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// A shared course on the page of its author: opens its chapters
@Composable
fun AuthorCourseCard(
    entry: LibraryEntry,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            entryPlaceLabel(entry)?.let { place ->
                Text(
                    text = place,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(text = entry.title, style = MaterialTheme.typography.titleMedium)
            if (entry.teachers.isNotEmpty()) TeachersRow(teachers = entry.teachers)
            LibraryAddButton(
                type = LibraryItemType.COURSE,
                alreadyAdded = alreadyAdded,
                enabled = enabled,
                onClick = onAdd,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

// The course read on the page, above its chapters
@Composable
fun SharedCourseHeader(
    entry: LibraryEntry,
    chapterCount: Int,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        entryPlaceLabel(entry)?.let { place ->
            Text(text = place, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (entry.teachers.isNotEmpty()) TeachersRow(teachers = entry.teachers)
        Text(
            text = pluralStringResource(R.plurals.author_count_chapter, chapterCount, chapterCount),
            style = MaterialTheme.typography.bodyMedium
        )
        LibraryAddButton(
            type = LibraryItemType.COURSE,
            alreadyAdded = alreadyAdded,
            enabled = enabled,
            onClick = onAdd,
            modifier = Modifier.align(Alignment.End)
        )
    }
}

// A chapter of the course read on the page: opens its definitions and flashcards
@Composable
fun SharedChapterCard(
    chapter: PublicChapter,
    number: Int?,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (number == null) {
                    chapter.title
                } else {
                    stringResource(R.string.chapter_numbered_title, number, chapter.title)
                },
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = chapterContentLabel(chapter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LibraryAddButton(
                type = LibraryItemType.CHAPTER,
                alreadyAdded = alreadyAdded,
                enabled = enabled,
                onClick = onAdd,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

// A shared definition, read in full
@Composable
fun SharedDefinitionCard(
    definition: PublicDefinition,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = definition.term, style = MaterialTheme.typography.titleMedium)
            MarkdownText(markdown = definition.content, modifier = Modifier.padding(end = 8.dp))
            ImageGallery(images = definition.images)
            LibraryAddButton(
                type = LibraryItemType.DEFINITION,
                alreadyAdded = alreadyAdded,
                enabled = enabled,
                onClick = onAdd,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

// A shared flashcard, question and answer shown together
@Composable
fun SharedFlashcardCard(
    flashcard: PublicFlashcard,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SideLabel(text = stringResource(R.string.author_flashcard_question))
            MarkdownText(markdown = flashcard.question, style = MaterialTheme.typography.titleMedium)
            ImageGallery(images = flashcard.images)
            HorizontalDivider(modifier = Modifier.padding(end = 8.dp))
            SideLabel(text = stringResource(R.string.author_flashcard_answer))
            MarkdownText(markdown = flashcard.answer, modifier = Modifier.padding(end = 8.dp))
            LibraryAddButton(
                type = LibraryItemType.FLASHCARD,
                alreadyAdded = alreadyAdded,
                enabled = enabled,
                onClick = onAdd,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
private fun SideLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun TeachersRow(teachers: List<String>) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_school),
            contentDescription = stringResource(R.string.library_teachers),
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = teachers.joinToString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// "12 définitions · 4 flashcards", or "Vide" for a chapter with nothing shared
@Composable
private fun chapterContentLabel(chapter: PublicChapter): String {
    val parts = buildList {
        val definitions = chapter.definitions.size
        val flashcards = chapter.flashcards.size
        if (definitions > 0) add(pluralStringResource(R.plurals.author_count_definition, definitions, definitions))
        if (flashcards > 0) add(pluralStringResource(R.plurals.author_count_flashcard, flashcards, flashcards))
    }
    return if (parts.isEmpty()) stringResource(R.string.author_chapter_empty) else parts.joinToString(" · ")
}

@PluralsRes
private fun countLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.plurals.author_count_course
    LibraryItemType.CHAPTER -> R.plurals.author_count_chapter
    LibraryItemType.DEFINITION -> R.plurals.author_count_definition
    LibraryItemType.FLASHCARD -> R.plurals.author_count_flashcard
}
