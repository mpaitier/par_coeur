package com.mpaitier.parcoeur.features.transfer.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind

// Name of the two tabs of a chapter, used by the import and the export
@Composable
fun kindChipLabel(kind: TransferKind): String = stringResource(
    when (kind) {
        TransferKind.DEFINITIONS -> R.string.chapter_tab_definitions
        TransferKind.FLASHCARDS -> R.string.chapter_tab_flashcards
    }
)
