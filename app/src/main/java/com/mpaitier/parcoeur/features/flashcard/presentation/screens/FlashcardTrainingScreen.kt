package com.mpaitier.parcoeur.features.flashcard.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipCard
import com.mpaitier.parcoeur.features.flashcard.presentation.components.ResultBadge
import com.mpaitier.parcoeur.features.flashcard.presentation.components.resultColor
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardOutcome
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardTrainingUiState
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardTrainingViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TwoFieldsDialog
import kotlin.math.roundToInt
import kotlin.random.Random

private val CARD_HEIGHT = 260.dp
private val CARD_CORNER = 16.dp
private const val EXIT_DURATION_MS = 350
private const val EXIT_DISTANCE = 1.2f
private const val ARRIVAL_DAMPING = 0.75f

// Largest tilt of the axis the card turns around, either way
private const val MAX_FLIP_TILT = 60

// Layers of the glow around a checked card
private const val GLOW_LAYERS = 10
private const val GLOW_LAYER_ALPHA = 0.06f
private val GLOW_SPREAD = 20.dp

@Composable
fun FlashcardTrainingScreen(
    onBack: () -> Unit,
    viewModel: FlashcardTrainingViewModel = viewModel(factory = FlashcardTrainingViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.showRecap) {
        TrainingRecap(outcomes = uiState.outcomes, onRetryMissed = viewModel::retryMissed, onFinish = onBack)
    } else {
        FlashcardTrainingContent(
            uiState = uiState,
            onBack = onBack,
            onAnswerChange = viewModel::setAnswer,
            onValidate = viewModel::validate,
            onJudge = viewModel::judge,
            onCardGone = viewModel::next,
            onEditFlashcard = viewModel::editFlashcard
        )
    }
}

// The card comes down from the top with its question. Once the answer is
// validated it turns over: a green glow when the answer is exactly right, a
// red one otherwise, and the user says how well they knew it. The card then
// leaves on the side of the button pressed: left for wrong, down for almost,
// right for right.
@Composable
private fun FlashcardTrainingContent(
    uiState: FlashcardTrainingUiState,
    onBack: () -> Unit,
    onAnswerChange: (String) -> Unit,
    onValidate: () -> Unit,
    onJudge: (FlashcardResult) -> Unit,
    onCardGone: () -> Unit,
    onEditFlashcard: (question: String, answer: String) -> Unit
) {
    val flashcard = uiState.flashcard
    val focusManager = LocalFocusManager.current
    var isEditing by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = stringResource(R.string.flashcard_training_title),
                onBack = onBack,
                actions = {
                    // During the correction: fix the flashcard if it holds a mistake
                    if (flashcard != null && uiState.isChecked && uiState.leaving == null) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = stringResource(R.string.flashcard_edit)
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

            else -> BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                val areaWidth = constraints.maxWidth.toFloat()
                val areaHeight = constraints.maxHeight.toFloat()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (uiState.total > 1) {
                        Text(
                            text = stringResource(
                                R.string.flashcard_training_position,
                                uiState.position,
                                uiState.total
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // A new composition per card: it starts on its question side
                    key(uiState.cardKey) {
                        TrainingCard(
                            uiState = uiState,
                            flashcard = flashcard,
                            areaWidth = areaWidth,
                            areaHeight = areaHeight,
                            onCardGone = onCardGone
                        )
                    }
                    OutlinedTextField(
                        value = uiState.answer,
                        onValueChange = onAnswerChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.flashcard_my_answer)) },
                        readOnly = uiState.isChecked,
                        minLines = 3
                    )
                    TrainingActions(
                        uiState = uiState,
                        onValidate = {
                            focusManager.clearFocus()
                            onValidate()
                        },
                        onJudge = onJudge
                    )
                }
            }
        }
    }

    if (isEditing && flashcard != null) {
        TwoFieldsDialog(
            title = stringResource(R.string.flashcard_edit),
            firstLabel = stringResource(R.string.flashcard_question),
            initialFirst = flashcard.question,
            secondLabel = stringResource(R.string.flashcard_answer),
            initialSecond = flashcard.answer,
            onConfirm = { question, answer ->
                isEditing = false
                onEditFlashcard(question, answer)
            },
            onDismiss = { isEditing = false }
        )
    }
}

@Composable
private fun TrainingCard(
    uiState: FlashcardTrainingUiState,
    flashcard: Flashcard,
    areaWidth: Float,
    areaHeight: Float,
    onCardGone: () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(-areaHeight) }
    val currentOnCardGone by rememberUpdatedState(onCardGone)
    // Each card turns around its own random axis, from a random side
    val flipTilt = remember { Random.nextInt(-MAX_FLIP_TILT, MAX_FLIP_TILT + 1).toFloat() }
    val flipDirection = remember { if (Random.nextBoolean()) 1f else -1f }
    // Green for an exact answer, red for anything else
    val glowColor = if (uiState.isExact) resultColor(FlashcardResult.RIGHT) else resultColor(FlashcardResult.WRONG)
    val glow by animateFloatAsState(targetValue = if (uiState.isChecked) 1f else 0f, label = "glow")

    LaunchedEffect(Unit) {
        offsetY.animateTo(0f, spring(dampingRatio = ARRIVAL_DAMPING, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(uiState.leaving) {
        when (uiState.leaving) {
            null -> return@LaunchedEffect
            FlashcardResult.WRONG -> offsetX.animateTo(-areaWidth * EXIT_DISTANCE, tween(EXIT_DURATION_MS))
            FlashcardResult.ALMOST -> offsetY.animateTo(areaHeight * EXIT_DISTANCE, tween(EXIT_DURATION_MS))
            FlashcardResult.RIGHT -> offsetX.animateTo(areaWidth * EXIT_DISTANCE, tween(EXIT_DURATION_MS))
        }
        currentOnCardGone()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CARD_HEIGHT)
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .drawBehind {
                if (glow > 0f) {
                    val spread = GLOW_SPREAD.toPx()
                    val corner = CARD_CORNER.toPx()
                    // Layers growing around the card, a bit lower: the glow seems to come from under it
                    for (layer in 1..GLOW_LAYERS) {
                        val grow = spread * layer / GLOW_LAYERS
                        drawRoundRect(
                            color = glowColor.copy(alpha = GLOW_LAYER_ALPHA * glow),
                            topLeft = Offset(-grow, -grow / 2),
                            size = Size(size.width + 2 * grow, size.height + 2 * grow),
                            cornerRadius = CornerRadius(corner + grow)
                        )
                    }
                }
            }
    ) {
        FlipCard(
            flipped = uiState.isChecked,
            modifier = Modifier.fillMaxSize(),
            shape = MaterialTheme.shapes.large,
            axisAngle = flipTilt,
            direction = flipDirection,
            front = { CardText(label = stringResource(R.string.flashcard_question), text = flashcard.question) },
            back = { CardText(label = stringResource(R.string.flashcard_answer), text = flashcard.answer) }
        )
        if (uiState.isChecked) {
            ResultBadge(
                result = if (uiState.isExact) FlashcardResult.RIGHT else FlashcardResult.WRONG,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun CardText(label: String, text: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Text(text = text, style = MaterialTheme.typography.titleLarge)
    }
}

// Before: "Valider". After, three places: "Non" on the left, "Un peu" in
// the middle, "Oui" on the right. An exact answer only gets "Oui", an empty
// one only "Non", each at its usual place.
@Composable
private fun TrainingActions(
    uiState: FlashcardTrainingUiState,
    onValidate: () -> Unit,
    onJudge: (FlashcardResult) -> Unit
) {
    if (!uiState.isChecked) {
        Button(onClick = onValidate, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.action_validate))
        }
        return
    }
    val shown = when {
        uiState.isExact -> setOf(FlashcardResult.RIGHT)
        uiState.answer.isBlank() -> setOf(FlashcardResult.WRONG)
        else -> FlashcardResult.entries.toSet()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (shown.size > 1) {
            Text(text = stringResource(R.string.flashcard_judge_question), style = MaterialTheme.typography.titleSmall)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlashcardResult.entries.forEach { result ->
                if (result in shown) {
                    JudgeButton(
                        result = result,
                        label = judgeLabel(result),
                        enabled = uiState.leaving == null,
                        onJudge = onJudge,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@StringRes
private fun judgeLabel(result: FlashcardResult): Int = when (result) {
    FlashcardResult.WRONG -> R.string.flashcard_judge_wrong
    FlashcardResult.ALMOST -> R.string.flashcard_judge_almost
    FlashcardResult.RIGHT -> R.string.flashcard_judge_right
}

// A button in the color of its result, its symbol above the label
@Composable
private fun JudgeButton(
    result: FlashcardResult,
    @StringRes label: Int,
    enabled: Boolean,
    onJudge: (FlashcardResult) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = { onJudge(result) },
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = resultColor(result))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ResultBadge(result = result, size = 24.dp)
            Text(text = stringResource(label), style = MaterialTheme.typography.labelMedium)
        }
    }
}

// End of the round: how many of each result, every card with its result, and
// another round with the missed cards if there are any
@Composable
private fun TrainingRecap(outcomes: List<FlashcardOutcome>, onRetryMissed: () -> Unit, onFinish: () -> Unit) {
    val missed = outcomes.count { it.missed }
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.exercise_recap_title), onBack = onFinish) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "score") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FlashcardResult.entries.forEach { result ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ResultBadge(result = result)
                            Text(
                                text = outcomes.count { it.result == result }.toString(),
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }
            itemsIndexed(items = outcomes, key = { index, _ -> index }) { _, outcome ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = outcome.question,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        ResultBadge(result = outcome.result, size = 24.dp)
                    }
                }
            }
            item(key = "actions") {
                Column(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (missed > 0) {
                        OutlinedButton(onClick = onRetryMissed, modifier = Modifier.fillMaxWidth()) {
                            Text(text = stringResource(R.string.flashcard_retry_missed, missed))
                        }
                    }
                    Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.exercise_finish))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FlashcardTrainingPreview() {
    ParCoeurTheme {
        FlashcardTrainingContent(
            uiState = FlashcardTrainingUiState(
                flashcard = Flashcard(
                    id = "1",
                    chapterId = "c",
                    question = "Organite de l’ATP ?",
                    answer = "Mitochondrie"
                ),
                answer = "Mitochondrie",
                isChecked = true,
                isExact = true,
                position = 2,
                total = 5,
                isLoading = false
            ),
            onBack = {},
            onAnswerChange = {},
            onValidate = {},
            onJudge = {},
            onCardGone = {},
            onEditFlashcard = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainingRecapPreview() {
    ParCoeurTheme {
        TrainingRecap(
            outcomes = listOf(
                FlashcardOutcome("1", "Organite de l’ATP ?", FlashcardResult.RIGHT),
                FlashcardOutcome("2", "Nombre de chromosomes ?", FlashcardResult.WRONG),
                FlashcardOutcome("3", "Rôle du ribosome ?", FlashcardResult.ALMOST)
            ),
            onRetryMissed = {},
            onFinish = {}
        )
    }
}
