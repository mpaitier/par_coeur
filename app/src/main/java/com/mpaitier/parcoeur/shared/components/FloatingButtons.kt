package com.mpaitier.parcoeur.shared.components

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val ButtonMargin = 16.dp
private val ButtonSize = 56.dp
private val ButtonGap = 12.dp
private const val HALF = 0.5f

// Positions of the menu and add buttons, shared by the main screens
@Stable
class FloatingButtonsState(menu: FloatingButtonPosition, add: FloatingButtonPosition) {
    var menu by mutableStateOf(menu)
    var add by mutableStateOf(add)

    companion object {
        val Saver: Saver<FloatingButtonsState, Any> = listSaver(
            save = { listOf(it.menu.side.name, it.menu.height, it.add.side.name, it.add.height) },
            restore = { values ->
                FloatingButtonsState(
                    menu = FloatingButtonPosition(ButtonSide.valueOf(values[0] as String), values[1] as Float),
                    add = FloatingButtonPosition(ButtonSide.valueOf(values[2] as String), values[3] as Float)
                )
            }
        )
    }
}

// Menu at the bottom right, add button at the bottom left, as before
@Composable
fun rememberFloatingButtonsState(): FloatingButtonsState = rememberSaveable(saver = FloatingButtonsState.Saver) {
    FloatingButtonsState(
        menu = FloatingButtonPosition(ButtonSide.END, 0f),
        add = FloatingButtonPosition(ButtonSide.START, 0f)
    )
}

data class FloatingAddAction(val label: String, val onClick: () -> Unit)

// Menu and add buttons that can be dragged anywhere. Once released, a button sticks
// to the closest side with the usual margin, and never covers the other one.
// The menu unfolds upwards in the lower half of the screen, downwards in the upper half.
@Composable
fun MainFloatingButtons(
    state: FloatingButtonsState,
    menuItems: List<MainMenuItem>,
    modifier: Modifier = Modifier,
    addAction: FloatingAddAction? = null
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
        val menu = state.menu
        val add = area.keepApart(state.add, menu)
        val menuTopLeft = Offset(area.x(menu.side), area.y(menu))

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

        if (addAction != null) {
            DraggableButton(
                target = Offset(area.x(add.side), area.y(add)),
                onDragStart = { expanded = false },
                onDrop = { dropped -> state.add = area.drop(dropped.x, dropped.y, other = state.menu) }
            ) {
                FloatingActionButton(onClick = addAction.onClick) {
                    Icon(painter = painterResource(R.drawable.ic_add), contentDescription = addAction.label)
                }
            }
        }

        DraggableButton(
            target = menuTopLeft,
            onDragStart = { expanded = false },
            onDrop = { dropped ->
                state.menu = area.drop(dropped.x, dropped.y, other = if (addAction != null) add else null)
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items.forEach { item ->
            MainMenuEntry(item = item, labelFirst = side == ButtonSide.END, onClick = { onItemClick(item) })
        }
    }
}
