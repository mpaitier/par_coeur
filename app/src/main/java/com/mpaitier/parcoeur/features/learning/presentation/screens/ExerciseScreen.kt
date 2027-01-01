package com.mpaitier.parcoeur.features.learning.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.LevelColors
import com.mpaitier.parcoeur.features.image.presentation.components.ImageGallery
import com.mpaitier.parcoeur.features.learning.domain.entities.BlankPageResult
import com.mpaitier.parcoeur.features.learning.domain.entities.DiffKind
import com.mpaitier.parcoeur.features.learning.domain.entities.DiffSegment
import com.mpaitier.parcoeur.features.learning.domain.entities.Exercise
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.ClozeText
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.levelLabel
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ExerciseOutcome
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ExerciseUiState
import com.mpaitier.parcoeur.features.learning.presentation.viewmodels.ExerciseViewModel
import com.mpaitier.parcoeur.features.network.presentation.components.OfflineResultsNote
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TwoFieldsDialog
import com.mpaitier.parcoeur.shared.components.confetti.ConfettiExplosion
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

// Exercise of the next step of a definition, then its correction. The pencil
// of the correction fixes the definition, then comes back to the correction.
@Composable
fun ExerciseScreen(onBack: () -> Unit, viewModel: ExerciseViewModel = viewModel(factory = ExerciseViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val showConfetti by viewModel.showConfetti.collectAsStateWithLifecycle()

    Box {
        ExerciseContent(
            uiState = uiState,
            isOnline = isOnline,
            onBack = onBack,
            onBlankClick = viewModel::selectBlank,
            onChoiceClick = viewModel::placeChoice,
            onAnswerChange = viewModel::setAnswer,
            onBlankPageChange = viewModel::setBlankPageText,
            onCheck = viewModel::check,
            onJudgeBlankPage = viewModel::judgeBlankPage,
            onJudgeBlanks = viewModel::judgeBlanks,
            onRetry = viewModel::start,
            onNext = viewModel::next,
            onRecap = viewModel::showRecap,
            onEditDefinition = viewModel::editDefinition
        )
        if (showConfetti) ConfettiExplosion(onEnd = viewModel::endConfetti)
    }
}

@Composable
private fun ExerciseContent(
    uiState: ExerciseUiState,
    isOnline: Boolean,
    onBack: () -> Unit,
    onBlankClick: (Int) -> Unit,
    onChoiceClick: (Int) -> Unit,
    onAnswerChange: (index: Int, text: String) -> Unit,
    onBlankPageChange: (String) -> Unit,
    onCheck: () -> Unit,
    onJudgeBlankPage: (accepted: Boolean) -> Unit,
    onJudgeBlanks: (accepted: Boolean) -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    onRecap: () -> Unit,
    onEditDefinition: (term: String, content: String) -> Unit
) {
    val exercise = uiState.exercise
    if (uiState.showRecap) {
        SeriesRecap(outcomes = uiState.outcomes, offline = !isOnline, onFinish = onBack)
        return
    }
    var isEditing by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = exercise?.term.orEmpty(),
                onBack = onBack,
                actions = {
                    // During the correction: fix the definition if it holds a mistake
                    if (exercise != null && uiState.isChecked) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = stringResource(R.string.definition_edit)
                            )
                        }
                    }
                }
            )
        }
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
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.total > 1) {
                    Text(
                        text = stringResource(R.string.exercise_series_position, uiState.position, uiState.total),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ExerciseHeader(exercise = exercise)
                ImageGallery(images = exercise.images)

                if (exercise.kind == ExerciseKind.BLANK_PAGE) {
                    BlankPage(
                        text = uiState.blankPageText,
                        result = uiState.blankPageResult,
                        content = exercise.content,
                        onTextChange = onBlankPageChange
                    )
                    val result = uiState.blankPageResult
                    if (result != null && !result.isExact && !uiState.isDecided) {
                        BlankPageJudgement(onJudge = onJudgeBlankPage)
                    }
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
                            givenAnswers = uiState.givenAnswers,
                            onBlankClick = onBlankClick,
                            onAnswerChange = onAnswerChange
                        )
                    }
                    if (uiState.awaitsBlanksVerdict) {
                        BlanksJudgement(
                            wrongCount = uiState.wrongBlanks.size,
                            onJudge = onJudgeBlanks,
                            onRetry = onRetry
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

                if (uiState.isDecided) {
                    ExerciseResult(
                        passed = uiState.isPassed,
                        targetLevel = exercise.targetLevel,
                        onRetry = onRetry,
                        onFinish = onBack,
                        // The level was saved: a new exercise starts at the next step
                        onContinue = onRetry,
                        onNext = onNext.takeIf { uiState.hasNext },
                        onRecap = onRecap.takeIf { uiState.canShowRecap }
                    )
                } else if (!uiState.isChecked) {
                    Button(onClick = onCheck, enabled = uiState.canCheck, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.exercise_check))
                    }
                }
            }
        }
    }

    if (isEditing && exercise != null) {
        TwoFieldsDialog(
            title = stringResource(R.string.definition_edit),
            firstLabel = stringResource(R.string.definition_term_label),
            initialFirst = exercise.term,
            secondLabel = stringResource(R.string.definition_content_label),
            initialSecond = exercise.content,
            secondIsMarkdown = true,
            onConfirm = { term, content ->
                isEditing = false
                onEditDefinition(term, content)
            },
            onDismiss = { isEditing = false }
        )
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

// Level 4: the definition written from memory, then compared character by character:
// forgotten characters are underlined in red, extra ones struck through in red
@Composable
private fun BlankPage(text: String, result: BlankPageResult?, content: String, onTextChange: (String) -> Unit) {
    if (result == null) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.exercise_blank_page_label)) },
            minLines = 6
        )
        return
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (result.isExact) {
                    stringResource(R.string.exercise_blank_page_exact)
                } else {
                    stringResource(R.string.exercise_blank_page_errors, result.errorCount)
                },
                style = MaterialTheme.typography.titleSmall,
                color = if (result.isExact) LevelColors.last() else LevelColors.first()
            )
            Text(text = diffText(result.segments), style = MaterialTheme.typography.bodyLarge)
            if (!result.isExact) {
                Text(
                    text = stringResource(R.string.exercise_blank_page_legend),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    if (!result.isExact) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.exercise_blank_page_answer),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MarkdownText(markdown = content, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private const val MISSING_BACKGROUND_ALPHA = 0.15f

private fun diffText(segments: List<DiffSegment>): AnnotatedString {
    val errorColor = LevelColors.first()
    return buildAnnotatedString {
        segments.forEach { segment ->
            val style = when (segment.kind) {
                DiffKind.SAME -> null

                DiffKind.MISSING -> SpanStyle(
                    color = errorColor,
                    background = errorColor.copy(alpha = MISSING_BACKGROUND_ALPHA),
                    textDecoration = TextDecoration.Underline
                )

                DiffKind.EXTRA -> SpanStyle(color = errorColor, textDecoration = TextDecoration.LineThrough)
            }
            if (style == null) append(segment.text) else withStyle(style) { append(segment.text) }
        }
    }
}

// The copy is not exact: the user decides whether the errors invalidate the learning
@Composable
private fun BlankPageJudgement(onJudge: (accepted: Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.exercise_blank_page_judge), style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { onJudge(false) }, modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.exercise_blank_page_reject))
            }
            Button(onClick = { onJudge(true) }, modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.exercise_blank_page_accept))
            }
        }
    }
}

// Some typed answers do not match: the user counts them as wrong (cross) or as
// right if they are only typos (check), or tries again without recording anything
@Composable
private fun BlanksJudgement(wrongCount: Int, onJudge: (accepted: Boolean) -> Unit, onRetry: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = pluralStringResource(R.plurals.exercise_blanks_errors, wrongCount, wrongCount),
                style = MaterialTheme.typography.titleSmall,
                color = LevelColors.first()
            )
            Text(
                text = stringResource(R.string.exercise_blanks_judge),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onJudge(false) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LevelColors.first())
                ) {
                    Text(text = stringResource(R.string.exercise_blanks_wrong))
                }
                OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                    Text(text = stringResource(R.string.exercise_retry))
                }
                OutlinedButton(
                    onClick = { onJudge(true) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LevelColors.last())
                ) {
                    Text(text = stringResource(R.string.exercise_blanks_right))
                }
            }
        }
    }
}

// Buttons after the result:
// - failed: try again, then finish (or the next definition in a series)
// - passed in a series: the next definition
// - passed alone: finish, or go on with the next level of the same definition
// onNext is set in a series that is not over.
@Composable
private fun ExerciseResult(
    passed: Boolean,
    targetLevel: LearningLevel,
    onRetry: () -> Unit,
    onFinish: () -> Unit,
    onContinue: () -> Unit,
    onNext: (() -> Unit)?,
    onRecap: (() -> Unit)?
) {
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
            if (onRecap != null) {
                // End of a series: finish or look back at every result
                if (!passed) {
                    OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.exercise_retry))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.exercise_finish))
                    }
                    Button(onClick = onRecap, modifier = Modifier.weight(1f)) {
                        Text(text = stringResource(R.string.exercise_recap))
                    }
                }
            } else {
                val finishLabel = stringResource(
                    if (onNext != null) R.string.exercise_next else R.string.exercise_finish
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    when {
                        !passed -> {
                            OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                                Text(text = stringResource(R.string.exercise_retry))
                            }
                            Button(onClick = onNext ?: onFinish, modifier = Modifier.weight(1f)) {
                                Text(text = finishLabel)
                            }
                        }

                        onNext != null -> Button(onClick = onNext, modifier = Modifier.weight(1f)) {
                            Text(text = finishLabel)
                        }

                        else -> {
                            OutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                                Text(text = stringResource(R.string.exercise_finish))
                            }
                            Button(onClick = onContinue, modifier = Modifier.weight(1f)) {
                                Text(text = stringResource(R.string.exercise_continue))
                            }
                        }
                    }
                }
                if (onNext != null) {
                    TextButton(onClick = onFinish, modifier = Modifier.align(Alignment.End)) {
                        Text(text = stringResource(R.string.exercise_stop_series))
                    }
                }
            }
        }
    }
}

// Every definition of the series, one card under the other, with its result
// and the level it reached
@Composable
private fun SeriesRecap(outcomes: List<ExerciseOutcome>, offline: Boolean, onFinish: () -> Unit) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.exercise_recap_title), onBack = onFinish) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (offline) {
                item(key = "offline") { OfflineResultsNote() }
            }
            item(key = "score") {
                Text(
                    text = stringResource(
                        R.string.exercise_recap_score,
                        outcomes.count { it.passed },
                        outcomes.size
                    ),
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(items = outcomes, key = { it.position }) { outcome ->
                OutcomeCard(outcome = outcome)
            }
            item(key = "finish") {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(text = stringResource(R.string.exercise_finish))
                }
            }
        }
    }
}

@Composable
private fun OutcomeCard(outcome: ExerciseOutcome) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = outcome.term,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        if (outcome.passed) R.string.exercise_recap_passed else R.string.exercise_recap_failed
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (outcome.passed) LevelColors.last() else LevelColors.first()
                )
            }
            LevelTimeline(level = outcome.level)
            Text(
                text = levelLabel(outcome.level),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
