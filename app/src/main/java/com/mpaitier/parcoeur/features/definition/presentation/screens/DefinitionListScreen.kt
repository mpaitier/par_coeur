package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionCard
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListViewModel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Screen of a chapter: its definitions
@Composable
fun DefinitionListScreen(
    onBack: () -> Unit,
    viewModel: DefinitionListViewModel = viewModel(factory = DefinitionListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DefinitionListContent(uiState = uiState, onBack = onBack)
}

@Composable
private fun DefinitionListContent(uiState: DefinitionListUiState, onBack: () -> Unit) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = uiState.chapterTitle, onBack = onBack) }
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
                items(items = uiState.definitions, key = { it.id }) { definition ->
                    DefinitionCard(definition = definition)
                }
            }
        }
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
                        level = LearningLevel.LEARNED
                    ),
                    Definition(
                        id = "2",
                        chapterId = "c",
                        term = "Noyau",
                        content = "Compartiment qui contient l’ADN de la cellule eucaryote.",
                        level = LearningLevel.NEW
                    )
                ),
                isLoading = false
            ),
            onBack = {}
        )
    }
}
