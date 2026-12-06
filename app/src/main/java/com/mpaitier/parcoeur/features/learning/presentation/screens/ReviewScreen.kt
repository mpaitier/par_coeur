package com.mpaitier.parcoeur.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ReviewUiState
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ReviewViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Flashcards: the term is shown, the user tries to remember the definition,
// reveals it, then says whether they knew it.
@Composable
fun ReviewScreen(onBack: () -> Unit, viewModel: ReviewViewModel = viewModel(factory = ReviewViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReviewContent(
        uiState = uiState,
        onBack = onBack,
        onShowAnswer = viewModel::showAnswer,
        onAnswer = viewModel::answer
    )
}

@Composable
private fun ReviewContent(
    uiState: ReviewUiState,
    onBack: () -> Unit,
    onShowAnswer: () -> Unit,
    onAnswer: (known: Boolean) -> Unit
) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = uiState.chapterTitle, onBack = onBack) }
    ) { padding ->
        val card = uiState.currentCard
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)

        when {
            uiState.isLoading -> Unit

            uiState.cards.isEmpty() -> EmptyState(
                message = stringResource(R.string.review_empty),
                modifier = Modifier.padding(padding)
            )

            uiState.isFinished || card == null -> ReviewSummary(
                knownCount = uiState.knownCount,
                forgottenCount = uiState.forgottenCount,
                onFinish = onBack,
                modifier = contentModifier
            )

            else -> ReviewCard(
                card = card,
                position = uiState.currentIndex + 1,
                total = uiState.cards.size,
                isAnswerVisible = uiState.isAnswerVisible,
                onShowAnswer = onShowAnswer,
                onAnswer = onAnswer,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun ReviewCard(
    card: Definition,
    position: Int,
    total: Int,
    isAnswerVisible: Boolean,
    onShowAnswer: () -> Unit,
    onAnswer: (known: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = stringResource(R.string.review_progress, position, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { (position - 1).toFloat() / total },
            modifier = Modifier.fillMaxWidth()
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.term,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                if (isAnswerVisible) {
                    HorizontalDivider()
                    Text(
                        text = card.content,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (isAnswerVisible) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onAnswer(false) }, modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.review_forgotten))
                }
                Button(onClick = { onAnswer(true) }, modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.review_known))
                }
            }
        } else {
            Button(onClick = onShowAnswer, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.review_show_answer))
            }
        }
    }
}

@Composable
private fun ReviewSummary(knownCount: Int, forgottenCount: Int, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = stringResource(R.string.review_finished), style = MaterialTheme.typography.headlineSmall)
        Text(text = stringResource(R.string.review_known_count, knownCount), style = MaterialTheme.typography.bodyLarge)
        Text(
            text = stringResource(R.string.review_forgotten_count, forgottenCount),
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = onFinish) {
            Text(text = stringResource(R.string.review_done))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewPreview() {
    ParCoeurTheme {
        ReviewContent(
            uiState = ReviewUiState(
                isLoading = false,
                chapterTitle = "La cellule",
                cards = listOf(
                    Definition(
                        id = "1",
                        chapterId = "c",
                        term = "Mitochondrie",
                        content = "Organite qui produit l’essentiel de l’énergie de la cellule.",
                        level = LearningLevel.NOT_STARTED
                    )
                ),
                isAnswerVisible = true
            ),
            onBack = {},
            onShowAnswer = {},
            onAnswer = {}
        )
    }
}
