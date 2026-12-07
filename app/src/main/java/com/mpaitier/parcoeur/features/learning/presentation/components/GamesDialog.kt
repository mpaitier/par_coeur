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
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.math.roundToInt

private val Levels = LearningLevel.entries

// The learning games, one tab each like the settings. For now one game, the
// fill-in-the-blanks texts: the user keeps the definitions between two levels,
// then practices one of them at random or all of them in a random order. The
// last tab announces the games to come.
// From a course, chapters lists the chapters to choose from, all of them at
// first; from a chapter it stays empty. count gives how many definitions a
// filter keeps; onStart receives the filter and whether all of them are wanted.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesDialog(
    count: (ExerciseFilter) -> Int,
    onStart: (filter: ExerciseFilter, all: Boolean) -> Unit,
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
    val filter = ExerciseFilter(
        from = Levels[from],
        to = Levels[to],
        chapterIds = chapters.takeIf { it.isNotEmpty() }?.map { it.id }?.filterNot { it in excluded }?.toSet()
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(modifier = Modifier.padding(vertical = 24.dp)) {
                Text(
                    text = stringResource(R.string.games_title),
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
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
                            chapters = chapters,
                            onChapterToggle = { id -> if (!excluded.remove(id)) excluded.add(id) },
                            onRangeChange = { start, end ->
                                from = start
                                to = end
                            },
                            onStart = { all -> onStart(filter, all) }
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
    MORE
}

private val IdListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { it.toMutableStateList() }
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClozeGame(
    filter: ExerciseFilter,
    matching: Int,
    chapters: List<GameChapter>,
    onChapterToggle: (id: String) -> Unit,
    onRangeChange: (from: Int, to: Int) -> Unit,
    onStart: (all: Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.games_cloze_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (chapters.isNotEmpty()) {
            Text(
                text = stringResource(R.string.games_chapters),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                chapters.forEach { chapter ->
                    FilterChip(
                        selected = filter.chapterIds?.contains(chapter.id) == true,
                        onClick = { onChapterToggle(chapter.id) },
                        label = { Text(text = chapter.title) }
                    )
                }
            }
        }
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
