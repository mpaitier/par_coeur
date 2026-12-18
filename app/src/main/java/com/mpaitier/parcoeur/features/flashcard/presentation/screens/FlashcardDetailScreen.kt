package com.mpaitier.parcoeur.features.flashcard.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.markdown.markdownToPlainText
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardNeighbors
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
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.VisibilityLabel
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Time on the question side without a touch before the swipe hint
private const val IDLE_DELAY_MS = 12_000L

// The swipe hint turns the card this far, then waits before the next time
private const val HINT_PEEK = 35f
private const val HINT_TURN_MS = 700
private const val HINT_PAUSE_MS = 3_000L

// A drag across the whole card turns it this far; past FLIP_PEEK, released, it flips
private const val DRAG_FULL_TURN = 120f
private const val MAX_PEEK = 70f
private const val FLIP_PEEK = 30f
private const val PEEK_CAMERA_DISTANCE = 16f
private const val HALF_TURN = 180f
private const val SLIDE_MS = 700
private val SLIDE_GAP = 32.dp
private val CARD_MIN_HEIGHT = 200.dp

@Composable
fun FlashcardDetailScreen(
    onBack: () -> Unit,
    onEdit: (chapterId: String, flashcardId: String) -> Unit,
    onTrain: (flashcardId: String) -> Unit,
    viewModel: FlashcardDetailViewModel = viewModel(factory = FlashcardDetailViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FlashcardDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEdit = onEdit,
        onTrain = onTrain,
        onShowFlashcard = viewModel::showFlashcard,
        onDelete = { viewModel.deleteFlashcard(onDeleted = onBack) },
        onSetVisibility = viewModel::setVisibility
    )
}

// Side the next card comes from when an arrow is used
private enum class Slide {
    FROM_LEFT,
    FROM_RIGHT
}

// A flashcard in full screen, its whole text readable, its history, and arrows
// to the flashcards before and after it in the order of the chapter, in a loop.
// The arrows move the cards like a conveyor belt: with the left one, the card
// leaves to the right and the new one comes from the left; the right one does
// the opposite. Each card starts on its question.
@Composable
private fun FlashcardDetailContent(
    uiState: FlashcardDetailUiState,
    onBack: () -> Unit,
    onEdit: (chapterId: String, flashcardId: String) -> Unit,
    onTrain: (flashcardId: String) -> Unit,
    onShowFlashcard: (flashcardId: String) -> Unit,
    onDelete: () -> Unit,
    onSetVisibility: (isPublic: Boolean) -> Unit
) {
    val flashcard = uiState.flashcard
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var slide by rememberSaveable { mutableStateOf(Slide.FROM_RIGHT) }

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
                        IconButton(onClick = { onEdit(flashcard.chapterId, flashcard.id) }) {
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
                    .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VisibilityLabel(isShared = flashcard.isShared, isPublic = flashcard.isPublic)
                val gap = with(LocalDensity.current) { SLIDE_GAP.roundToPx() }
                // As tall as the card shown, at most the space left
                AnimatedContent(
                    targetState = flashcard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    transitionSpec = {
                        // A gap between the two cards, so both can be seen moving
                        val from = if (slide == Slide.FROM_LEFT) -1 else 1
                        val spec = tween<IntOffset>(SLIDE_MS, easing = FastOutSlowInEasing)
                        (slideInHorizontally(spec) { width -> from * (width + gap) })
                            .togetherWith(slideOutHorizontally(spec) { width -> -from * (width + gap) })
                            .using(SizeTransform(clip = false))
                    },
                    contentKey = { it.id },
                    label = "conveyor"
                ) { shown ->
                    DetailCard(flashcard = shown, modifier = Modifier.fillMaxWidth())
                }
                FlashcardHistory(results = flashcard.recentResults)
                Text(
                    text = lastPracticeLabel(flashcard.lastReviewedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                uiState.neighbors?.takeIf { it.total > 1 }?.let { neighbors ->
                    NeighborArrows(
                        neighbors = neighbors,
                        onPrevious = { id ->
                            slide = Slide.FROM_LEFT
                            onShowFlashcard(id)
                        },
                        onNext = { id ->
                            slide = Slide.FROM_RIGHT
                            onShowFlashcard(id)
                        }
                    )
                }
                Button(onClick = { onTrain(flashcard.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.exercise_action_train))
                }
            }
        }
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

// The line above the card and the card. The flip button or a swipe sideways
// turns it, the way the finger goes. The answer is blurred each time the card
// is turned: a tap on it shows it, another tap hides it. The line says so; it
// keeps its place on the question side, so the card never changes size. Left
// alone on the question side, the card shows how to turn it: the line says to
// swipe and the card starts to turn, then lies back, again and again.
@Composable
private fun DetailCard(flashcard: Flashcard, modifier: Modifier = Modifier) {
    var flipped by rememberSaveable { mutableStateOf(false) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    // 1 or -1: the way the card turns (see FlipCard)
    var turnDirection by rememberSaveable { mutableFloatStateOf(1f) }
    // Each touch adds one and starts the wait before the swipe hint again
    var touches by remember { mutableIntStateOf(0) }
    var idle by remember { mutableStateOf(false) }
    // Extra turn of the card, in degrees: while dragged, and for the swipe hint
    val peek = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun flip() {
        flipped = !flipped
        revealed = false
    }

    LaunchedEffect(flipped, touches) {
        idle = false
        if (!flipped) {
            delay(IDLE_DELAY_MS)
            idle = true
        }
    }
    LaunchedEffect(idle) {
        if (!idle) {
            // A drag snaps the card itself, which stops this
            peek.animateTo(0f, spring())
            return@LaunchedEffect
        }
        while (true) {
            peek.animateTo(HINT_PEEK, tween(HINT_TURN_MS))
            peek.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
            delay(HINT_PAUSE_MS)
        }
    }

    Column(
        modifier = modifier.onEachTouch { touches += 1 },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CardTip(
            tip = when {
                flipped && revealed -> R.string.flashcard_answer_hide
                flipped -> R.string.flashcard_answer_reveal
                idle -> R.string.flashcard_swipe_to_flip
                else -> null
            }
        )
        // As tall as its taller side, question with its images or answer; past
        // the space left, the text of a side scrolls
        FlipCard(
            flipped = flipped,
            direction = turnDirection,
            fitContent = true,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = CARD_MIN_HEIGHT)
                .graphicsLayer {
                    rotationY = peek.value
                    cameraDistance = PEEK_CAMERA_DISTANCE * density
                }
                .swipeToFlip(
                    onDrag = { turn ->
                        scope.launch { peek.snapTo((peek.value + turn).coerceIn(-MAX_PEEK, MAX_PEEK)) }
                    },
                    onRelease = {
                        if (abs(peek.value) >= FLIP_PEEK) {
                            // The turn goes on the way it started: towards the back, the
                            // card turns by +direction; back to the front, by -direction
                            val way = sign(peek.value)
                            turnDirection = if (flipped) -way else way
                            flip()
                        }
                        scope.launch { peek.animateTo(0f, spring()) }
                    }
                ),
            onClick = { if (flipped) revealed = !revealed },
            front = {
                DetailFace(label = stringResource(R.string.flashcard_question), onFlip = ::flip) {
                    MarkdownText(markdown = flashcard.question, style = MaterialTheme.typography.headlineSmall)
                    ImageGallery(images = flashcard.images, modifier = Modifier.padding(top = 16.dp))
                }
            },
            back = {
                DetailFace(label = stringResource(R.string.flashcard_answer), onFlip = ::flip) {
                    HiddenText(
                        text = flashcard.answer,
                        hidden = !revealed,
                        hint = stringResource(R.string.flashcard_answer_hidden),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        )
    }
}

// The line above the card, one line high even when empty
@Composable
private fun CardTip(@StringRes tip: Int?) {
    Crossfade(targetState = tip, modifier = Modifier.fillMaxWidth(), label = "tip") { shown ->
        Text(
            text = if (shown != null) stringResource(shown) else "",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

// The flashcard before and after this one, and its place among those of the
// chapter. The arrows loop, so they are always enabled.
@Composable
private fun NeighborArrows(neighbors: FlashcardNeighbors, onPrevious: (String) -> Unit, onNext: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        OutlinedIconButton(onClick = { neighbors.previousId?.let(onPrevious) }) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.flashcard_previous)
            )
        }
        Text(
            text = stringResource(R.string.flashcard_position, neighbors.position, neighbors.total),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        OutlinedIconButton(onClick = { neighbors.nextId?.let(onNext) }) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.flashcard_next),
                modifier = Modifier.rotate(HALF_TURN)
            )
        }
    }
}

// Counts each new touch, without taking it from what is touched
private fun Modifier.onEachTouch(onTouch: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        onTouch()
    }
}

// Turns the card with the finger while it is dragged sideways, in degrees: the
// edge on the side the finger goes comes up towards the user, like a page
// lifted by that edge. onRelease decides whether it flips.
// A vertical drag is left to the text, which scrolls.
private fun Modifier.swipeToFlip(onDrag: (Float) -> Unit, onRelease: () -> Unit): Modifier = pointerInput(Unit) {
    val turnPerPixel = DRAG_FULL_TURN / size.width.coerceAtLeast(1)
    detectHorizontalDragGestures(
        onDragEnd = onRelease,
        onDragCancel = onRelease
    ) { change, amount ->
        change.consume()
        onDrag(amount * turnPerPixel)
    }
}

// One side: its name, the flip button and the text, as tall as they are and
// scrolled when the card reaches its largest height
@Composable
private fun DetailFace(label: String, onFlip: () -> Unit, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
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
                .weight(1f, fill = false)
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
            onEdit = { _, _ -> },
            onTrain = {},
            onShowFlashcard = {},
            onDelete = {},
            onSetVisibility = {}
        )
    }
}
