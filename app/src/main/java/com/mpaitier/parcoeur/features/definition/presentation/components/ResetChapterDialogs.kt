package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.ConfirmResetDialog
import com.mpaitier.parcoeur.shared.components.FinalResetDialog

// The two confirmations asked before resetting every definition of a chapter
@Composable
fun ResetChapterDialogs(chapterTitle: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    var firstConfirmed by rememberSaveable { mutableStateOf(false) }

    if (firstConfirmed) {
        FinalResetDialog(
            title = stringResource(R.string.chapter_reset_final_title),
            message = stringResource(R.string.chapter_reset_final_message),
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
    } else {
        ConfirmResetDialog(
            title = stringResource(R.string.chapter_reset_title),
            message = stringResource(R.string.chapter_reset_message, chapterTitle),
            onConfirm = { firstConfirmed = true },
            onDismiss = onDismiss
        )
    }
}
