package com.mpaitier.parcoeur.features.backup.presentation.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupError
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFolderNames
import com.mpaitier.parcoeur.features.backup.domain.entities.BackupFormat
import com.mpaitier.parcoeur.features.backup.domain.entities.ImportSummary
import com.mpaitier.parcoeur.features.backup.presentation.viewmodels.BackupViewModel
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsInfo
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsSection
import com.mpaitier.parcoeur.features.settings.presentation.components.SettingsTabContent
import com.mpaitier.parcoeur.features.year.presentation.components.yearPlaceLabel

// Files the picker offers: some file managers give a JSON as plain text or as bytes
private val PICKABLE_TYPES = arrayOf("application/json", "application/zip", "application/octet-stream", "text/plain")

// Export of everything the user wrote, as a JSON or a ZIP shared with
// another app, and import of such a file next to the existing data
@Composable
fun BackupSection(
    modifier: Modifier = Modifier,
    viewModel: BackupViewModel = viewModel(factory = BackupViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val places by viewModel.places.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Folders of the ZIP, named like in the app ("L1 · S1")
    val folders = BackupFolderNames(
        places = places.associate { (it.year.id to it.period) to yearPlaceLabel(it.year, it.period) },
        unplaced = stringResource(R.string.backup_unplaced_folder)
    )
    val shareTitle = stringResource(R.string.backup_share_title)

    LaunchedEffect(state.exportedUri) {
        val uri = state.exportedUri ?: return@LaunchedEffect
        share(context, uri, state.exportedFormat ?: BackupFormat.JSON, shareTitle)
        viewModel.onShared()
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onFilePicked(it.toString()) }
    }

    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.backup_export_title)) {
            SettingsInfo(text = stringResource(R.string.backup_export_info))
            ExportButton(
                label = stringResource(R.string.backup_export_zip),
                info = stringResource(R.string.backup_export_zip_info),
                enabled = !state.isWorking,
                onClick = { viewModel.export(BackupFormat.ZIP, folders) }
            )
            ExportButton(
                label = stringResource(R.string.backup_export_json),
                info = stringResource(R.string.backup_export_json_info),
                enabled = !state.isWorking,
                onClick = { viewModel.export(BackupFormat.JSON, folders) }
            )
            if (state.exporting != null) Working(text = stringResource(R.string.backup_exporting))
            if (state.exportedFormat != null) SettingsInfo(text = stringResource(R.string.backup_exported))
        }

        SettingsSection(title = stringResource(R.string.backup_import_title)) {
            SettingsInfo(text = stringResource(R.string.backup_import_info))
            OutlinedButton(
                onClick = { picker.launch(PICKABLE_TYPES) },
                enabled = !state.isWorking,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.backup_import_pick))
            }
            if (state.reading) Working(text = stringResource(R.string.backup_reading))
            if (state.importing) Working(text = stringResource(R.string.backup_importing))
            state.imported?.let { ImportedInfo(summary = it) }
        }

        state.error?.let { error ->
            Text(
                text = stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    state.pending?.let { backup ->
        ImportDialog(backup = backup, onConfirm = viewModel::confirmImport, onDismiss = viewModel::cancel)
    }
}

@Composable
private fun ExportButton(label: String, info: String, enabled: Boolean, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(text = label)
        }
        Text(
            text = info,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Working(text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ImportDialog(backup: AccountBackup, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.backup_import_confirm_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = stringResource(R.string.backup_import_confirm_content))
                Text(
                    text = counts(
                        courses = backup.courses.size,
                        chapters = backup.chapters.size,
                        definitions = backup.definitions.size,
                        flashcards = backup.flashcards.size,
                        deadlines = backup.deadlines.size
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (backup.imageFiles.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.backup_import_confirm_images),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(text = stringResource(R.string.backup_import_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun ImportedInfo(summary: ImportSummary) {
    val text = buildString {
        append(stringResource(R.string.backup_imported))
        append(' ')
        append(
            counts(
                courses = summary.courses,
                chapters = summary.chapters,
                definitions = summary.definitions,
                flashcards = summary.flashcards,
                deadlines = summary.deadlines
            )
        )
        if (summary.linkedImages > 0) {
            append(' ')
            append(pluralStringResource(R.plurals.backup_linked_images, summary.linkedImages, summary.linkedImages))
        }
    }
    SettingsInfo(text = text)
}

@Composable
private fun counts(courses: Int, chapters: Int, definitions: Int, flashcards: Int, deadlines: Int): String = listOf(
    pluralStringResource(R.plurals.author_count_course, courses, courses),
    pluralStringResource(R.plurals.author_count_chapter, chapters, chapters),
    pluralStringResource(R.plurals.author_count_definition, definitions, definitions),
    pluralStringResource(R.plurals.author_count_flashcard, flashcards, flashcards),
    pluralStringResource(R.plurals.backup_count_deadline, deadlines, deadlines)
).joinToString(", ")

private fun BackupError.messageRes(): Int = when (this) {
    BackupError.NOT_A_BACKUP -> R.string.backup_error_not_a_backup
    BackupError.NEWER_VERSION -> R.string.backup_error_newer_version
    BackupError.FILE -> R.string.backup_error_file
    BackupError.NETWORK -> R.string.backup_error_network
}

// Opens the share sheet of Android: mail, Drive, Files...
private fun share(context: Context, uri: String, format: BackupFormat, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = if (format == BackupFormat.ZIP) "application/zip" else "application/json"
        putExtra(Intent.EXTRA_STREAM, uri.toUri())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(Intent.createChooser(send, title))
    } catch (_: ActivityNotFoundException) {
        // No app can receive a file: nothing to do, the export stays in the cache
    }
}
