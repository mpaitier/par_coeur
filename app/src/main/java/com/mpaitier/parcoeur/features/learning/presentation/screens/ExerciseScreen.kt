package com.mpaitier.parcoeur.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.LevelColors
import com.mpaitier.parcoeur.features.learning.domain.entities.BlankPageResult
import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.ClozeText
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.levelLabel
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ExerciseUiState
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ExerciseViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

private const val PERCENT = 100

// Exercise of the next step of a definition, then its correction
@Composable
fun ExerciseScreen(onBack: () -> Unit, viewModel: ExerciseViewModel = viewModel(factory = ExerciseViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExerciseContent(
        uiState = uiState,
        onBack = onBack,
        onBlankClick = viewModel::selectBlank,
        onChoiceClick = viewModel::placeChoice,
        onAnswerChange = viewModel::setAnswer,
        onBlankPageChange = viewModel::setBlankPageText,
        onCheck = viewModel::check,
        onRetry = viewModel::start
    )
}

@Composable
private fun ExerciseContent(
    uiState: ExerciseUiState,
    onBack: () -> Unit,
    onBlankClick: (Int) -> Unit,
    onChoiceClick: (Int) -> Unit,
    onAnswerChange: (index: Int, text: String) -> Unit,
    onBlankPageChange: (String) -> Unit,
    onCheck: () -> Unit,
    onRetry: () -> Unit
) {
    val exercise = uiState.exercise

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = exercise?.term.orEmpty(), onBack = onBack) }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            exercise == null -> EmptyState(
                message = stringResource(R.string.definition_not_found),
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ExerciseHeader(exercise = exercise)

                if (exercise.kind == ExerciseKind.BLANK_PAGE) {
                    BlankPage(
                        text = uiState.blankPageText,
                        result = uiState.blankPageResult,
                        content = exercise.content,
                        onTextChange = onBlankPageChange
                    )
                } else {
                    // A new attempt starts from empty fields
                    key(uiState.attempt) {
                        ClozeText(
                            parts = exercise.parts,
                            kind = exercise.kind,
                            answers = uiState.answers,
                            placedWords = uiState.placedChoices.mapValues { (_, choice) -> exercise.choices[choice] },
                            selectedBlank = uiState.selectedBlank,
                            correctBlanks = uiState.correctBlanks,
                            onBlankClick = onBlankClick,
                            onAnswerChange = onAnswerChange
                        )
                    }
                    if (exercise.kind == ExerciseKind.PLACE_WORDS && !uiState.isChecked) {
                        WordChoices(
                            choices = exercise.choices,
                            usedChoices = uiState.placedChoices.values.toSet(),
                            onChoiceClick = onChoiceClick
                        )
                    }
                }

                if (uiState.isChecked) {
                    ExerciseResult(
                        passed = uiState.isPassed,
                        targetLevel = exercise.targetLevel,
                        onRetry = onRetry,
                        onFinish = onBack
                    )
                } else {
                    Button(onClick = onCheck, enabled = uiState.canCheck, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.exercise_check))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseHeader(exercise: Exercise) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = levelLabel(exercise.targetLevel),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stringResource(instructionRes(exercise.kind)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun instructionRes(kind: ExerciseKind): Int = when (kind) {
    ExerciseKind.PLACE_WORDS -> R.string.exercise_instruction_place_words
    ExerciseKind.FIRST_LETTER -> R.string.exercise_instruction_first_letter
    ExerciseKind.EMPTY_BLANKS -> R.string.exercise_instruction_empty_blanks
    ExerciseKind.BLANK_PAGE -> R.string.exercise_instruction_blank_page
}

// Level 1: the words to place. A placed word stays visible but can no longer be used.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordChoices(choices: List<String>, usedChoices: Set<Int>, onChoiceClick: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEachIndexed { index, word ->
            SuggestionChip(
                onClick = { onChoiceClick(index) },
                label = { Text(text = word) },
                enabled = index !in usedChoices
            )
        }
    }
}

// Level 4: the definition written from memory, then the important words found or missed
@Composable
private fun BlankPage(text: String, result: BlankPageResult?, content: String, onTextChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = result == null,
        label = { Text(text = stringResource(R.string.exercise_blank_page_label)) },
        minLines = 6
    )
    if (result != null) {
        Text(
            text = stringResource(
                R.string.exercise_blank_page_score,
                result.foundWords.size,
                result.foundWords.size + result.missingWords.size,
                (result.score * PERCENT).toInt()
            ),
            style = MaterialTheme.typography.titleSmall
        )
        if (result.missingWords.isNotEmpty()) {
            Text(
                text = stringResource(R.string.exercise_blank_page_missing, result.missingWords.joinToString(", ")),
                style = MaterialTheme.typography.bodyMedium,
                color = LevelColors.first()
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.exercise_blank_page_answer),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = content, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun ExerciseResult(passed: Boolean, targetLevel: LearningLevel, onRetry: () -> Unit, onFinish: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(if (passed) R.string.exercise_passed else R.string.exercise_failed),
                style = MaterialTheme.typography.titleMedium,
                color = if (passed) LevelColors.last() else LevelColors.first()
            )
            if (passed) {
                LevelTimeline(level = targetLevel)
                Text(text = levelLabel(targetLevel), style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!passed) {
                    OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.exercise_retry))
                    }
                }
                Button(onClick = onFinish, modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.exercise_finish))
                }
            }
        }
    }
}
