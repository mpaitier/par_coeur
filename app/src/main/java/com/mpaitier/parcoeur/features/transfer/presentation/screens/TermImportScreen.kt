package com.mpaitier.parcoeur.features.transfer.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.transfer.domain.entities.DuplicatePolicy
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkipReason
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkippedLine
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportResult
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermSeparator
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.presentation.components.kindChipLabel
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ImportError
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ImportRow
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ImportStep
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.TermImportUiState
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.TermImportViewModel
import com.mpaitier.parcoeur.shared.components.MainMenuFloatingButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Files the picker offers: CSV and text, which some apps give as bytes
private val PICKABLE_TYPES =
    arrayOf("text/*", "application/csv", "application/vnd.ms-excel", "application/octet-stream")

// A list pasted or read from a file, added to a chapter after a preview
@Composable
fun TermImportScreen(
    onBack: () -> Unit,
    viewModel: TermImportViewModel = viewModel(factory = TermImportViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.onFilePicked(it.toString()) }
    }

    // From the preview, back returns to the text
    BackHandler(enabled = uiState.step == ImportStep.PREVIEW && !uiState.importing) { viewModel.editText() }

    TermImportContent(
        uiState = uiState,
        actions = TermImportActions(
            onBack = onBack,
            onTextChange = viewModel::setText,
            onPickFile = { picker.launch(PICKABLE_TYPES) },
            onPreview = viewModel::showPreview,
            onEditText = viewModel::editText,
            onSeparatorChange = viewModel::setSeparator,
            onUseCustom = viewModel::useCustomSeparators,
            onCustomTermChange = viewModel::setCustomTerm,
            onCustomRowChange = viewModel::setCustomRow,
            onJoinLooseLinesChange = viewModel::setJoinLooseLines,
            onKindChange = viewModel::setKind,
            onPolicyChange = viewModel::setPolicy,
            onToggleRow = viewModel::toggleRow,
            onToggleAll = viewModel::toggleAll,
            onImport = viewModel::importList,
            onRestart = viewModel::restart
        )
    )
}

private data class TermImportActions(
    val onBack: () -> Unit,
    val onTextChange: (String) -> Unit,
    val onPickFile: () -> Unit,
    val onPreview: () -> Unit,
    val onEditText: () -> Unit,
    val onSeparatorChange: (TermSeparator?) -> Unit,
    val onUseCustom: () -> Unit,
    val onCustomTermChange: (String) -> Unit,
    val onCustomRowChange: (String) -> Unit,
    val onJoinLooseLinesChange: (Boolean) -> Unit,
    val onKindChange: (TransferKind) -> Unit,
    val onPolicyChange: (DuplicatePolicy) -> Unit,
    val onToggleRow: (index: Int) -> Unit,
    val onToggleAll: () -> Unit,
    val onImport: () -> Unit,
    val onRestart: () -> Unit
) {
    companion object {
        val NONE = TermImportActions({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}

@Composable
private fun TermImportContent(uiState: TermImportUiState, actions: TermImportActions) {
    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = uiState.chapterTitle.ifEmpty { stringResource(R.string.import_title) },
                onBack = if (uiState.step == ImportStep.PREVIEW) actions.onEditText else actions.onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (uiState.step) {
                    ImportStep.INPUT -> InputBottomBar(uiState = uiState, actions = actions)
                    ImportStep.PREVIEW -> PreviewBottomBar(uiState = uiState, onImport = actions.onImport)
                    ImportStep.DONE -> DoneBottomBar(onBack = actions.onBack, onRestart = actions.onRestart)
                }
            }
        }
    ) { padding ->
        when (uiState.step) {
            ImportStep.INPUT -> InputStep(
                uiState = uiState,
                actions = actions,
                modifier = Modifier.padding(padding)
            )

            ImportStep.PREVIEW -> PreviewStep(uiState = uiState, actions = actions, contentPadding = padding)

            ImportStep.DONE -> DoneStep(
                kind = uiState.kind,
                result = uiState.result,
                modifier = Modifier.padding(padding)
            )
        }
        MainMenuFloatingButton(modifier = Modifier.padding(padding))
    }
}

@Composable
private fun InputStep(uiState: TermImportUiState, actions: TermImportActions, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.import_input_info),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedButton(
            onClick = actions.onPickFile,
            enabled = !uiState.reading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.import_pick_file))
        }
        if (uiState.reading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = uiState.text,
            onValueChange = actions.onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = { Text(text = stringResource(R.string.import_text_label)) },
            placeholder = { Text(text = stringResource(R.string.import_text_placeholder)) },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )
    }
}

@Composable
private fun InputBottomBar(uiState: TermImportUiState, actions: TermImportActions) {
    uiState.error?.let { error ->
        Text(
            text = stringResource(
                when (error) {
                    ImportError.FILE -> R.string.import_error_file
                    ImportError.NOTHING_FOUND -> R.string.import_error_nothing
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
    Button(
        onClick = actions.onPreview,
        enabled = uiState.text.isNotBlank() && !uiState.reading,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = stringResource(R.string.import_preview))
    }
}

@Composable
private fun PreviewStep(uiState: TermImportUiState, actions: TermImportActions, contentPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "options") { PreviewOptions(uiState = uiState, actions = actions) }
        item(key = "summary") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = summary(uiState.plan),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall
                )
                if (uiState.rows.isNotEmpty()) {
                    TextButton(onClick = actions.onToggleAll) {
                        val allChecked = uiState.rows.all { it.checked }
                        Text(
                            text = stringResource(
                                if (allChecked) R.string.import_uncheck_all else R.string.import_check_all
                            )
                        )
                    }
                }
            }
        }
        items(items = uiState.rows, key = { "row-${it.index}" }) { row ->
            EntryRow(row = row, policy = uiState.policy, onToggle = { actions.onToggleRow(row.index) })
        }
        if (uiState.skipped.isNotEmpty()) {
            item(key = "skipped") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = pluralStringResource(
                            R.plurals.import_skipped_title,
                            uiState.skipped.size,
                            uiState.skipped.size
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = stringResource(R.string.import_skipped_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(items = uiState.skipped, key = { "skipped-${it.line}" }) { line -> SkippedRow(line = line) }
        }
    }
}

@Composable
private fun PreviewOptions(uiState: TermImportUiState, actions: TermImportActions) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OptionTitle(text = stringResource(R.string.import_kind_title))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TransferKind.entries.forEach { kind ->
                FilterChip(
                    selected = uiState.kind == kind,
                    onClick = { actions.onKindChange(kind) },
                    label = { Text(text = kindChipLabel(kind)) }
                )
            }
        }

        OptionTitle(text = stringResource(R.string.import_separator_title))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !uiState.custom && uiState.separator == null,
                onClick = { actions.onSeparatorChange(null) },
                label = {
                    val found = uiState.usedSeparator
                    Text(
                        text = if (!uiState.custom && uiState.separator == null && found != null) {
                            stringResource(R.string.import_separator_auto_found, separatorLabel(found))
                        } else {
                            stringResource(R.string.import_separator_auto)
                        }
                    )
                }
            )
            TermSeparator.entries.forEach { separator ->
                FilterChip(
                    selected = !uiState.custom && uiState.separator == separator,
                    onClick = { actions.onSeparatorChange(separator) },
                    label = { Text(text = separatorLabel(separator)) }
                )
            }
            FilterChip(
                selected = uiState.custom,
                onClick = actions.onUseCustom,
                label = { Text(text = stringResource(R.string.import_separator_custom)) }
            )
        }
        if (uiState.custom) CustomSeparatorFields(uiState = uiState, actions = actions)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = uiState.joinLooseLines,
                    onValueChange = actions.onJoinLooseLinesChange,
                    role = Role.Checkbox
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = uiState.joinLooseLines, onCheckedChange = null)
            Text(
                text = stringResource(R.string.import_join_lines),
                modifier = Modifier.padding(start = 12.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (uiState.duplicateCount > 0) {
            val count = uiState.duplicateCount
            OptionTitle(text = pluralStringResource(R.plurals.import_duplicates_title, count, count))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DuplicatePolicy.entries.forEach { policy ->
                    FilterChip(
                        selected = uiState.policy == policy,
                        onClick = { actions.onPolicyChange(policy) },
                        label = { Text(text = policyLabel(policy)) }
                    )
                }
            }
            Text(
                text = stringResource(
                    when (uiState.policy) {
                        DuplicatePolicy.SKIP -> R.string.import_policy_skip_info
                        DuplicatePolicy.REPLACE -> R.string.import_policy_replace_info
                        DuplicatePolicy.KEEP_BOTH -> R.string.import_policy_keep_both_info
                    }
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}

// The separators typed by the user: between the term and the definition, and between two elements
@Composable
private fun CustomSeparatorFields(uiState: TermImportUiState, actions: TermImportActions) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = uiState.customTerm,
            onValueChange = actions.onCustomTermChange,
            modifier = Modifier.weight(1f),
            label = { Text(text = stringResource(R.string.import_custom_term_label)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )
        OutlinedTextField(
            value = uiState.customRow,
            onValueChange = actions.onCustomRowChange,
            modifier = Modifier.weight(1f),
            label = { Text(text = stringResource(R.string.import_custom_row_label)) },
            placeholder = { Text(text = stringResource(R.string.import_custom_row_placeholder)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )
    }
    Text(
        text = stringResource(R.string.import_custom_info),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun OptionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun EntryRow(row: ImportRow, policy: DuplicatePolicy, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = row.checked, onValueChange = { onToggle() }, role = Role.Checkbox)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(checked = row.checked, onCheckedChange = null)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = row.term.entry.term,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = markdownToPlainText(row.term.entry.content),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = PREVIEW_LINES,
                overflow = TextOverflow.Ellipsis
            )
            val note = buildList {
                add(stringResource(R.string.import_line, row.term.line))
                if (row.duplicate) add(duplicateLabel(policy))
            }.joinToString(" · ")
            val colors = MaterialTheme.colorScheme
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = if (row.duplicate) colors.tertiary else colors.outline
            )
        }
    }
}

@Composable
private fun SkippedRow(line: SkippedLine) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(R.string.import_line, line.line) + " · " + skipReasonLabel(line.reason),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = line.text.ifBlank { " " },
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            maxLines = PREVIEW_LINES,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PreviewBottomBar(uiState: TermImportUiState, onImport: () -> Unit) {
    if (uiState.importing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    val count = uiState.plan.additions.size + uiState.plan.replacements.size
    Button(
        onClick = onImport,
        enabled = !uiState.importing && !uiState.plan.isEmpty,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = when (uiState.kind) {
                TransferKind.DEFINITIONS -> pluralStringResource(R.plurals.import_confirm_definitions, count, count)
                TransferKind.FLASHCARDS -> pluralStringResource(R.plurals.import_confirm_flashcards, count, count)
            }
        )
    }
}

@Composable
private fun DoneStep(kind: TransferKind, result: TermImportResult?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = stringResource(R.string.import_done_title), style = MaterialTheme.typography.titleLarge)
        if (result != null) {
            Text(
                text = when (kind) {
                    TransferKind.DEFINITIONS -> pluralStringResource(
                        R.plurals.import_done_definitions,
                        result.added,
                        result.added
                    )

                    TransferKind.FLASHCARDS -> pluralStringResource(
                        R.plurals.import_done_flashcards,
                        result.added,
                        result.added
                    )
                },
                style = MaterialTheme.typography.bodyLarge
            )
            if (result.replaced > 0) {
                Text(
                    text = pluralStringResource(R.plurals.import_done_replaced, result.replaced, result.replaced),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun DoneBottomBar(onBack: () -> Unit, onRestart: () -> Unit) {
    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.import_back_to_chapter))
    }
    OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth()) {
        Text(text = stringResource(R.string.import_another))
    }
}

@Composable
private fun summary(plan: TermImportPlan): String = listOfNotNull(
    pluralStringResource(R.plurals.import_summary_added, plan.additions.size, plan.additions.size),
    plan.replacements.size.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.import_summary_replaced, it, it) },
    plan.ignored.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.import_summary_ignored, it, it) }
).joinToString(" · ")

@Composable
private fun separatorLabel(separator: TermSeparator): String = stringResource(
    when (separator) {
        TermSeparator.TAB -> R.string.import_separator_tab
        TermSeparator.SEMICOLON -> R.string.import_separator_semicolon
        TermSeparator.COLON -> R.string.import_separator_colon
        TermSeparator.COMMA -> R.string.import_separator_comma
    }
)

@Composable
private fun policyLabel(policy: DuplicatePolicy): String = stringResource(
    when (policy) {
        DuplicatePolicy.SKIP -> R.string.import_policy_skip
        DuplicatePolicy.REPLACE -> R.string.import_policy_replace
        DuplicatePolicy.KEEP_BOTH -> R.string.import_policy_keep_both
    }
)

@Composable
private fun duplicateLabel(policy: DuplicatePolicy): String = stringResource(
    when (policy) {
        DuplicatePolicy.SKIP -> R.string.import_duplicate_skipped
        DuplicatePolicy.REPLACE -> R.string.import_duplicate_replaced
        DuplicatePolicy.KEEP_BOTH -> R.string.import_duplicate_kept
    }
)

@Composable
private fun skipReasonLabel(reason: SkipReason): String = stringResource(
    when (reason) {
        SkipReason.NO_SEPARATOR -> R.string.import_skip_no_separator
        SkipReason.EMPTY_TERM -> R.string.import_skip_empty_term
        SkipReason.EMPTY_CONTENT -> R.string.import_skip_empty_content
    }
)

private const val PREVIEW_LINES = 3

@Preview(showBackground = true)
@Composable
private fun TermImportPreview() {
    ParCoeurTheme {
        TermImportContent(
            uiState = TermImportUiState(
                chapterTitle = "La cellule",
                usedSeparator = TermSeparator.COLON,
                step = ImportStep.PREVIEW,
                rows = listOf(
                    ImportRow(0, ParsedTerm(1, TermEntry("Mitose", "Division en deux cellules")), true, false),
                    ImportRow(1, ParsedTerm(2, TermEntry("Noyau", "Contient l’ADN")), true, true)
                ),
                skipped = listOf(SkippedLine(3, "Chapitre 2", SkipReason.NO_SEPARATOR)),
                duplicateCount = 1,
                plan = TermImportPlan(listOf(TermEntry("Mitose", "Division en deux cellules")), emptyList(), 1)
            ),
            actions = TermImportActions.NONE
        )
    }
}
