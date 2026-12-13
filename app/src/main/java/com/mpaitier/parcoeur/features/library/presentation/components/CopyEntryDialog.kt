package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.CopyDestination
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryCopier
import com.mpaitier.parcoeur.features.year.domain.entities.PeriodType
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import com.mpaitier.parcoeur.features.year.presentation.components.YearPlaceDialog

// Asks where a shared item goes, and under which name: a year and a period
// for a course, a course for a chapter, a chapter for a definition or a
// flashcard. The name starts as the original one.
@Composable
fun CopyEntryDialog(
    entry: LibraryEntry,
    copier: LibraryCopier,
    onConfirm: (destination: CopyDestination, name: String) -> Unit,
    onDismiss: () -> Unit
) {
    val copyTargets by copier.copyTargets.collectAsStateWithLifecycle()
    val years by copier.years.collectAsStateWithLifecycle()
    val recentColors by copier.recentColors.collectAsStateWithLifecycle()
    var name by rememberSaveable(entry.id) { mutableStateOf(entry.title) }
    val nameField = CopyNameField(
        label = stringResource(nameLabel(entry.type)),
        value = name,
        onValueChange = { name = it }
    )

    when (entry.type) {
        LibraryItemType.COURSE -> YearPlaceDialog(
            title = stringResource(R.string.library_add_course),
            confirmLabel = stringResource(R.string.library_add_confirm),
            years = years,
            initialPlace = remember(entry.id) { copier.suggestedPlace(entry) },
            recentColors = recentColors,
            onCreateYear = copier::addYear,
            onConfirm = { place -> onConfirm(CopyDestination.Place(place), name) },
            onDismiss = onDismiss,
            suggestion = YearDraft(
                level = entry.level ?: StudyLevel.FIRST,
                naming = entry.naming,
                periodType = entry.periodType ?: PeriodType.SEMESTER
            ),
            message = authorPlaceMessage(entry),
            nameLabel = nameField.label,
            name = name,
            onNameChange = { name = it }
        )

        LibraryItemType.CHAPTER -> CourseTargetDialog(
            targets = copyTargets,
            nameField = nameField,
            onPick = { course -> onConfirm(CopyDestination.IntoCourse(course), name) },
            onDismiss = onDismiss
        )

        LibraryItemType.DEFINITION, LibraryItemType.FLASHCARD -> ChapterTargetDialog(
            targets = copyTargets,
            nameField = nameField,
            onPick = { chapter -> onConfirm(CopyDestination.IntoChapter(chapter), name) },
            onDismiss = onDismiss
        )
    }
}

@StringRes
private fun nameLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE -> R.string.library_copy_name_course
    LibraryItemType.CHAPTER -> R.string.library_copy_name_chapter
    LibraryItemType.DEFINITION -> R.string.library_copy_name_definition
    LibraryItemType.FLASHCARD -> R.string.library_copy_name_flashcard
}

// "Rangé en L1 · S1 par son auteur", or just the title when the author gave it no year
@Composable
private fun authorPlaceMessage(entry: LibraryEntry): String? {
    val place = entryPlaceLabel(entry) ?: return null
    return stringResource(R.string.library_author_place, entry.title, place)
}
