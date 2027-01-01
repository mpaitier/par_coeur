package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.mpaitier.parcoeur.features.definition.presentation.components.ResetChapterDialogs
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionListViewModel
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardSortOrder
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlashcardGridCard
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlashcardSortMenu
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseSeries
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.FlashcardGameActions
import com.mpaitier.parcoeur.features.learning.presentation.components.GamesDialog
import com.mpaitier.parcoeur.features.learning.presentation.components.LearningProgress
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.presentation.components.TermExportDialog
import com.mpaitier.parcoeur.features.transfer.presentation.components.TransferButtons
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ExportTarget
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonKey
import com.mpaitier.parcoeur.shared.components.FloatingButtonSpec
import com.mpaitier.parcoeur.shared.components.FloatingButtons
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItemsFromHere
import kotlinx.coroutines.launch

// Screen of a chapter: its definitions, and its flashcards in the next tab
@Composable
fun DefinitionListScreen(
    onBack: () -> Unit,
    onShowDefinition: (definitionId: String) -> Unit,
    onAddDefinition: () -> Unit,
    onShowFlashcard: (flashcardId: String) -> Unit,
    onAddFlashcard: () -> Unit,
    onImport: (flashcards: Boolean) -> Unit,
    floatingButtons: FloatingButtonsState,
    onStartExercises: (definitionIds: List<String>) -> Unit,
    onStartFlashcards: (flashcardIds: List<String>) -> Unit,
    viewModel: DefinitionListViewModel = viewModel(factory = DefinitionListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Kind preselected in the export dialog, null while it is closed
    var exportKind by rememberSaveable { mutableStateOf<TransferKind?>(null) }

    DefinitionListContent(
        uiState = uiState,
        onBack = onBack,
        onShowDefinition = onShowDefinition,
        onAddDefinition = onAddDefinition,
        onShowFlashcard = onShowFlashcard,
        onAddFlashcard = onAddFlashcard,
        transfer = ChapterTransferActions(onImport = onImport, onExport = { exportKind = it }),
        floatingButtons = floatingButtons,
        onResetDefinitions = viewModel::resetDefinitions,
        onSelectFlashcardSort = viewModel::selectFlashcardSort,
        countDefinitions = viewModel::countDefinitions,
        onStartGame = { filter, series ->
            val ids = viewModel.pickDefinitions(filter, series)
            if (ids.isNotEmpty()) onStartExercises(ids)
        },
        flashcardGame = FlashcardGameActions(
            count = viewModel::countFlashcards,
            onStart = { filter, series ->
                val ids = viewModel.pickFlashcards(filter, series)
                if (ids.isNotEmpty()) onStartFlashcards(ids)
            }
        )
    )

    exportKind?.let { kind ->
        TermExportDialog(
            target = ExportTarget.Chapter(viewModel.chapterId),
            initialKind = kind,
            onDismiss = { exportKind = null }
        )
    }
}

// Import of a list into the chapter and export of the chapter, for the tab shown
private data class ChapterTransferActions(
    val onImport: (flashcards: Boolean) -> Unit,
    val onExport: (TransferKind) -> Unit
)

// Ways to learn the chapter, one tab each, swiped from one to the other
private enum class ChapterTab(@StringRes val title: Int) {
    DEFINITIONS(R.string.chapter_tab_definitions),
    FLASHCARDS(R.string.chapter_tab_flashcards)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DefinitionListContent(
    uiState: DefinitionListUiState,
    onBack: () -> Unit,
    onShowDefinition: (id: String) -> Unit,
    onAddDefinition: () -> Unit,
    onShowFlashcard: (id: String) -> Unit,
    onAddFlashcard: () -> Unit,
    transfer: ChapterTransferActions,
    floatingButtons: FloatingButtonsState,
    onResetDefinitions: () -> Unit,
    onSelectFlashcardSort: (FlashcardSortOrder) -> Unit,
    countDefinitions: (ExerciseFilter) -> Int,
    onStartGame: (filter: ExerciseFilter, series: ExerciseSeries) -> Unit,
    flashcardGame: FlashcardGameActions
) {
    val tabs = ChapterTab.entries
    var showGames by rememberSaveable { mutableStateOf(false) }
    var showReset by rememberSaveable { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    // On entering, a chapter with flashcards but no definition opens on its
    // flashcards. Only once: deleting the last definition later changes nothing.
    var tabChosen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.isLoading) {
        if (uiState.isLoading || tabChosen) return@LaunchedEffect
        tabChosen = true
        if (uiState.definitions.isEmpty() && uiState.flashcards.isNotEmpty()) {
            pagerState.scrollToPage(tabs.indexOf(ChapterTab.FLASHCARDS))
        }
    }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = uiState.chapterTitle,
                onBack = onBack,
                actions = {
                    // Sorting is offered on the flashcards tab, once there is something to sort
                    if (tabs[pagerState.currentPage] == ChapterTab.FLASHCARDS && uiState.flashcards.size > 1) {
                        FlashcardSortMenu(sort = uiState.flashcardSort, onSelect = onSelectFlashcardSort)
                    }
                    val onFlashcards = tabs[pagerState.currentPage] == ChapterTab.FLASHCARDS
                    TransferButtons(
                        exportDescription = stringResource(R.string.export_chapter_menu),
                        onExport = {
                            transfer.onExport(if (onFlashcards) TransferKind.FLASHCARDS else TransferKind.DEFINITIONS)
                        },
                        onImport = { transfer.onImport(onFlashcards) }
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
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
                        ChapterTab.DEFINITIONS -> DefinitionsTab(
                            uiState = uiState,
                            onShowDefinition = onShowDefinition,
                            onReset = { showReset = true }
                        )

                        ChapterTab.FLASHCARDS -> FlashcardsTab(uiState = uiState, onShowFlashcard = onShowFlashcard)
                    }
                }
            }
            FloatingButtons(
                state = floatingButtons,
                buttons = listOf(
                    // Adds to the tab shown
                    when (tabs[pagerState.currentPage]) {
                        ChapterTab.DEFINITIONS -> FloatingButtonSpec(
                            key = FloatingButtonKey.ADD,
                            iconRes = R.drawable.ic_add,
                            label = stringResource(R.string.definition_add),
                            onClick = onAddDefinition
                        )

                        ChapterTab.FLASHCARDS -> FloatingButtonSpec(
                            key = FloatingButtonKey.ADD,
                            iconRes = R.drawable.ic_add,
                            label = stringResource(R.string.flashcard_add),
                            onClick = onAddFlashcard
                        )
                    },
                    FloatingButtonSpec(
                        key = FloatingButtonKey.GAMES,
                        iconRes = R.drawable.ic_extension,
                        label = stringResource(R.string.games_title),
                        onClick = { showGames = true }
                    )
                ),
                modifier = Modifier.padding(padding),
                menuItems = mainMenuItemsFromHere()
            )
        }
    }

    if (showGames) {
        GamesDialog(
            count = countDefinitions,
            onStart = { filter, series ->
                showGames = false
                onStartGame(filter, series)
            },
            flashcards = FlashcardGameActions(
                count = flashcardGame.count,
                onStart = { filter, series ->
                    showGames = false
                    flashcardGame.onStart(filter, series)
                }
            ),
            onDismiss = { showGames = false }
        )
    }

    if (showReset) {
        ResetChapterDialogs(
            chapterTitle = uiState.chapterTitle,
            onConfirm = {
                showReset = false
                onResetDefinitions()
            },
            onDismiss = { showReset = false }
        )
    }
}

@Composable
private fun DefinitionsTab(
    uiState: DefinitionListUiState,
    onShowDefinition: (id: String) -> Unit,
    onReset: () -> Unit
) {
    when {
        uiState.isLoading -> Unit

        uiState.definitions.isEmpty() -> EmptyState(message = stringResource(R.string.definition_list_empty))

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "progress") {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LearningProgress(definitions = uiState.definitions, modifier = Modifier.weight(1f))
                    // Nothing to reset while no definition is started
                    if (uiState.definitions.any { it.hasProgress }) {
                        TextButton(onClick = onReset) {
                            Icon(
                                painter = painterResource(R.drawable.ic_replay),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(18.dp)
                            )
                            Text(text = stringResource(R.string.action_reset))
                        }
                    }
                }
            }
            items(items = uiState.definitions, key = { it.id }) { definition ->
                DefinitionCard(definition = definition, onClick = { onShowDefinition(definition.id) })
            }
        }
    }
}

// Two columns of cards of the same size
@Composable
private fun FlashcardsTab(uiState: DefinitionListUiState, onShowFlashcard: (id: String) -> Unit) {
    when {
        uiState.isLoading -> Unit

        uiState.flashcards.isEmpty() -> EmptyState(message = stringResource(R.string.flashcard_list_empty))

        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(FLASHCARD_COLUMNS),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = uiState.flashcards, key = { it.id }) { flashcard ->
                FlashcardGridCard(flashcard = flashcard, onClick = { onShowFlashcard(flashcard.id) })
            }
        }
    }
}

private const val FLASHCARD_COLUMNS = 2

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
            onAddDefinition = {},
            onShowFlashcard = {},
            onAddFlashcard = {},
            transfer = ChapterTransferActions(onImport = {}, onExport = {}),
            floatingButtons = remember { FloatingButtonsState(emptyMap()) },
            onResetDefinitions = {},
            onSelectFlashcardSort = {},
            countDefinitions = { 0 },
            onStartGame = { _, _ -> },
            flashcardGame = FlashcardGameActions(count = { 0 }, onStart = { _, _ -> })
        )
    }
}
