package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionActionsDialog
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionCard
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionDialog
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListViewModel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.LearningProgress
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Screen of a chapter: its definitions
@Composable
fun DefinitionListScreen(
    onBack: () -> Unit,
    onShowDefinition: (definitionId: String) -> Unit,
    onExercise: (definitionId: String) -> Unit,
    onEditDefinition: (definitionId: String) -> Unit,
    viewModel: DefinitionListViewModel = viewModel(factory = DefinitionListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DefinitionListContent(
        uiState = uiState,
        onBack = onBack,
        onShowDefinition = onShowDefinition,
        onExercise = onExercise,
        onEditDefinition = onEditDefinition,
        onAddDefinition = viewModel::addDefinition
    )
}

@Composable
private fun DefinitionListContent(
    uiState: DefinitionListUiState,
    onBack: () -> Unit,
    onShowDefinition: (id: String) -> Unit,
    onExercise: (id: String) -> Unit,
    onEditDefinition: (id: String) -> Unit,
    onAddDefinition: (term: String, content: String) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    // Definition tapped by the user: a dialog asks what to do with it
    var tappedDefinitionId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = uiState.chapterTitle, onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.definition_add)
                )
            }
        }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            uiState.definitions.isEmpty() -> EmptyState(
                message = stringResource(R.string.definition_list_empty),
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "progress") {
                    LearningProgress(
                        definitions = uiState.definitions,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(items = uiState.definitions, key = { it.id }) { definition ->
                    DefinitionCard(definition = definition, onClick = { tappedDefinitionId = definition.id })
                }
            }
        }
    }

    uiState.definitions.firstOrNull { it.id == tappedDefinitionId }?.let { definition ->
        DefinitionActionsDialog(
            definition = definition,
            onShowDefinition = {
                tappedDefinitionId = null
                onShowDefinition(definition.id)
            },
            onExercise = {
                tappedDefinitionId = null
                onExercise(definition.id)
            },
            onEdit = {
                tappedDefinitionId = null
                onEditDefinition(definition.id)
            },
            onDismiss = { tappedDefinitionId = null }
        )
    }

    if (showAddDialog) {
        DefinitionDialog(
            title = stringResource(R.string.definition_add),
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { term, content ->
                showAddDialog = false
                onAddDefinition(term, content)
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DefinitionListPreview() {
    ParCoeurTheme {
        DefinitionListContent(
            uiState = DefinitionListUiState(
                chapterTitle = "La cellule",
                definitions = listOf(
                    Definition(
                        id = "1",
                        chapterId = "c",
                        term = "Mitochondrie",
                        content = "Organite qui produit l’essentiel de l’énergie de la cellule.",
                        level = LearningLevel.LEVEL_4
                    ),
                    Definition(
                        id = "2",
                        chapterId = "c",
                        term = "Noyau",
                        content = "Compartiment qui contient l’ADN de la cellule eucaryote.",
                        level = LearningLevel.NOT_STARTED
                    )
                ),
                isLoading = false
            ),
            onBack = {},
            onShowDefinition = {},
            onExercise = {},
            onEditDefinition = {},
            onAddDefinition = { _, _ -> }
        )
    }
}
