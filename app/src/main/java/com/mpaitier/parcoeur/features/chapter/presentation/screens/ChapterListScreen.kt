package com.mpaitier.parcoeur.features.chapter.presentation.screens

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
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.presentation.components.ChapterCard
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListUiState
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Screen of a course: its chapters
@Composable
fun ChapterListScreen(
    onBack: () -> Unit,
    viewModel: ChapterListViewModel = viewModel(factory = ChapterListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ChapterListContent(uiState = uiState, onBack = onBack)
}

@Composable
private fun ChapterListContent(uiState: ChapterListUiState, onBack: () -> Unit) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = uiState.courseName, onBack = onBack) }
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
                    ChapterCard(chapter = chapter)
                }
            }
        }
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
            onBack = {}
        )
    }
}
