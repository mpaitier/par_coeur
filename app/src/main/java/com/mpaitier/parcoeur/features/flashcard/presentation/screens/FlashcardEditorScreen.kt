package com.mpaitier.parcoeur.features.flashcard.presentation.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.haptics.rememberErrorVibration
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlashcardHistory
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipButton
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipCard
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardEditorUiState
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardEditorViewModel
import com.mpaitier.parcoeur.features.image.domain.entities.ImageError
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.presentation.components.ImageEditorSection
import com.mpaitier.parcoeur.features.image.presentation.components.ImageInputListSaver
import com.mpaitier.parcoeur.features.image.presentation.components.imageErrorMessage
import com.mpaitier.parcoeur.features.image.presentation.components.toImageInputs
import com.mpaitier.parcoeur.shared.components.FloatingButtonsClearance
import com.mpaitier.parcoeur.shared.components.MainMenuFloatingButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownTextField

private const val PREVIEW_ALPHA = 0.5f
private const val DISABLED_CONTAINER_ALPHA = 0.12f
private const val DISABLED_CONTENT_ALPHA = 0.38f
private const val SHAKE_DURATION_MS = 400
private val CARD_HEIGHT = 320.dp

@Composable
fun FlashcardEditorScreen(
    onBack: () -> Unit,
    viewModel: FlashcardEditorViewModel = viewModel(factory = FlashcardEditorViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FlashcardEditorContent(uiState = uiState, onBack = onBack, onSave = viewModel::save)
}

// What is missing when the user taps "Enregistrer"
private enum class MissingField {
    QUESTION,
    ANSWER
}

// The question on one side of the card, the answer on the other: the flip
// button turns it. "Enregistrer" looks disabled until both are written, but
// a tap says what is missing; a missing answer also shakes the card, makes
// the phone vibrate and lights up the flip button. The images of the question
// are chosen under the card.
// onSave saves the flashcard, then calls its last parameter with null once it
// is saved, or with what went wrong with the images.
@Composable
private fun FlashcardEditorContent(
    uiState: FlashcardEditorUiState,
    onBack: () -> Unit,
    onSave: (question: String, answer: String, images: List<ImageInput>, onDone: (ImageError?) -> Unit) -> Unit
) {
    var question by rememberSaveable { mutableStateOf("") }
    var answer by rememberSaveable { mutableStateOf("") }
    var images by rememberSaveable(stateSaver = ImageInputListSaver) { mutableStateOf(emptyList<ImageInput>()) }
    var saveError by rememberSaveable { mutableStateOf<ImageError?>(null) }
    var flipped by rememberSaveable { mutableStateOf(false) }
    var missing by rememberSaveable { mutableStateOf<MissingField?>(null) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    // With "add another", saving empties the card instead of leaving the screen
    var addAnother by rememberSaveable { mutableStateOf(false) }
    var lastAdded by rememberSaveable { mutableStateOf<String?>(null) }
    // The flashcard being edited fills the card once, when it is loaded
    var filled by rememberSaveable { mutableStateOf(false) }
    // Each missing answer adds one, which starts the shake again
    var shakes by rememberSaveable { mutableIntStateOf(0) }
    val vibrate = rememberErrorVibration(uiState.vibrationsEnabled)
    val shake = remember { Animatable(0f) }

    LaunchedEffect(uiState.original) {
        val original = uiState.original
        if (original != null && !filled) {
            question = original.question
            answer = original.answer
            images = original.images.toImageInputs()
            filled = true
        }
    }
    LaunchedEffect(shakes) {
        if (shakes > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = SHAKE_DURATION_MS
                    -16f at 50
                    16f at 110
                    -12f at 170
                    12f at 230
                    -6f at 300
                }
            )
        }
    }

    val complete = question.isNotBlank() && answer.isNotBlank()

    fun save() {
        when {
            question.isBlank() -> {
                missing = MissingField.QUESTION
            }

            answer.isBlank() -> {
                missing = MissingField.ANSWER
                shakes += 1
                vibrate()
            }

            else -> {
                val savedQuestion = question.trim()
                isSaving = true
                saveError = null
                onSave(savedQuestion, answer.trim(), images) { error ->
                    when {
                        error != null -> {
                            saveError = error
                            isSaving = false
                        }

                        addAnother && !uiState.isEditing -> {
                            lastAdded = savedQuestion
                            question = ""
                            answer = ""
                            images = emptyList()
                            flipped = false
                            missing = null
                            isSaving = false
                        }

                        else -> onBack()
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = stringResource(if (uiState.isEditing) R.string.flashcard_edit else R.string.flashcard_add),
                onBack = onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!uiState.isEditing) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(value = addAnother, role = Role.Switch, onValueChange = { addAnother = it }),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.flashcard_add_another),
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Switch(checked = addAnother, onCheckedChange = null)
                    }
                }
                missing?.let { field ->
                    Text(
                        text = stringResource(missingMessage(field, flipped)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                saveError?.let {
                    Text(
                        text = imageErrorMessage(it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = { save() },
                    enabled = !isSaving && !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (complete) {
                        ButtonDefaults.buttonColors()
                    } else {
                        // Looks disabled but still answers, to say what is missing
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTAINER_ALPHA),
                            contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_CONTENT_ALPHA)
                        )
                    }
                ) {
                    val sending = isSaving && images.any { it is ImageInput.Device }
                    Text(text = stringResource(if (sending) R.string.image_saving else R.string.action_save))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = FloatingButtonsClearance),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            lastAdded?.let {
                Text(
                    text = stringResource(R.string.flashcard_added, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // The flip button lights up when what is missing is on the other side
            val highlightFlip = when (missing) {
                MissingField.QUESTION -> flipped
                MissingField.ANSWER -> !flipped
                null -> false
            }
            FlipCard(
                flipped = flipped,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CARD_HEIGHT)
                    .offset { IntOffset(shake.value.dp.roundToPx(), 0) },
                front = {
                    EditorFace(
                        label = stringResource(R.string.flashcard_question),
                        value = question,
                        onValueChange = {
                            question = it
                            if (missing == MissingField.QUESTION) missing = null
                        },
                        onFlip = { flipped = true },
                        highlightFlip = highlightFlip
                    )
                },
                back = {
                    EditorFace(
                        label = stringResource(R.string.flashcard_answer),
                        value = answer,
                        onValueChange = {
                            answer = it
                            if (missing == MissingField.ANSWER) missing = null
                        },
                        onFlip = { flipped = false },
                        highlightFlip = highlightFlip,
                        isMarkdown = true
                    )
                }
            )
            ImageEditorSection(
                images = images,
                onImagesChange = {
                    images = it
                    saveError = null
                },
                uploadedCount = uiState.uploadedImageCount,
                original = uiState.original?.images.orEmpty(),
                title = stringResource(R.string.image_section_question),
                enabled = !isSaving
            )
            if (!uiState.isEditing) {
                // How the new flashcard will start, faded
                Column(modifier = Modifier.alpha(PREVIEW_ALPHA), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlashcardHistory(results = emptyList())
                    Text(
                        text = stringResource(R.string.flashcard_never_reviewed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        MainMenuFloatingButton(modifier = Modifier.padding(padding))
    }
}

private fun missingMessage(field: MissingField, flipped: Boolean): Int = when {
    field == MissingField.QUESTION -> R.string.flashcard_missing_question
    flipped -> R.string.flashcard_missing_answer
    else -> R.string.flashcard_missing_answer_flip
}

// One side of the card being written: its name, the flip button and a field filling the rest.
// The answer is written in Markdown, with its toolbar.
@Composable
private fun EditorFace(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onFlip: () -> Unit,
    highlightFlip: Boolean,
    isMarkdown: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            FlipButton(onClick = onFlip, highlighted = highlightFlip)
        }
        val fieldModifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(end = 12.dp)
        if (isMarkdown) {
            MarkdownTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                placeholder = stringResource(R.string.flashcard_placeholder),
                framed = false,
                fillHeight = true
            )
        } else {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = fieldModifier,
                placeholder = { Text(text = stringResource(R.string.flashcard_placeholder)) },
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FlashcardEditorPreview() {
    ParCoeurTheme {
        FlashcardEditorContent(
            uiState = FlashcardEditorUiState(isLoading = false),
            onBack = {},
            onSave = { _, _, _, _ -> }
        )
    }
}
