package com.mpaitier.parcoeur.features.flashcard.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardReview
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlashcardHistory
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipButton
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipCard
import com.mpaitier.parcoeur.features.flashcard.presentation.components.HiddenText
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardDetailUiState
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardDetailViewModel
import com.mpaitier.parcoeur.features.image.presentation.components.ImageGallery
import com.mpaitier.parcoeur.features.learning.presentation.components.lastPracticeLabel
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonsClearance
import com.mpaitier.parcoeur.shared.components.MainMenuFloatingButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

@Composable
fun FlashcardDetailScreen(
    onBack: () -> Unit,
    onEdit: (chapterId: String) -> Unit,
    onTrain: () -> Unit,
    viewModel: FlashcardDetailViewModel = viewModel(factory = FlashcardDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FlashcardDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEdit = onEdit,
        onTrain = onTrain,
        onDelete = { viewModel.deleteFlashcard(onDeleted = onBack) },
        onSetVisibility = viewModel::setVisibility
    )
}

// A flashcard in full screen, its whole text readable. The answer is blurred
// each time the card is turned: a tap on it shows it, another tap hides it.
@Composable
private fun FlashcardDetailContent(
    uiState: FlashcardDetailUiState,
    onBack: () -> Unit,
    onEdit: (chapterId: String) -> Unit,
    onTrain: () -> Unit,
    onDelete: () -> Unit,
    onSetVisibility: (isPublic: Boolean) -> Unit
) {
    val flashcard = uiState.flashcard
    var flipped by rememberSaveable { mutableStateOf(false) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = stringResource(R.string.flashcard_title),
                onBack = onBack,
                actions = {
                    if (flashcard != null) {
                        IconButton(onClick = { onSetVisibility(!flashcard.isPublic) }) {
                            Icon(
                                painter = painterResource(
                                    if (flashcard.isPublic) R.drawable.ic_lock else R.drawable.ic_public
                                ),
                                contentDescription = stringResource(
                                    if (flashcard.isPublic) {
                                        R.string.visibility_make_private
                                    } else {
                                        R.string.visibility_make_public
                                    }
                                )
                            )
                        }
                        IconButton(onClick = { onEdit(flashcard.chapterId) }) {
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
        }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            flashcard == null -> EmptyState(
                message = stringResource(R.string.flashcard_not_found),
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = FloatingButtonsClearance),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VisibilityLabel(isShared = flashcard.isShared, isPublic = flashcard.isPublic)
                FlipCard(
                    flipped = flipped,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    onClick = { if (flipped) revealed = !revealed },
                    front = {
                        DetailFace(
                            label = stringResource(R.string.flashcard_question),
                            onFlip = {
                                flipped = true
                                revealed = false
                            }
                        ) {
                            MarkdownText(markdown = flashcard.question, style = MaterialTheme.typography.headlineSmall)
                            ImageGallery(images = flashcard.images, modifier = Modifier.padding(top = 16.dp))
                        }
                    },
                    back = {
                        DetailFace(label = stringResource(R.string.flashcard_answer), onFlip = { flipped = false }) {
                            HiddenText(
                                text = flashcard.answer,
                                hidden = !revealed,
                                hint = stringResource(R.string.flashcard_answer_hidden),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                )
                if (flipped) {
                    Text(
                        text = stringResource(
                            if (revealed) R.string.flashcard_answer_hide else R.string.flashcard_answer_reveal
                        ),
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FlashcardHistory(results = flashcard.recentResults)
                Text(
                    text = lastPracticeLabel(flashcard.lastReviewedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onTrain, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.exercise_action_train))
                }
            }
        }
        MainMenuFloatingButton(modifier = Modifier.padding(padding))
    }

    if (showDeleteDialog && flashcard != null) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.flashcard_delete_title),
            message = stringResource(R.string.flashcard_delete_message, markdownToPlainText(flashcard.question)),
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

// One side in full screen: its name, the flip button and the text, scrolled when it is long
@Composable
private fun DetailFace(label: String, onFlip: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, top = 4.dp, end = 4.dp, bottom = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            FlipButton(onClick = onFlip)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(end = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FlashcardDetailPreview() {
    ParCoeurTheme {
        FlashcardDetailContent(
            uiState = FlashcardDetailUiState(
                flashcard = Flashcard(
                    id = "1",
                    chapterId = "c",
                    question = "Quel organite produit l’ATP ?",
                    answer = "La mitochondrie",
                    reviews = listOf(
                        FlashcardReview(FlashcardResult.WRONG, 1L),
                        FlashcardReview(FlashcardResult.RIGHT, 2L)
                    )
                ),
                isLoading = false
            ),
            onBack = {},
            onEdit = {},
            onTrain = {},
            onDelete = {},
            onSetVisibility = {}
        )
    }
}
