package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType

// "Add to my courses", or a disabled "already added" once the user has a copy
@Composable
fun LibraryAddButton(
    type: LibraryItemType,
    alreadyAdded: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TextButton(onClick = onClick, enabled = enabled && !alreadyAdded, modifier = modifier) {
        Text(text = stringResource(if (alreadyAdded) addedLabel(type) else addLabel(type)))
    }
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
