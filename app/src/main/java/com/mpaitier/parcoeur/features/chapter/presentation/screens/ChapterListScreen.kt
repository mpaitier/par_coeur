package com.mpaitier.parcoeur.features.chapter.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.presentation.components.ChapterCard
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListUiState
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListViewModel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TextInputDialog

// Screen of a course: its chapters
@Composable
fun ChapterListScreen(
    onBack: () -> Unit,
    onChapterClick: (chapterId: String) -> Unit,
    onDeadlinesClick: () -> Unit,
    viewModel: ChapterListViewModel = viewModel(factory = ChapterListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ChapterListContent(
        uiState = uiState,
        onBack = onBack,
        onChapterClick = onChapterClick,
        onDeadlinesClick = onDeadlinesClick,
        onAddChapter = viewModel::addChapter,
        onRenameChapter = viewModel::renameChapter,
        onDeleteChapter = viewModel::deleteChapter
    )
}

@Composable
private fun ChapterListContent(
    uiState: ChapterListUiState,
    onBack: () -> Unit,
    onChapterClick: (id: String) -> Unit,
    onDeadlinesClick: () -> Unit,
    onAddChapter: (title: String) -> Unit,
    onRenameChapter: (id: String, title: String) -> Unit,
    onDeleteChapter: (id: String) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var renamingChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingChapterId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = uiState.courseName,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onDeadlinesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_event),
                            contentDescription = stringResource(R.string.deadline_list_open)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.chapter_add)
                )
            }
        }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            uiState.chapters.isEmpty() -> EmptyState(
                message = stringResource(R.string.chapter_list_empty),
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = uiState.chapters, key = { it.id }) { chapter ->
                    ChapterCard(
                        chapter = chapter,
                        onClick = { onChapterClick(chapter.id) },
                        onRename = { renamingChapterId = chapter.id },
                        onDelete = { deletingChapterId = chapter.id }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        TextInputDialog(
            title = stringResource(R.string.chapter_add),
            label = stringResource(R.string.chapter_title_label),
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { title ->
                showAddDialog = false
                onAddChapter(title)
            },
            onDismiss = { showAddDialog = false }
        )
    }

    uiState.chapters.firstOrNull { it.id == renamingChapterId }?.let { chapter ->
        TextInputDialog(
            title = stringResource(R.string.chapter_rename),
            label = stringResource(R.string.chapter_title_label),
            confirmLabel = stringResource(R.string.action_rename),
            initialValue = chapter.title,
            onConfirm = { title ->
                renamingChapterId = null
                onRenameChapter(chapter.id, title)
            },
            onDismiss = { renamingChapterId = null }
        )
    }

    uiState.chapters.firstOrNull { it.id == deletingChapterId }?.let { chapter ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.chapter_delete_title),
            message = stringResource(R.string.chapter_delete_message, chapter.title),
            onConfirm = {
                deletingChapterId = null
                onDeleteChapter(chapter.id)
            },
            onDismiss = { deletingChapterId = null }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterListPreview() {
    ParCoeurTheme {
        ChapterListContent(
            uiState = ChapterListUiState(
                courseName = "Biologie cellulaire",
                chapters = listOf(
                    Chapter(id = "1", courseId = "c", title = "La cellule", position = 1),
                    Chapter(id = "2", courseId = "c", title = "La division cellulaire", position = 2)
                ),
                isLoading = false
            ),
            onBack = {},
            onChapterClick = {},
            onDeadlinesClick = {},
            onAddChapter = {},
            onRenameChapter = { _, _ -> },
            onDeleteChapter = {}
        )
    }
}
