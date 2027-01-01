package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionFields
import com.mpaitier.parcoeur.features.definition.presentation.components.HiddenDefinition
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionDetailUiState
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionDetailViewModel
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.presentation.components.ImageEditorSection
import com.mpaitier.parcoeur.features.image.presentation.components.ImageGallery
import com.mpaitier.parcoeur.features.image.presentation.components.ImageInputListSaver
import com.mpaitier.parcoeur.features.image.presentation.components.imageErrorMessage
import com.mpaitier.parcoeur.features.image.presentation.components.toImageInputs
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.exerciseActionRes
import com.mpaitier.parcoeur.features.learning.presentation.components.lastPracticeLabel
import com.mpaitier.parcoeur.features.learning.presentation.components.levelLabel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.ConfirmResetDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.VisibilityLabel

@Composable
fun DefinitionDetailScreen(
    startEditing: Boolean,
    onBack: () -> Unit,
    onExercise: () -> Unit,
    viewModel: DefinitionDetailViewModel = viewModel(factory = DefinitionDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DefinitionDetailContent(
        uiState = uiState,
        startEditing = startEditing,
        onBack = onBack,
        onExercise = onExercise,
        onUpdate = viewModel::updateDefinition,
        onDelete = { viewModel.deleteDefinition(onDeleted = onBack) },
        onReset = viewModel::resetLearning,
        onSetVisibility = viewModel::setVisibility
    )
}

@Composable
private fun DefinitionDetailContent(
    uiState: DefinitionDetailUiState,
    startEditing: Boolean,
    onBack: () -> Unit,
    onExercise: () -> Unit,
    onUpdate: (term: String, content: String, images: List<ImageInput>, onDone: (ImageError?) -> Unit) -> Unit,
    onDelete: () -> Unit,
    onReset: () -> Unit,
    onSetVisibility: (isPublic: Boolean) -> Unit
) {
    val definition = uiState.definition
    // Blurred each time the screen opens: the user tries to remember it first
    var revealed by rememberSaveable { mutableStateOf(false) }
    // Edit mode stays on this screen: the learning part is hidden and the fields replace the text
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var editedTerm by rememberSaveable { mutableStateOf("") }
    var editedContent by rememberSaveable { mutableStateOf("") }
    var editedImages by rememberSaveable(stateSaver = ImageInputListSaver) { mutableStateOf(emptyList<ImageInput>()) }
    // Not saved: a save interrupted by the system must not leave the button disabled
    var isSaving by remember { mutableStateOf(false) }
    var saveError by rememberSaveable { mutableStateOf<ImageError?>(null) }
    val startEdit = { current: Definition ->
        editedTerm = current.term
        editedContent = current.content
        editedImages = current.images.toImageInputs()
        saveError = null
        isEditing = true
    }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    // Opened with "Modifier": edit mode starts once the definition is loaded, only once
    var startEditingHandled by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(definition) {
        if (startEditing && !startEditingHandled && definition != null) {
            startEdit(definition)
            startEditingHandled = true
        }
    }

    // Back leaves the edit mode without saving (not while the images are sent)
    BackHandler(enabled = isEditing) { if (!isSaving) isEditing = false }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = if (isEditing) stringResource(R.string.definition_edit) else definition?.term.orEmpty(),
                onBack = if (isEditing) ({ if (!isSaving) isEditing = false }) else onBack,
                actions = {
                    if (definition != null && !isEditing) {
                        IconButton(onClick = { onSetVisibility(!definition.isPublic) }) {
                            Icon(
                                painter = painterResource(
                                    if (definition.isPublic) R.drawable.ic_lock else R.drawable.ic_public
                                ),
                                contentDescription = stringResource(
                                    if (definition.isPublic) {
                                        R.string.visibility_make_private
                                    } else {
                                        R.string.visibility_make_public
                                    }
                                )
                            )
                        }
                        IconButton(onClick = { startEdit(definition) }) {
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
        },
        bottomBar = {
            if (isEditing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    saveError?.let {
                        Text(
                            text = imageErrorMessage(it),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                            isSaving = true
                            saveError = null
                            onUpdate(editedTerm.trim(), editedContent.trim(), editedImages) { error ->
                                saveError = error
                                if (error == null) isEditing = false
                                isSaving = false
                            }
                        },
                        enabled = !isSaving && editedTerm.isNotBlank() && editedContent.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val sending = isSaving && editedImages.any { it is ImageInput.Device }
                        Text(text = stringResource(if (sending) R.string.image_saving else R.string.action_save))
                    }
                }
            }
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
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isEditing) {
                    DefinitionFields(
                        term = editedTerm,
                        onTermChange = { editedTerm = it },
                        content = editedContent,
                        onContentChange = { editedContent = it }
                    )
                    ImageEditorSection(
                        images = editedImages,
                        onImagesChange = {
                            editedImages = it
                            saveError = null
                        },
                        quota = uiState.imageQuota,
                        original = definition.images,
                        enabled = !isSaving
                    )
                } else {
                    VisibilityLabel(isShared = definition.isShared, isPublic = definition.isPublic)
                    HiddenDefinition(
                        content = definition.content,
                        revealed = revealed,
                        onToggle = { revealed = !revealed }
                    )
                    ImageGallery(images = definition.images)
                    LevelTimeline(level = definition.level)
                    Text(text = levelLabel(definition.level), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = lastPracticeLabel(definition.lastPracticedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(onClick = onExercise, modifier = Modifier.weight(1f)) {
                            Text(text = stringResource(exerciseActionRes(definition.level)))
                        }
                        if (definition.hasProgress) {
                            OutlinedIconButton(onClick = { showResetDialog = true }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_replay),
                                    contentDescription = stringResource(R.string.definition_reset)
                                )
                            }
                        }
                    }
                }
            }
        }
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

    if (showResetDialog && definition != null) {
        ConfirmResetDialog(
            title = stringResource(R.string.definition_reset_title),
            message = stringResource(R.string.definition_reset_message, definition.term),
            onConfirm = {
                showResetDialog = false
                onReset()
            },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DefinitionDetailPreview() {
    ParCoeurTheme {
        DefinitionDetailContent(
            startEditing = false,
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
            onUpdate = { _, _, _, _ -> },
            onDelete = {},
            onReset = {},
            onSetVisibility = {}
        )
    }
}
