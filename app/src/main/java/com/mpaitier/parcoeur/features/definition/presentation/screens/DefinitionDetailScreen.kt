package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionDialog
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionDetailUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionDetailViewModel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelSelector
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.exerciseActionRes
import com.mpaitier.parcoeur.features.learning.presentation.components.lastPracticeLabel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

@Composable
fun DefinitionDetailScreen(
    onBack: () -> Unit,
    onExercise: () -> Unit,
    viewModel: DefinitionDetailViewModel = viewModel(factory = DefinitionDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DefinitionDetailContent(
        uiState = uiState,
        onBack = onBack,
        onExercise = onExercise,
        onUpdate = viewModel::updateDefinition,
        onSelectLevel = viewModel::setLevel,
        onDelete = { viewModel.deleteDefinition(onDeleted = onBack) }
    )
}

@Composable
private fun DefinitionDetailContent(
    uiState: DefinitionDetailUiState,
    onBack: () -> Unit,
    onExercise: () -> Unit,
    onUpdate: (term: String, content: String) -> Unit,
    onSelectLevel: (LearningLevel) -> Unit,
    onDelete: () -> Unit
) {
    val definition = uiState.definition
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = definition?.term.orEmpty(),
                onBack = onBack,
                actions = {
                    if (definition != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = stringResource(R.string.action_edit)
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = stringResource(R.string.action_delete)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            definition == null -> EmptyState(
                message = stringResource(R.string.definition_not_found),
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = definition.content, style = MaterialTheme.typography.bodyLarge)
                LevelTimeline(level = definition.level)
                Text(
                    text = lastPracticeLabel(definition.lastPracticedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.definition_level_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LevelSelector(selected = definition.level, onSelect = onSelectLevel)
                Button(onClick = onExercise, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(exerciseActionRes(definition.level)))
                }
            }
        }
    }

    if (showEditDialog && definition != null) {
        DefinitionDialog(
            title = stringResource(R.string.definition_edit),
            confirmLabel = stringResource(R.string.action_save),
            initialTerm = definition.term,
            initialContent = definition.content,
            onConfirm = { term, content ->
                showEditDialog = false
                onUpdate(term, content)
            },
            onDismiss = { showEditDialog = false }
        )
    }

    if (showDeleteDialog && definition != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.definition_delete_title),
            message = stringResource(R.string.definition_delete_message, definition.term),
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DefinitionDetailPreview() {
    ParCoeurTheme {
        DefinitionDetailContent(
            uiState = DefinitionDetailUiState(
                definition = Definition(
                    id = "1",
                    chapterId = "c",
                    term = "Mitochondrie",
                    content = "Organite qui produit l’essentiel de l’énergie de la cellule.",
                    level = LearningLevel.LEVEL_2_MANY_BLANKS
                ),
                isLoading = false
            ),
            onBack = {},
            onExercise = {},
            onUpdate = { _, _ -> },
            onSelectLevel = {},
            onDelete = {}
        )
    }
}
