package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.storage.FloatingButtonsStore
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

private val ButtonMargin = 16.dp
private val ButtonSize = 56.dp
private val ButtonGap = 12.dp
private const val HALF = 0.5f

// The floating buttons of the app. A button has the same place on every screen
// where it appears; GAMES only exists on the course and chapter screens.
enum class FloatingButtonKey(val default: FloatingButtonPosition) {
    MENU(FloatingButtonPosition(ButtonSide.END, 0f)),
    ADD(FloatingButtonPosition(ButtonSide.START, 0f)),
    GAMES(FloatingButtonPosition(ButtonSide.END, 0f))
}

// Where each floating button rests, shared by all the screens
@Stable
class FloatingButtonsState(initial: Map<FloatingButtonKey, FloatingButtonPosition>) {
    private val positions = mutableStateMapOf<FloatingButtonKey, FloatingButtonPosition>().apply { putAll(initial) }

    operator fun get(key: FloatingButtonKey): FloatingButtonPosition = positions[key] ?: key.default

    operator fun set(key: FloatingButtonKey, position: FloatingButtonPosition) {
        positions[key] = position
    }

    fun snapshot(): Map<FloatingButtonKey, FloatingButtonPosition> = positions.toMap()

    companion object {
        val Saver: Saver<FloatingButtonsState, Any> = listSaver(
            save = { state ->
                state.snapshot().flatMap { (key, position) -> listOf(key.name, position.side.name, position.height) }
            },
            restore = { values -> FloatingButtonsState(values.chunked(3).mapNotNull { it.toPosition() }.toMap()) }
        )
    }
}

private fun List<Any>.toPosition(): Pair<FloatingButtonKey, FloatingButtonPosition>? {
    val key = FloatingButtonKey.entries.firstOrNull { it.name == getOrNull(0) } ?: return null
    val side = ButtonSide.entries.firstOrNull { it.name == getOrNull(1) } ?: return null
    val height = getOrNull(2) as? Float ?: return null
    return key to FloatingButtonPosition(side, height)
}

// Positions read from the store, then saved there after each move, so they
// are found again when the app is opened later
@Composable
fun rememberFloatingButtonsState(store: FloatingButtonsStore): FloatingButtonsState {
    val state = rememberSaveable(saver = FloatingButtonsState.Saver) {
        FloatingButtonsState(
            store.load().mapNotNull { (key, value) -> listOf(key, value.first, value.second).toPosition() }.toMap()
        )
    }
    LaunchedEffect(state) {
        snapshotFlow { state.snapshot() }
            .drop(1)
            .collect { positions ->
                store.save(
                    positions.entries.associate { (key, position) ->
                        key.name to
                            (position.side.name to position.height)
                    }
                )
            }
    }
    return state
}

data class FloatingAddAction(val label: String, val onClick: () -> Unit)

// A floating button of a screen: its place, its icon and what it does
data class FloatingButtonSpec(
    val key: FloatingButtonKey,
    @param:DrawableRes val iconRes: Int,
    val label: String,
    val onClick: () -> Unit
)

// Menu and add buttons of the main screens
@Composable
fun MainFloatingButtons(
    state: FloatingButtonsState,
    menuItems: List<MainMenuItem>,
    modifier: Modifier = Modifier,
    addAction: FloatingAddAction? = null
) {
    FloatingButtons(
        state = state,
        buttons = listOfNotNull(
            addAction?.let { FloatingButtonSpec(FloatingButtonKey.ADD, R.drawable.ic_add, it.label, it.onClick) }
        ),
        modifier = modifier,
        menuItems = menuItems
    )
}

// Floating buttons that can be dragged anywhere. Once released, a button sticks
// to the closest side with the usual margin, and never covers another one.
// With menuItems, a menu button is added: it unfolds upwards in the lower half
// of the screen, downwards in the upper half.
@Composable
fun FloatingButtons(
    state: FloatingButtonsState,
    buttons: List<FloatingButtonSpec>,
    modifier: Modifier = Modifier,
    menuItems: List<MainMenuItem>? = null
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val area = with(density) {
            FloatingButtonArea(
                width = constraints.maxWidth.toFloat(),
                height = constraints.maxHeight.toFloat(),
                margin = ButtonMargin.toPx(),
                buttonSize = ButtonSize.toPx(),
                gap = ButtonGap.toPx()
            )
        }
        // Places in order: the menu first, then each button away from those already placed
        val keys = listOfNotNull(FloatingButtonKey.MENU.takeIf { menuItems != null }) + buttons.map { it.key }
        val placed = mutableMapOf<FloatingButtonKey, FloatingButtonPosition>()
        keys.forEach { key -> placed[key] = area.keepApart(state[key], placed.values.toList()) }
        fun othersThan(key: FloatingButtonKey) = placed.filterKeys { it != key }.values.toList()
        fun topLeft(position: FloatingButtonPosition) = Offset(area.x(position.side), area.y(position))

        // While the menu is open, the buttons under its entries step aside;
        // they go back to their place when it closes
        val menuPosition = placed[FloatingButtonKey.MENU]
        val shown = if (expanded && menuItems != null && menuPosition != null) {
            val entries = menuItems.size
            val length = with(density) { (MenuEntryHeight * entries + ButtonGap * (entries - 1)).toPx() }
            area.clearMenu(
                menu = menuPosition,
                menuLength = length,
                upwards = menuPosition.height < HALF,
                buttons = placed.filterKeys { it != FloatingButtonKey.MENU }
            )
        } else {
            placed
        }

        buttons.forEach { button ->
            val position = shown.getValue(button.key)
            // Keyed: a button that appears or disappears does not take the place of another
            key(button.key) {
                DraggableButton(
                    target = topLeft(position),
                    onDragStart = { expanded = false },
                    onDrop = { dropped -> state[button.key] = area.drop(dropped.x, dropped.y, othersThan(button.key)) }
                ) {
                    FloatingActionButton(onClick = button.onClick) {
                        Icon(painter = painterResource(button.iconRes), contentDescription = button.label)
                    }
                }
            }
        }

        if (menuItems != null) {
            val menu = placed.getValue(FloatingButtonKey.MENU)
            val menuTopLeft = topLeft(menu)
            if (expanded) {
                MenuEntries(
                    items = menuItems,
                    side = menu.side,
                    anchor = menuTopLeft,
                    buttonSize = with(density) { ButtonSize.toPx() },
                    gap = with(density) { ButtonGap.toPx() },
                    unfoldUpwards = menu.height < HALF,
                    onItemClick = { item ->
                        expanded = false
                        item.onClick()
                    }
                )
            }
            DraggableButton(
                target = menuTopLeft,
                onDragStart = { expanded = false },
                onDrop = { dropped ->
                    state[FloatingButtonKey.MENU] = area.drop(dropped.x, dropped.y, othersThan(FloatingButtonKey.MENU))
                }
            ) {
                FloatingActionButton(onClick = { expanded = !expanded }) {
                    Icon(
                        painter = painterResource(if (expanded) R.drawable.ic_close else R.drawable.ic_menu),
                        contentDescription = stringResource(if (expanded) R.string.menu_close else R.string.menu_open)
                    )
                }
            }
        }
    }
}

// Follows the finger while dragged, then slides to target, its resting place
@Composable
private fun DraggableButton(
    target: Offset,
    onDragStart: () -> Unit,
    onDrop: (Offset) -> Unit,
    content: @Composable () -> Unit
) {
    val offset = remember { Animatable(target, Offset.VectorConverter) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    val scope = rememberCoroutineScope()
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrop by rememberUpdatedState(onDrop)
    val isDragging = dragPosition != null

    LaunchedEffect(target, isDragging) {
        if (!isDragging) offset.animateTo(target)
    }

    fun release() {
        val dropped = dragPosition ?: return
        scope.launch {
            offset.snapTo(dropped)
            currentOnDrop(dropped)
            dragPosition = null
        }
    }

    Box(
        modifier = Modifier
            .offset { (dragPosition ?: offset.value).toIntOffset() }
            .zIndex(if (isDragging) 1f else 0f)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        dragPosition = offset.value
                        currentOnDragStart()
                    },
                    onDragEnd = { release() },
                    onDragCancel = { release() },
                    onDrag = { change, amount ->
                        change.consume()
                        dragPosition = dragPosition?.plus(amount)
                    }
                )
            }
    ) {
        content()
    }
}

private fun Offset.toIntOffset(): IntOffset = IntOffset(x.roundToInt(), y.roundToInt())

// The destinations of the menu, stacked above or below the button, on its side
@Composable
private fun MenuEntries(
    items: List<MainMenuItem>,
    side: ButtonSide,
    anchor: Offset,
    buttonSize: Float,
    gap: Float,
    unfoldUpwards: Boolean,
    onItemClick: (MainMenuItem) -> Unit
) {
    Column(
        modifier = Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            val x = if (side == ButtonSide.END) anchor.x + buttonSize - placeable.width else anchor.x
            val y = if (unfoldUpwards) anchor.y - gap - placeable.height else anchor.y + buttonSize + gap
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeable.place(x.roundToInt(), y.roundToInt())
            }
        },
        horizontalAlignment = if (side == ButtonSide.END) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(ButtonGap)
    ) {
        items.forEach { item ->
            MainMenuEntry(item = item, labelFirst = side == ButtonSide.END, onClick = { onItemClick(item) })
        }
    }
}
