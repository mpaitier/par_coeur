package com.mpaitier.parcoeur.features.year.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.presentation.components.PeriodDialog
import com.mpaitier.parcoeur.features.year.presentation.components.UnplacedCard
import com.mpaitier.parcoeur.features.year.presentation.components.YearCard
import com.mpaitier.parcoeur.features.year.presentation.components.YearDialog
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import com.mpaitier.parcoeur.features.year.presentation.components.yearLabel
import com.mpaitier.parcoeur.features.year.presentation.viewmodels.YearListViewModel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingAddAction
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurLogoTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.presetColors

private const val UNPLACED_KEY = "unplaced"

// Home screen: the years of study. A tap on a year asks for one of its periods,
// whose courses then open.
@Composable
fun YearListScreen(
    onOpenPlace: (YearPlace) -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: YearListViewModel = viewModel(factory = YearListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val newYearId by viewModel.newYearId.collectAsStateWithLifecycle()
    // Only ids and flags are saved: they survive a rotation
    var openYearId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingYearId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingYearId by rememberSaveable { mutableStateOf<String?>(null) }
    var creating by rememberSaveable { mutableStateOf(false) }

    // A new year opens its periods at once
    LaunchedEffect(newYearId) {
        newYearId?.let {
            openYearId = it
            viewModel.onNewYearShown()
        }
    }

    Scaffold(topBar = { ParCoeurLogoTopAppBar() }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> Unit

                uiState.years.isEmpty() && uiState.unplacedCourseCount == 0 -> EmptyState(
                    message = stringResource(R.string.year_list_empty)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = uiState.years, key = { it.year.id }) { item ->
                        YearCard(
                            year = item.year,
                            courseCount = item.courseCount,
                            onClick = { openYearId = item.year.id },
                            onEdit = { editingYearId = item.year.id },
                            onDelete = { deletingYearId = item.year.id }
                        )
                    }
                    if (uiState.unplacedCourseCount > 0) {
                        item(key = UNPLACED_KEY) {
                            UnplacedCard(
                                courseCount = uiState.unplacedCourseCount,
                                onClick = { onOpenPlace(YearPlace.UNPLACED) }
                            )
                        }
                    }
                }
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.COURSES,
                    onCoursesClick = {},
                    onCalendarClick = onCalendarClick,
                    onLibraryClick = onLibraryClick,
                    onSettingsClick = onSettingsClick
                ),
                addAction = FloatingAddAction(label = stringResource(R.string.year_add)) { creating = true }
            )
        }
    }

    if (creating) {
        // Each new year starts with a different preset color
        YearDialog(
            initial = YearDraft(color = presetColors[uiState.years.size % presetColors.size]),
            recentColors = uiState.recentColors,
            editing = false,
            onConfirm = { draft ->
                creating = false
                viewModel.addYear(draft)
            },
            onDismiss = { creating = false }
        )
    }

    uiState.years.firstOrNull { it.year.id == editingYearId }?.let { item ->
        YearDialog(
            initial = YearDraft.of(item.year),
            recentColors = uiState.recentColors,
            editing = true,
            onConfirm = { draft ->
                editingYearId = null
                viewModel.updateYear(item.year.id, draft)
            },
            onDismiss = { editingYearId = null }
        )
    }

    uiState.years.firstOrNull { it.year.id == openYearId }?.let { item ->
        PeriodDialog(
            year = item.year,
            courseCounts = item.courseCounts,
            onPick = { period ->
                openYearId = null
                onOpenPlace(YearPlace(item.year.id, period))
            },
            onDismiss = { openYearId = null }
        )
    }

    uiState.years.firstOrNull { it.year.id == deletingYearId }?.let { item ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.year_delete_title),
            message = stringResource(R.string.year_delete_message, yearLabel(item.year), item.courseCount),
            onConfirm = {
                deletingYearId = null
                viewModel.deleteYear(item.year.id)
            },
            onDismiss = { deletingYearId = null }
        )
    }
}
