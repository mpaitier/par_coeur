package com.mpaitier.parcoeur.features.library.presentation.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.presentation.components.ChapterTargetDialog
import com.mpaitier.parcoeur.features.library.presentation.components.CourseTargetDialog
import com.mpaitier.parcoeur.features.library.presentation.components.LibraryResultCard
import com.mpaitier.parcoeur.features.library.presentation.components.typeLabel
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.CopyMessage
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryUiState
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems

// Search in what the other users shared, and copy it into my courses
@Composable
fun LibraryScreen(
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenCourse: (courseId: String) -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val copyTargets by viewModel.copyTargets.collectAsStateWithLifecycle()
    // Entry waiting for the user to choose where its copy goes
    var pendingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    // A copied course opens right away
    LaunchedEffect(state.copiedCourseId) {
        state.copiedCourseId?.let { courseId ->
            viewModel.onCourseOpened()
            onOpenCourse(courseId)
        }
    }

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.library_title)) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SearchBar(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.search()
                    },
                    onTypeChange = viewModel::onTypeChange,
                    onOnlyNotAddedChange = viewModel::onOnlyNotAddedChange
                )
                LibraryResults(
                    state = state,
                    onAdd = { entry ->
                        if (entry.type == LibraryItemType.COURSE) {
                            viewModel.copyCourse(entry)
                        } else {
                            pendingEntryId = entry.id
                        }
                    }
                )
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.LIBRARY,
                    onCoursesClick = onCoursesClick,
                    onCalendarClick = onCalendarClick,
                    onLibraryClick = {},
                    onSettingsClick = onSettingsClick
                )
            )
        }
    }

    state.results.firstOrNull { it.entry.id == pendingEntryId }?.entry?.let { entry ->
        when (entry.type) {
            LibraryItemType.COURSE -> Unit

            LibraryItemType.CHAPTER -> CourseTargetDialog(
                targets = copyTargets,
                onPick = { course ->
                    pendingEntryId = null
                    viewModel.copyChapter(entry, course)
                },
                onDismiss = { pendingEntryId = null }
            )

            LibraryItemType.DEFINITION -> ChapterTargetDialog(
                targets = copyTargets,
                onPick = { chapter ->
                    pendingEntryId = null
                    viewModel.copyDefinition(entry, chapter)
                },
                onDismiss = { pendingEntryId = null }
            )
        }
    }
}

@Composable
private fun SearchBar(
    state: LibraryUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onTypeChange: (LibraryItemType) -> Unit,
    onOnlyNotAddedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = stringResource(R.string.library_search_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() })
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibraryItemType.entries.forEach { type ->
                FilterChip(
                    selected = state.type == type,
                    onClick = { onTypeChange(type) },
                    label = { Text(text = stringResource(typeLabel(type))) }
                )
            }
            VerticalDivider(modifier = Modifier.padding(vertical = 8.dp))
            FilterChip(
                selected = state.onlyNotAdded,
                onClick = { onOnlyNotAddedChange(!state.onlyNotAdded) },
                label = { Text(text = stringResource(R.string.library_only_not_added)) }
            )
        }
        if (state.isSearching || state.isCopying) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        CopyFeedback(message = state.message)
    }
}

@Composable
private fun CopyFeedback(message: CopyMessage?) {
    when (message) {
        null -> Unit

        is CopyMessage.Copied -> Text(
            text = if (message.targetName.isEmpty()) {
                stringResource(R.string.library_copied_course)
            } else {
                stringResource(R.string.library_copied_into, message.targetName)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        CopyMessage.Failed -> Text(
            text = stringResource(R.string.library_copy_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun LibraryResults(state: LibraryUiState, onAdd: (LibraryEntry) -> Unit) {
    when {
        !state.hasSearched -> EmptyState(message = stringResource(R.string.library_intro))

        state.searchFailed -> EmptyState(message = stringResource(R.string.library_search_failed))

        state.results.isEmpty() && !state.isSearching -> EmptyState(
            message = stringResource(R.string.library_no_result)
        )

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = state.results, key = { it.entry.id }) { result ->
                LibraryResultCard(
                    entry = result.entry,
                    alreadyAdded = result.alreadyAdded,
                    enabled = !state.isCopying,
                    onAdd = { onAdd(result.entry) }
                )
            }
        }
    }
}
