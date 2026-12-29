package com.mpaitier.parcoeur.features.flashcard.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipButton
import com.mpaitier.parcoeur.features.flashcard.presentation.components.FlipCard
import com.mpaitier.parcoeur.features.flashcard.presentation.components.ResultBadge
import com.mpaitier.parcoeur.features.flashcard.presentation.components.RoundProgressBar
import com.mpaitier.parcoeur.features.flashcard.presentation.components.resultColor
import com.mpaitier.parcoeur.features.flashcard.presentation.components.resultLabel
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardOutcome
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardTrainingUiState
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.FlashcardTrainingViewModel
import com.mpaitier.parcoeur.features.flashcard.presentation.viewmodels.RoundStep
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.presentation.components.ImageGallery
import com.mpaitier.parcoeur.features.network.presentation.components.OfflineResultsNote
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TwoFieldsDialog
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

// The card grows with its longer side, question or answer, between these
// heights; past the maximum, its text scrolls
private val CARD_MIN_HEIGHT = 260.dp
private const val CARD_MAX_SHARE = 0.7f

// Lines of the empty answer field; it then grows with the text
private const val ANSWER_MIN_LINES = 5

private val TRAINING_IMAGE_HEIGHT = 96.dp
private val HINT_BUTTON_SIZE = 32.dp
private const val HINT_BACKGROUND_ALPHA = 0.1f
private val CARD_CORNER = 16.dp
private val GIVEN_BORDER = 3.dp
private val PREVIOUS_BORDER = 3.dp
private val LAST_TIME_BADGE = 18.dp
private const val HALF_TURN = 180f
private const val EXIT_DURATION_MS = 350
private const val EXIT_DISTANCE = 1.2f
private const val ARRIVAL_DAMPING = 0.75f

// Largest tilt of the axis the card turns around, either way
private const val MAX_FLIP_TILT = 60

// Distance past which a released card is judged, as a share of the area width
// (left or right) and in dp (down). Under it, the card comes back to its place.
private const val SWIPE_SIDE_THRESHOLD = 0.3f
private val SWIPE_DOWN_THRESHOLD = 120.dp

// Tilt of a card dragged all the way to the edge of the area
private const val MAX_DRAG_ROTATION = 12f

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
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

    if (uiState.showRecap) {
        TrainingRecap(
            outcomes = uiState.outcomes,
            offline = !isOnline,
            onRetryMissed = viewModel::retryMissed,
            onGoBack = viewModel::goBack,
            onFinish = onBack
        )
    } else {
        FlashcardTrainingContent(
            uiState = uiState,
            onBack = onBack,
            onAnswerChange = viewModel::setAnswer,
            onShowHint = viewModel::showHint,
            onAddTemplate = viewModel::addTemplate,
            onValidate = viewModel::validate,
            onTurn = viewModel::turnCard,
            onJudge = viewModel::judge,
            onCardGone = viewModel::next,
            onPrevious = viewModel::goBack,
            onNext = viewModel::goForward,
            onEditFlashcard = viewModel::editFlashcard
        )
    }
}

// The card comes down from the top with its question. Once the answer is
// validated it turns over: a green glow when the answer is exactly right, a
// red one otherwise, and the user says how well they knew it, with a button or
// by swiping the card. The card then leaves on the side of its result: left for
// wrong, down for almost, right for right. Before validating, the (i) button shows
// the hint (a right answer is then blue, "with the hint"), and a switch adds the
// answer template at the end of the answer, for good. During the correction, a
// touch on the card or its button shows the question again, then the answer; the
// card is judged from either side. The arrows above the card go back to the cards
// already judged, shown as they were left, to read them again or change their
// verdict; a bar over them has one piece per card, in the color of its result, or
// of its last one, lighter, while it is still to do. The question side says the last
// result too, with a line of its color around the card.
@Composable
private fun FlashcardTrainingContent(
    uiState: FlashcardTrainingUiState,
    onBack: () -> Unit,
    onAnswerChange: (String) -> Unit,
    onShowHint: () -> Unit,
    onAddTemplate: () -> Unit,
    onValidate: () -> Unit,
    onTurn: () -> Unit,
    onJudge: (FlashcardResult) -> Unit,
    onCardGone: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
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
                        .padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (uiState.total > 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RoundProgressBar(steps = uiState.steps, current = uiState.position - 1)
                            RoundArrows(uiState = uiState, onPrevious = onPrevious, onNext = onNext)
                        }
                    }
                    // A new composition per card: it starts on its question side
                    key(uiState.cardKey) {
                        TrainingCard(
                            uiState = uiState,
                            flashcard = flashcard,
                            areaWidth = areaWidth,
                            areaHeight = areaHeight,
                            onShowHint = onShowHint,
                            onTurn = onTurn,
                            onJudge = onJudge,
                            onCardGone = onCardGone
                        )
                    }
                    OutlinedTextField(
                        value = uiState.answer,
                        onValueChange = onAnswerChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = stringResource(R.string.flashcard_my_answer)) },
                        readOnly = uiState.isChecked,
                        minLines = ANSWER_MIN_LINES
                    )
                    if (flashcard.answerTemplate.isNotBlank()) {
                        TemplateSwitch(
                            added = uiState.templateAdded,
                            enabled = uiState.canAddTemplate,
                            onAdd = onAddTemplate
                        )
                    }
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
            firstIsMarkdown = true,
            secondLabel = stringResource(R.string.flashcard_answer),
            initialSecond = flashcard.answer,
            secondIsMarkdown = true,
            onConfirm = { question, answer ->
                isEditing = false
                onEditFlashcard(question, answer)
            },
            onDismiss = { isEditing = false }
        )
    }
}

// The position of the card in the round and the cards left, between the arrows to
// the cards already judged
@Composable
private fun RoundArrows(uiState: FlashcardTrainingUiState, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedIconButton(onClick = onPrevious, enabled = uiState.canGoBack) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.flashcard_training_previous)
            )
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.flashcard_training_position, uiState.position, uiState.total),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (uiState.remaining == 0) {
                    stringResource(R.string.flashcard_training_all_done)
                } else {
                    pluralStringResource(
                        R.plurals.flashcard_training_remaining,
                        uiState.remaining,
                        uiState.remaining
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        val isLast = uiState.position == uiState.total
        OutlinedIconButton(onClick = onNext, enabled = uiState.canGoForward) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(
                    if (isLast) R.string.exercise_recap_title else R.string.flashcard_training_next
                ),
                modifier = Modifier.rotate(HALF_TURN)
            )
        }
    }
}

@Composable
private fun TrainingCard(
    uiState: FlashcardTrainingUiState,
    flashcard: Flashcard,
    areaWidth: Float,
    areaHeight: Float,
    onShowHint: () -> Unit,
    onTurn: () -> Unit,
    onJudge: (FlashcardResult) -> Unit,
    onCardGone: () -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(-areaHeight) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val downThreshold = with(density) { SWIPE_DOWN_THRESHOLD.toPx() }
    val currentOnCardGone by rememberUpdatedState(onCardGone)
    val currentOnJudge by rememberUpdatedState(onJudge)
    val available by rememberUpdatedState(availableResults(uiState))
    val canSwipe = uiState.canTurn
    // Result the card would get if released now, shown by the glow while dragging
    val swipeTarget = if (canSwipe) {
        resultOfSwipe(offsetX.value, offsetY.value, areaWidth * SWIPE_SIDE_THRESHOLD, downThreshold)
            ?.takeIf { it in available }
    } else {
        null
    }
    // Each card turns around its own random axis, from a random side
    val flipTilt = remember { Random.nextInt(-MAX_FLIP_TILT, MAX_FLIP_TILT + 1).toFloat() }
    val flipDirection = remember { if (Random.nextBoolean()) 1f else -1f }
    // The verdict once given, else green (blue with the hint) for an exact answer and
    // red for anything else
    val cardResult = uiState.result ?: if (uiState.isExact) uiState.rightResult else FlashcardResult.WRONG
    val glowColor = resultColor(if (swipeTarget != null) shownResult(swipeTarget, uiState) else cardResult)
    val previousColor = uiState.previousResult?.let { resultColor(it) }
    val glow by animateFloatAsState(targetValue = if (uiState.isChecked) 1f else 0f, label = "glow")

    LaunchedEffect(Unit) {
        offsetY.animateTo(0f, spring(dampingRatio = ARRIVAL_DAMPING, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(uiState.leaving) {
        when (uiState.leaving) {
            null -> return@LaunchedEffect

            FlashcardResult.WRONG -> offsetX.animateTo(-areaWidth * EXIT_DISTANCE, tween(EXIT_DURATION_MS))

            FlashcardResult.ALMOST -> {
                // Straight down, even if it was swiped a bit to the side
                launch { offsetX.animateTo(0f, tween(EXIT_DURATION_MS)) }
                offsetY.animateTo(areaHeight * EXIT_DISTANCE, tween(EXIT_DURATION_MS))
            }

            FlashcardResult.HINT, FlashcardResult.RIGHT -> {
                offsetX.animateTo(areaWidth * EXIT_DISTANCE, tween(EXIT_DURATION_MS))
            }
        }
        currentOnCardGone()
    }

    val maxHeight = with(density) { (areaHeight * CARD_MAX_SHARE).toDp() }.coerceAtLeast(CARD_MIN_HEIGHT)
    // As tall as the card, which carries the glow
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            // Read before the offset: the drag is measured where the card started, not where it is
            .swipeToJudge(
                enabled = canSwipe,
                onDrag = { delta ->
                    scope.launch {
                        offsetX.snapTo(offsetX.value + delta.x)
                        offsetY.snapTo(offsetY.value + delta.y)
                    }
                },
                onRelease = {
                    val result = resultOfSwipe(
                        offsetX.value,
                        offsetY.value,
                        areaWidth * SWIPE_SIDE_THRESHOLD,
                        downThreshold
                    )
                    if (result != null && result in available) {
                        currentOnJudge(result)
                    } else {
                        scope.launch { offsetX.animateTo(0f, spring()) }
                        scope.launch { offsetY.animateTo(0f, spring()) }
                    }
                }
            )
            .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
            .graphicsLayer { rotationZ = offsetX.value / areaWidth * MAX_DRAG_ROTATION }
            .drawBehind {
                // Fades away as the card is checked
                if (previousColor != null && glow < 1f) {
                    val width = PREVIOUS_BORDER.toPx()
                    drawRoundRect(
                        color = previousColor.copy(alpha = 1f - glow),
                        topLeft = Offset(-width / 2, -width / 2),
                        size = Size(size.width + width, size.height + width),
                        cornerRadius = CornerRadius(CARD_CORNER.toPx() + width / 2),
                        style = Stroke(width = width)
                    )
                }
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
            flipped = uiState.showsAnswer,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = CARD_MIN_HEIGHT),
            onClick = onTurn.takeIf { uiState.canTurn },
            shape = MaterialTheme.shapes.large,
            axisAngle = flipTilt,
            direction = flipDirection,
            fitContent = true,
            front = {
                CardText(
                    label = stringResource(R.string.flashcard_question),
                    text = flashcard.question,
                    images = flashcard.images,
                    previousResult = uiState.previousResult,
                    hint = flashcard.hint.takeIf { uiState.hintShown },
                    onShowHint = onShowHint.takeIf { uiState.canShowHint }
                )
            },
            back = {
                CardText(label = stringResource(R.string.flashcard_answer), text = flashcard.answer)
            }
        )
        if (uiState.isChecked) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlipButton(onClick = onTurn)
                ResultBadge(result = cardResult)
            }
        }
    }
}

// Result of a card released at this offset: the side it went the furthest to,
// if past its threshold. Swiping up gives nothing. Right stands for the right
// side, worth HINT once the hint was shown (see shownResult).
private fun resultOfSwipe(x: Float, y: Float, sideThreshold: Float, downThreshold: Float): FlashcardResult? = when {
    abs(x) >= y && x > sideThreshold -> FlashcardResult.RIGHT
    abs(x) >= y && x < -sideThreshold -> FlashcardResult.WRONG
    y > abs(x) && y > downThreshold -> FlashcardResult.ALMOST
    else -> null
}

// Drags the card with the finger once it moves sideways or down. The events are
// read before the children get them, so the text of the card does not scroll
// instead; a drag starting upwards is left to that text.
private fun Modifier.swipeToJudge(enabled: Boolean, onDrag: (Offset) -> Unit, onRelease: () -> Unit): Modifier =
    if (!enabled) {
        this
    } else {
        pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                var total = Offset.Zero
                var dragging = false
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes
                        .firstOrNull { it.id == down.id }
                    if (change == null || !change.pressed) break
                    val delta = change.positionChange()
                    if (dragging) {
                        change.consume()
                        onDrag(delta)
                        continue
                    }
                    total += delta
                    if (total.getDistance() > viewConfiguration.touchSlop) {
                        if (abs(total.x) < abs(total.y) && total.y < 0) break
                        dragging = true
                        change.consume()
                        onDrag(total)
                    }
                }
                if (dragging) onRelease()
            }
        }
    }

// One side of the card. hint is shown under the text once asked for; onShowHint,
// when given, puts the (i) button next to the label. previousResult is the last
// result of the card before the round, over its text.
@Composable
private fun CardText(
    label: String,
    text: String,
    images: List<ElementImage> = emptyList(),
    previousResult: FlashcardResult? = null,
    hint: String? = null,
    onShowHint: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.heightIn(min = HINT_BUTTON_SIZE), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (onShowHint != null) {
                IconButton(onClick = onShowHint, modifier = Modifier.size(HINT_BUTTON_SIZE)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_info),
                        contentDescription = stringResource(R.string.flashcard_hint_show),
                        tint = resultColor(FlashcardResult.HINT)
                    )
                }
            }
        }
        if (previousResult != null) LastTime(result = previousResult)
        MarkdownText(markdown = text, style = MaterialTheme.typography.titleLarge)
        if (hint != null) HintBox(hint = hint)
        ImageGallery(images = images, height = TRAINING_IMAGE_HEIGHT)
    }
}

// What the card got the last time, before the round. The badge repeats the text.
@Composable
private fun LastTime(result: FlashcardResult) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ResultBadge(result = result, modifier = Modifier.clearAndSetSemantics {}, size = LAST_TIME_BADGE)
        Text(
            text = stringResource(R.string.flashcard_last_time, resultLabel(result).lowercase()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// The hint, in the blue of the answers found with it
@Composable
private fun HintBox(hint: String) {
    val color = resultColor(FlashcardResult.HINT)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = color.copy(alpha = HINT_BACKGROUND_ALPHA),
        border = BorderStroke(1.dp, color)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.flashcard_hint),
                style = MaterialTheme.typography.labelLarge,
                color = color
            )
            MarkdownText(markdown = hint, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// Adds the answer template at the end of the answer. Once on, it stays on.
@Composable
private fun TemplateSwitch(added: Boolean, enabled: Boolean, onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = added,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { if (it) onAdd() }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.flashcard_template_add),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        Switch(checked = added, onCheckedChange = null, enabled = enabled)
    }
}

// Before: "Valider". After, three places: "Non" on the left, "Un peu" in
// the middle, "Oui" on the right. An exact answer only gets "Oui", an empty
// one only "Non", each at its usual place. Swiping the card gives the same choices.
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
    val shown = availableResults(uiState)
    // The verdict given before, on a card opened again
    val given = uiState.result.takeIf { uiState.leaving == null }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (given != null) {
            Text(
                text = stringResource(
                    if (shown.size > 1) R.string.flashcard_verdict_change else R.string.flashcard_verdict,
                    resultLabel(given)
                ),
                style = MaterialTheme.typography.titleSmall
            )
        } else if (shown.size > 1) {
            Text(text = stringResource(R.string.flashcard_judge_question), style = MaterialTheme.typography.titleSmall)
        }
        if (shown.size > 1) {
            Text(
                text = stringResource(R.string.flashcard_swipe_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JUDGE_SLOTS.forEach { slot ->
                if (slot in shown) {
                    val result = shownResult(slot, uiState)
                    JudgeButton(
                        result = result,
                        label = judgeLabel(result),
                        enabled = uiState.leaving == null,
                        isGiven = result == given,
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

// The three choices, left to right: wrong, almost, right (worth HINT once the hint was shown)
private val JUDGE_SLOTS = listOf(FlashcardResult.WRONG, FlashcardResult.ALMOST, FlashcardResult.RIGHT)

// Results the user can give: only right for an exact answer, only wrong for an empty one
private fun availableResults(uiState: FlashcardTrainingUiState): Set<FlashcardResult> = when {
    uiState.isExact -> setOf(FlashcardResult.RIGHT)
    uiState.answer.isBlank() -> setOf(FlashcardResult.WRONG)
    else -> JUDGE_SLOTS.toSet()
}

// What a choice is worth on this card: right becomes HINT once the hint was shown
private fun shownResult(slot: FlashcardResult, uiState: FlashcardTrainingUiState): FlashcardResult =
    if (slot == FlashcardResult.RIGHT) uiState.rightResult else slot

@StringRes
private fun judgeLabel(result: FlashcardResult): Int = when (result) {
    FlashcardResult.WRONG -> R.string.flashcard_judge_wrong
    FlashcardResult.ALMOST -> R.string.flashcard_judge_almost
    FlashcardResult.HINT -> R.string.flashcard_judge_hint
    FlashcardResult.RIGHT -> R.string.flashcard_judge_right
}

// A button in the color of its result, its symbol above the label. isGiven: this
// verdict was already given to the card, its border is thicker.
@Composable
private fun JudgeButton(
    result: FlashcardResult,
    @StringRes label: Int,
    enabled: Boolean,
    isGiven: Boolean,
    onJudge: (FlashcardResult) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = { onJudge(result) },
        enabled = enabled,
        modifier = modifier.semantics { if (isGiven) selected = true },
        border = if (isGiven) {
            BorderStroke(GIVEN_BORDER, resultColor(result))
        } else {
            ButtonDefaults.outlinedButtonBorder(enabled)
        },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = resultColor(result))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ResultBadge(result = result, size = 24.dp)
            Text(text = stringResource(label), style = MaterialTheme.typography.labelMedium)
        }
    }
}

// End of the round: how many of each result, every card with its result, the way
// back to the last card, and another round with the missed cards if there are any
@Composable
private fun TrainingRecap(
    outcomes: List<FlashcardOutcome>,
    offline: Boolean,
    onRetryMissed: () -> Unit,
    onGoBack: () -> Unit,
    onFinish: () -> Unit
) {
    val missed = outcomes.count { it.missed }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // The hint column only when the round used it
                    FlashcardResult.entries.filter { result ->
                        result != FlashcardResult.HINT || outcomes.any { it.result == result }
                    }.forEach { result ->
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
                        MarkdownText(
                            markdown = outcome.question,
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
                    TextButton(onClick = onGoBack, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.flashcard_training_back_to_last))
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
                steps = List(5) { index -> RoundStep(result = FlashcardResult.WRONG.takeIf { index == 0 }) },
                isLoading = false
            ),
            onBack = {},
            onAnswerChange = {},
            onShowHint = {},
            onAddTemplate = {},
            onValidate = {},
            onTurn = {},
            onJudge = {},
            onCardGone = {},
            onPrevious = {},
            onNext = {},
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
            offline = true,
            onRetryMissed = {},
            onGoBack = {},
            onFinish = {}
        )
    }
}
