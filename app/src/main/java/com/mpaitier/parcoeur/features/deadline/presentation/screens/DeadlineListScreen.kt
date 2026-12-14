package com.mpaitier.parcoeur.features.deadline.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.presentation.components.DeadlineCard
import com.mpaitier.parcoeur.features.deadline.presentation.components.DeadlineDialog
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineForm
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineListUiState
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineListViewModel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonKey
import com.mpaitier.parcoeur.shared.components.FloatingButtonSpec
import com.mpaitier.parcoeur.shared.components.FloatingButtons
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItemsFromHere
import com.mpaitier.parcoeur.shared.components.rememberNotificationPermissionRequest
import java.time.LocalDate

private const val DEFAULT_DAYS_AHEAD = 7L

@Composable
fun DeadlineListScreen(
    onBack: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: DeadlineListViewModel = viewModel(factory = DeadlineListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DeadlineListContent(
        uiState = uiState,
        onBack = onBack,
        floatingButtons = floatingButtons,
        onAddDeadline = viewModel::addDeadline,
        onUpdateDeadline = viewModel::updateDeadline,
        onDeleteDeadline = viewModel::deleteDeadline
    )
}

@Composable
private fun DeadlineListContent(
    uiState: DeadlineListUiState,
    onBack: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onAddDeadline: (DeadlineForm) -> Unit,
    onUpdateDeadline: (id: String, form: DeadlineForm) -> Unit,
    onDeleteDeadline: (id: String) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var editingDeadlineId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingDeadlineId by rememberSaveable { mutableStateOf<String?>(null) }

    val chapterTitles = uiState.chapters.associate { it.id to it.title }
    // Reminders need the notification permission: asked when a deadline with reminders is saved
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = stringResource(R.string.deadline_list_title, uiState.courseName),
                onBack = onBack
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> Unit

                uiState.deadlines.isEmpty() -> EmptyState(
                    message = stringResource(R.string.deadline_list_empty),
                    modifier = Modifier.padding(padding)
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = uiState.deadlines, key = { it.id }) { deadline ->
                        DeadlineCard(
                            deadline = deadline,
                            chapterTitles = deadline.chapterIds.mapNotNull { id -> chapterTitles[id] },
                            today = uiState.today,
                            onEdit = { editingDeadlineId = deadline.id },
                            onDelete = { deletingDeadlineId = deadline.id }
                        )
                    }
                }
            }
            FloatingButtons(
                state = floatingButtons,
                buttons = listOf(
                    FloatingButtonSpec(
                        key = FloatingButtonKey.ADD,
                        iconRes = R.drawable.ic_add,
                        label = stringResource(R.string.deadline_add),
                        onClick = { showAddDialog = true }
                    )
                ),
                modifier = Modifier.padding(padding),
                menuItems = mainMenuItemsFromHere()
            )
        }
    }

    if (showAddDialog) {
        DeadlineDialog(
            title = stringResource(R.string.deadline_add),
            confirmLabel = stringResource(R.string.action_create),
            chapters = uiState.chapters,
            initialDate = uiState.today.plusDays(DEFAULT_DAYS_AHEAD),
            onConfirm = { form ->
                showAddDialog = false
                onAddDeadline(form)
                if (form.reminderDays.isNotEmpty()) requestNotificationPermission()
            },
            onDismiss = { showAddDialog = false }
        )
    }

    uiState.deadlines.firstOrNull { it.id == editingDeadlineId }?.let { deadline ->
        DeadlineDialog(
            title = stringResource(R.string.deadline_edit),
            confirmLabel = stringResource(R.string.action_save),
            chapters = uiState.chapters,
            initialTitle = deadline.title,
            initialDate = deadline.date,
            initialChapterIds = deadline.chapterIds,
            initialReminderDays = deadline.reminderDays,
            onConfirm = { form ->
                editingDeadlineId = null
                onUpdateDeadline(deadline.id, form)
                if (form.reminderDays.isNotEmpty()) requestNotificationPermission()
            },
            onDismiss = { editingDeadlineId = null }
        )
    }

    uiState.deadlines.firstOrNull { it.id == deletingDeadlineId }?.let { deadline ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.deadline_delete_title),
            message = stringResource(R.string.deadline_delete_message, deadline.title),
            onConfirm = {
                deletingDeadlineId = null
                onDeleteDeadline(deadline.id)
            },
            onDismiss = { deletingDeadlineId = null }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeadlineListPreview() {
    val today = LocalDate.of(2027, 1, 10)
    ParCoeurTheme {
        DeadlineListContent(
            uiState = DeadlineListUiState(
                courseName = "Biologie cellulaire",
                deadlines = listOf(
                    Deadline(id = "1", courseId = "c", title = "TP noté", date = today.plusDays(5)),
                    Deadline(id = "2", courseId = "c", title = "Partiel", date = today.plusDays(12))
                ),
                today = today,
                isLoading = false
            ),
            onBack = {},
            floatingButtons = remember { FloatingButtonsState(emptyMap()) },
            onAddDeadline = {},
            onUpdateDeadline = { _, _ -> },
            onDeleteDeadline = {}
        )
    }
}
