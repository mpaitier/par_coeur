package com.mpaitier.parcoeur.features.transfer.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ExportError
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ExportTarget
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.SharedExport
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.TermExportViewModel

// Export of the definitions or the flashcards of a chapter or a course, sent
// to another app through the share sheet. A chapter can also be sent as text,
// which the sheet offers to copy, to paste it in Quizlet for example.
@Composable
fun TermExportDialog(target: ExportTarget, initialKind: TransferKind, onDismiss: () -> Unit) {
    val viewModel: TermExportViewModel = viewModel(key = target.key, factory = TermExportViewModel.factory(target))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    var kind by rememberSaveable { mutableStateOf(initialKind) }
    var format by rememberSaveable { mutableStateOf(ExportFormat.CSV) }
    val shareTitle = stringResource(R.string.export_share_title)
    val isChapter = target is ExportTarget.Chapter

    // The view model outlives the dialog: an error of a previous opening is forgotten
    LaunchedEffect(viewModel) { viewModel.clearError() }

    LaunchedEffect(state.shared) {
        val shared = state.shared ?: return@LaunchedEffect
        share(context, shared, shareTitle)
        viewModel.onShared()
        currentOnDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(if (isChapter) R.string.export_chapter_title else R.string.export_course_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TransferKind.entries.forEach { option ->
                        FilterChip(
                            selected = kind == option,
                            onClick = {
                                kind = option
                                viewModel.clearError()
                            },
                            label = { Text(text = kindChipLabel(option)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportFormat.entries.forEach { option ->
                        FilterChip(
                            selected = format == option,
                            onClick = { format = option },
                            label = { Text(text = formatLabel(option)) }
                        )
                    }
                }
                Text(
                    text = stringResource(
                        when (format) {
                            ExportFormat.CSV -> R.string.export_format_csv_info
                            ExportFormat.TEXT -> R.string.export_format_text_info
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(if (isChapter) R.string.export_chapter_info else R.string.export_course_info),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.isWorking) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                state.error?.let { error ->
                    Text(
                        text = stringResource(
                            when (error) {
                                ExportError.EMPTY -> when (kind) {
                                    TransferKind.DEFINITIONS -> R.string.export_error_no_definitions
                                    TransferKind.FLASHCARDS -> R.string.export_error_no_flashcards
                                }

                                ExportError.FILE -> R.string.export_error_file
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Row {
                if (isChapter) {
                    TextButton(
                        onClick = { viewModel.export(kind, format, asText = true) },
                        enabled = !state.isWorking
                    ) {
                        Text(text = stringResource(R.string.export_as_text))
                    }
                }
                TextButton(onClick = { viewModel.export(kind, format) }, enabled = !state.isWorking) {
                    Text(text = stringResource(R.string.export_as_file))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun formatLabel(format: ExportFormat): String = stringResource(
    when (format) {
        ExportFormat.CSV -> R.string.export_format_csv
        ExportFormat.TEXT -> R.string.export_format_text
    }
)

// Opens the share sheet of Android: mail, Drive, Fichiers, or copy for a text
private fun share(context: Context, shared: SharedExport, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        when (shared) {
            is SharedExport.File -> {
                type = shared.file.mimeType
                putExtra(Intent.EXTRA_STREAM, shared.file.uri.toUri())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            is SharedExport.Text -> {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shared.text)
            }
        }
    }
    try {
        context.startActivity(Intent.createChooser(send, title))
    } catch (_: ActivityNotFoundException) {
        // No app can receive it: nothing to do, the export stays in the cache
    }
}
