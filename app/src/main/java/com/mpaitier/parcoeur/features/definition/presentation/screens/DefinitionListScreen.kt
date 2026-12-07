package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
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
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionCard
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListViewModel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.LearningProgress
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import kotlinx.coroutines.launch

// Screen of a chapter: its definitions
@Composable
fun DefinitionListScreen(
    onBack: () -> Unit,
    onShowDefinition: (definitionId: String) -> Unit,
    onAddDefinition: () -> Unit,
    viewModel: DefinitionListViewModel = viewModel(factory = DefinitionListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DefinitionListContent(
        uiState = uiState,
        onBack = onBack,
        onShowDefinition = onShowDefinition,
        onAddDefinition = onAddDefinition
    )
}

// Ways to learn the chapter, one tab each; more games will come (flash cards...)
private enum class ChapterTab(@StringRes val title: Int) {
    DEFINITIONS(R.string.chapter_tab_definitions)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DefinitionListContent(
    uiState: DefinitionListUiState,
    onBack: () -> Unit,
    onShowDefinition: (id: String) -> Unit,
    onAddDefinition: () -> Unit
) {
    val tabs = ChapterTab.entries
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = uiState.chapterTitle, onBack = onBack) },
        floatingActionButton = {
            if (tabs[pagerState.currentPage] == ChapterTab.DEFINITIONS) {
                FloatingActionButton(onClick = onAddDefinition) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.definition_add)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryScrollableTabRow(selectedTabIndex = pagerState.currentPage, edgePadding = 16.dp) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(text = stringResource(tab.title)) }
                    )
                }
            }
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                when (tabs[page]) {
                    ChapterTab.DEFINITIONS -> DefinitionsTab(uiState = uiState, onShowDefinition = onShowDefinition)
                }
            }
        }
    }
}

@Composable
private fun DefinitionsTab(uiState: DefinitionListUiState, onShowDefinition: (id: String) -> Unit) {
    when {
        uiState.isLoading -> Unit

        uiState.definitions.isEmpty() -> EmptyState(message = stringResource(R.string.definition_list_empty))

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
                DefinitionCard(definition = definition, onClick = { onShowDefinition(definition.id) })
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
            onAddDefinition = {}
        )
    }
}
