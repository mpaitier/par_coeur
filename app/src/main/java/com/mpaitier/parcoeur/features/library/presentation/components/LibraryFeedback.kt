package com.mpaitier.parcoeur.features.library.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryMessage

// Result of the last copy, report or block, in the library and on the author pages
@Composable
fun LibraryFeedback(message: LibraryMessage?, modifier: Modifier = Modifier) {
    val (text, isError) = when (message) {
        null -> return

        is LibraryMessage.Copied -> if (message.targetName.isEmpty()) {
            stringResource(R.string.library_copied_course) to false
        } else {
            stringResource(R.string.library_copied_into, message.targetName) to false
        }

        LibraryMessage.CopyFailed -> stringResource(R.string.library_copy_failed) to true

        LibraryMessage.Reported -> stringResource(R.string.report_sent) to false

        LibraryMessage.ReportFailed -> stringResource(R.string.report_failed) to true

        is LibraryMessage.Blocked -> stringResource(R.string.library_author_blocked, message.username) to false
    }
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    )
}
