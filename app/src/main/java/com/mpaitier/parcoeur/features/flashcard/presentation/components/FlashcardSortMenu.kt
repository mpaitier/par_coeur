package com.mpaitier.parcoeur.features.flashcard.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSort
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.shared.components.AppDropdownMenu
import com.mpaitier.parcoeur.shared.components.AppMenuItem

// Sort button of the flashcards tab. The order used shows its direction with an arrow
// (up when ascending); picking it again flips it and keeps the menu open to show the change.
@Composable
fun FlashcardSortMenu(sort: FlashcardSort, onSelect: (FlashcardSortOrder) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.flashcard_sort)
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            FlashcardSortOrder.entries.forEach { order ->
                val selected = order == sort.order
                AppMenuItem(
                    text = stringResource(sortLabel(order)),
                    selected = selected,
                    trailingIconRes = when {
                        !selected -> null
                        sort.ascending -> R.drawable.ic_arrow_upward
                        else -> R.drawable.ic_arrow_downward
                    },
                    trailingIconDescription = if (selected) stringResource(directionLabel(sort)) else null,
                    onClick = {
                        if (!selected) expanded = false
                        onSelect(order)
                    }
                )
            }
        }
    }
}

@StringRes
private fun sortLabel(order: FlashcardSortOrder): Int = when (order) {
    FlashcardSortOrder.QUESTION -> R.string.flashcard_sort_question
    FlashcardSortOrder.CREATION -> R.string.flashcard_sort_creation
    FlashcardSortOrder.LAST_RESULT -> R.string.flashcard_sort_last_result
}

@StringRes
private fun directionLabel(sort: FlashcardSort): Int {
    val (ascending, descending) = when (sort.order) {
        FlashcardSortOrder.QUESTION -> R.string.flashcard_sort_a_to_z to R.string.flashcard_sort_z_to_a
        FlashcardSortOrder.CREATION -> R.string.flashcard_sort_oldest to R.string.flashcard_sort_newest
        FlashcardSortOrder.LAST_RESULT -> R.string.flashcard_sort_wrong to R.string.flashcard_sort_right
    }
    return if (sort.ascending) ascending else descending
}
