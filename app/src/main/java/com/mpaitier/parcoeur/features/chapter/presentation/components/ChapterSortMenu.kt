package com.mpaitier.parcoeur.features.chapter.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder

// Sort button of the course screen. "By number" is only offered when chapters are numbered.
@Composable
fun ChapterSortMenu(
    selected: ChapterSortOrder,
    numberedChapters: Boolean,
    onSelect: (ChapterSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val options = ChapterSortOrder.entries.filter { it != ChapterSortOrder.NUMBER || numberedChapters }

    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_sort),
                contentDescription = stringResource(R.string.chapter_sort)
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = sortLabel(option)) },
                    leadingIcon = { RadioButton(selected = option == selected, onClick = null) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun sortLabel(sortOrder: ChapterSortOrder): String = stringResource(
    when (sortOrder) {
        ChapterSortOrder.CREATION -> R.string.chapter_sort_creation
        ChapterSortOrder.ALPHABETICAL -> R.string.chapter_sort_alphabetical
        ChapterSortOrder.NUMBER -> R.string.chapter_sort_number
    }
)
