package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardResult
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardStatus
import com.mpaitier.parcoeur.features.flashcard.presentation.components.ResultBadge
import com.mpaitier.parcoeur.features.flashcard.presentation.components.resultLabel
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.math.roundToInt

private val Levels = LearningLevel.entries

// What the flashcard tab of the exercises does: count gives how many
// flashcards a filter keeps, onStart receives the filter and whether all of
// them are wanted
data class FlashcardGameActions(
    val count: (FlashcardFilter) -> Int,
    val onStart: (filter: FlashcardFilter, all: Boolean) -> Unit
)

// The exercises, one tab each like the settings: the fill-in-the-blanks texts
// and the flashcards. The last tab announces the exercises to come.
// From a course, the chapters come first, above the tabs: all of them are
// chosen at first and the choice applies to every exercise. From a chapter
// there is nothing to choose and chapters stays empty.
// count gives how many definitions a filter keeps; onStart receives the
// filter and whether all of them are wanted.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GamesDialog(
    count: (ExerciseFilter) -> Int,
    onStart: (filter: ExerciseFilter, all: Boolean) -> Unit,
    flashcards: FlashcardGameActions,
    onDismiss: () -> Unit,
    chapters: List<GameChapter> = emptyList()
) {
    var tab by rememberSaveable { mutableStateOf(GamesTab.CLOZE) }
    // Every level by default, as indexes in LearningLevel.entries. Kept here
    // so the choices survive a trip to the other tab.
    var from by rememberSaveable { mutableIntStateOf(0) }
    var to by rememberSaveable { mutableIntStateOf(Levels.lastIndex) }
    // Chapters left out by the user: the new ones are chosen by default
    val excluded = rememberSaveable(saver = IdListSaver) { mutableStateListOf<String>() }
    // Flashcard statuses left out, by name: every status is chosen by default
    val excludedStatuses = rememberSaveable(saver = IdListSaver) { mutableStateListOf<String>() }
    val chapterIds = chapters.takeIf { it.isNotEmpty() }?.map { it.id }?.filterNot { it in excluded }?.toSet()
    val filter = ExerciseFilter(from = Levels[from], to = Levels[to], chapterIds = chapterIds)
    val flashcardFilter = FlashcardFilter(
        statuses = FlashcardStatus.entries.filterNot { it.name in excludedStatuses }.toSet(),
        chapterIds = chapterIds
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                Text(
                    text = stringResource(R.string.games_title),
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
                if (chapters.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.games_chapters),
                            style = MaterialTheme.typography.titleSmall
                        )
                        // Scrolls on its own when the course has many chapters
                        FlowRow(
                            modifier = Modifier
                                .heightIn(max = CHAPTERS_MAX_HEIGHT)
                                .verticalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chapters.forEach { chapter ->
                                FilterChip(
                                    selected = chapter.id !in excluded,
                                    onClick = { if (!excluded.remove(chapter.id)) excluded.add(chapter.id) },
                                    label = { Text(text = chapter.title) }
                                )
                            }
                        }
                    }
                }
                // No swipe between the tabs: the handles of the slider are dragged sideways
                PrimaryScrollableTabRow(
                    selectedTabIndex = tab.ordinal,
                    modifier = Modifier.padding(top = 16.dp),
                    containerColor = Color.Transparent,
                    edgePadding = 16.dp
                ) {
                    Tab(
                        selected = tab == GamesTab.CLOZE,
                        onClick = { tab = GamesTab.CLOZE },
                        text = { Text(text = stringResource(R.string.games_cloze_title)) }
                    )
                    Tab(
                        selected = tab == GamesTab.FLASHCARDS,
                        onClick = { tab = GamesTab.FLASHCARDS },
                        text = { Text(text = stringResource(R.string.games_flashcards_title)) }
                    )
                    Tab(
                        selected = tab == GamesTab.MORE,
                        onClick = { tab = GamesTab.MORE },
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_more_horiz),
                                contentDescription = stringResource(R.string.games_more)
                            )
                        }
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    when (tab) {
                        GamesTab.CLOZE -> ClozeGame(
                            filter = filter,
                            matching = count(filter),
                            onRangeChange = { start, end ->
                                from = start
                                to = end
                            },
                            onStart = { all -> onStart(filter, all) }
                        )

                        GamesTab.FLASHCARDS -> FlashcardGame(
                            filter = flashcardFilter,
                            matching = flashcards.count(flashcardFilter),
                            onStatusToggle = { status ->
                                if (!excludedStatuses.remove(status.name)) excludedStatuses.add(status.name)
                            },
                            onStart = { all -> flashcards.onStart(flashcardFilter, all) }
                        )

                        GamesTab.MORE -> Text(
                            text = stringResource(R.string.games_more_soon),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        }
    }
}

// A chapter that can be chosen for the games, with its number if it has one
data class GameChapter(val id: String, val title: String)

private enum class GamesTab {
    CLOZE,
    FLASHCARDS,
    MORE
}

private val IdListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { it.toMutableStateList() }
)

@Composable
private fun ClozeGame(
    filter: ExerciseFilter,
    matching: Int,
    onRangeChange: (from: Int, to: Int) -> Unit,
    onStart: (all: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.games_cloze_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LevelRangeSlider(from = filter.from.ordinal, to = filter.to.ordinal, onChange = onRangeChange)
        Text(
            text = stringResource(R.string.games_from_level, levelLabel(filter.from)),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(R.string.games_to_level, levelLabel(filter.to)),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(R.string.games_matching, matching),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        GameButton(
            iconRes = R.drawable.ic_dice_one,
            label = stringResource(R.string.games_one_random),
            enabled = matching > 0,
            onClick = { onStart(false) }
        )
        GameButton(
            iconRes = R.drawable.ic_dice_six,
            label = stringResource(R.string.games_all_random),
            enabled = matching > 0,
            onClick = { onStart(true) }
        )
    }
}

// The flashcards kept by their last result, the new ones included; every
// status is chosen at first
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlashcardGame(
    filter: FlashcardFilter,
    matching: Int,
    onStatusToggle: (FlashcardStatus) -> Unit,
    onStart: (all: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.games_flashcards_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = stringResource(R.string.games_flashcards_status), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlashcardStatus.entries.forEach { status ->
                val result = status.result
                val selected = status in filter.statuses
                FilterChip(
                    selected = selected,
                    onClick = { onStatusToggle(status) },
                    label = { Text(text = statusLabel(status)) },
                    // A dark border on the chosen statuses, the colored icons alone do not show it
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        selectedBorderColor = MaterialTheme.colorScheme.onSurface,
                        selectedBorderWidth = SELECTED_BORDER_WIDTH
                    ),
                    leadingIcon = if (result != null) {
                        { ResultBadge(result = result, size = 18.dp) }
                    } else {
                        null
                    }
                )
            }
        }
        Text(
            text = stringResource(R.string.games_flashcards_matching, matching),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        GameButton(
            iconRes = R.drawable.ic_dice_one,
            label = stringResource(R.string.games_flashcards_one),
            enabled = matching > 0,
            onClick = { onStart(false) }
        )
        GameButton(
            iconRes = R.drawable.ic_dice_six,
            label = stringResource(R.string.games_all_random),
            enabled = matching > 0,
            onClick = { onStart(true) }
        )
    }
}

// The result a status stands for; none for the flashcards never reviewed
private val FlashcardStatus.result: FlashcardResult?
    get() = when (this) {
        FlashcardStatus.NEW -> null
        FlashcardStatus.WRONG -> FlashcardResult.WRONG
        FlashcardStatus.ALMOST -> FlashcardResult.ALMOST
        FlashcardStatus.RIGHT -> FlashcardResult.RIGHT
    }

@Composable
private fun statusLabel(status: FlashcardStatus): String = when (val result = status.result) {
    null -> stringResource(R.string.games_flashcards_new)
    else -> resultLabel(result)
}

// One stop per level, a handle at each end of the kept range. The handles are
// squares that turn while they move: a diamond at the start, half a turn more
// at the end of the bar. Drawn by hand to control the shape of the handles.
@Composable
private fun LevelRangeSlider(from: Int, to: Int, onChange: (from: Int, to: Int) -> Unit) {
    val density = LocalDensity.current
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(SliderHeight)
    ) {
        val thumb = with(density) { ThumbSize.toPx() }
        val usable = (constraints.maxWidth - thumb).coerceAtLeast(1f)
        val last = Levels.lastIndex
        fun xOf(index: Int) = usable * index / last
        fun indexAt(x: Float) = (x / usable * last).roundToInt().coerceIn(0, last)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height / 2
            val half = thumb / 2
            drawLine(
                color = colors.surfaceVariant,
                start = Offset(half, y),
                end = Offset(size.width - half, y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.primary,
                start = Offset(half + xOf(from), y),
                end = Offset(half + xOf(to), y),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            Levels.indices.forEach { index ->
                drawCircle(
                    color = if (index in from..to) colors.onPrimary else colors.outline,
                    radius = 2.dp.toPx(),
                    center = Offset(half + xOf(index), y)
                )
            }
        }
        TurningSquare(
            index = from,
            x = xOf(from),
            indexAt = ::indexAt,
            xOf = ::xOf,
            description = stringResource(R.string.games_from_level, levelLabel(Levels[from])),
            onMove = { index -> onChange(index.coerceAtMost(to), to) }
        )
        TurningSquare(
            index = to,
            x = xOf(to),
            indexAt = ::indexAt,
            xOf = ::xOf,
            description = stringResource(R.string.games_to_level, levelLabel(Levels[to])),
            onMove = { index -> onChange(from, index.coerceAtLeast(from)) }
        )
    }
}

// A handle of the slider, dragged sideways from stop to stop
@Composable
private fun TurningSquare(
    index: Int,
    x: Float,
    indexAt: (Float) -> Int,
    xOf: (Int) -> Float,
    description: String,
    onMove: (Int) -> Unit
) {
    val currentIndex by rememberUpdatedState(index)
    val currentOnMove by rememberUpdatedState(onMove)
    // The width can change (rotation): the gesture always uses the latest conversions
    val currentIndexAt by rememberUpdatedState(indexAt)
    val currentXOf by rememberUpdatedState(xOf)
    var dragX by remember { mutableFloatStateOf(0f) }
    val angle by animateFloatAsState(
        targetValue = SQUARE_BASE_ANGLE + index.toFloat() / Levels.lastIndex * SQUARE_TURN,
        label = "handle angle"
    )
    Box(
        modifier = Modifier
            .offset { IntOffset(x.roundToInt(), 0) }
            .size(ThumbSize, SliderHeight)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragX = currentXOf(currentIndex) },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        dragX += amount
                        currentOnMove(currentIndexAt(dragX))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(SquareSize)
                .rotate(angle)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
        )
    }
}

private val SliderHeight = 40.dp
private val CHAPTERS_MAX_HEIGHT = 136.dp
private val SELECTED_BORDER_WIDTH = 2.dp
private val ThumbSize = 32.dp
private val SquareSize = 20.dp

@Composable
private fun GameButton(@DrawableRes iconRes: Int, label: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Icon(painter = painterResource(iconRes), contentDescription = null)
        Box(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}

private const val SQUARE_BASE_ANGLE = 45f
private const val SQUARE_TURN = 180f
