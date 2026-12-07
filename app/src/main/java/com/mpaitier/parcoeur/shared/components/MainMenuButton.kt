package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// The screens reached from the main menu
enum class MainDestination {
    COURSES,
    CALENDAR,
    LIBRARY,
    SETTINGS
}

// isCurrent marks the screen the user is already on
data class MainMenuItem(
    val label: String,
    @DrawableRes val iconRes: Int,
    val isCurrent: Boolean,
    val onClick: () -> Unit
)

// One destination of the unfolded menu: its label joined to its icon by a
// narrow neck, all in one clickable shape. labelFirst puts the label on the
// left, for a menu on the right of the screen.
@Composable
fun MainMenuEntry(item: MainMenuItem, labelFirst: Boolean, onClick: () -> Unit) {
    // The current screen is filled with the main color, the others stay light
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        // The icon (48 dp) is centered on the main button (56 dp)
        modifier = Modifier.padding(horizontal = 4.dp),
        shape = remember(labelFirst) { MenuEntryShape(iconFirst = !labelFirst) },
        color = if (item.isCurrent) colors.primary else colors.primaryContainer,
        contentColor = if (item.isCurrent) colors.onPrimary else colors.onPrimaryContainer,
        shadowElevation = 3.dp
    ) {
        val label: @Composable () -> Unit = {
            Text(
                text = item.label,
                modifier = Modifier.padding(horizontal = 14.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (item.isCurrent) FontWeight.Bold else null
            )
        }
        val icon: @Composable () -> Unit = {
            Box(modifier = Modifier.size(MenuEntryIconSize), contentAlignment = Alignment.Center) {
                Icon(painter = painterResource(item.iconRes), contentDescription = null)
            }
        }
        Row(modifier = Modifier.height(MenuEntryIconSize), verticalAlignment = Alignment.CenterVertically) {
            if (labelFirst) {
                label()
                Spacer(modifier = Modifier.width(MenuEntryNeckWidth))
                icon()
            } else {
                icon()
                Spacer(modifier = Modifier.width(MenuEntryNeckWidth))
                label()
            }
        }
    }
}

private val MenuEntryIconSize = 48.dp

// Height of one entry of the unfolded menu, used to move the other buttons away
internal val MenuEntryHeight = MenuEntryIconSize
private val MenuEntryNeckWidth = 10.dp
private val MenuEntryNeckHeight = 18.dp
private val MenuEntryLabelHeight = 36.dp
private val MenuEntryCorner = 14.dp

// Label box, neck and icon box drawn as one outline, so the shadow and the
// ripple cover the whole entry
private class MenuEntryShape(private val iconFirst: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val icon = MenuEntryIconSize.toPx()
            val neck = MenuEntryNeckWidth.toPx()
            val labelHeight = MenuEntryLabelHeight.toPx()
            val corner = CornerRadius(MenuEntryCorner.toPx())
            val labelWidth = size.width - icon - neck
            val iconLeft = if (iconFirst) 0f else size.width - icon
            val labelLeft = if (iconFirst) icon + neck else 0f
            val neckLeft = if (iconFirst) icon else labelWidth
            val path = Path().apply {
                addRoundRect(RoundRect(Rect(iconLeft, 0f, iconLeft + icon, size.height), corner))
                addRoundRect(
                    RoundRect(
                        Rect(
                            labelLeft,
                            (size.height - labelHeight) / 2,
                            labelLeft + labelWidth,
                            (size.height + labelHeight) / 2
                        ),
                        corner
                    )
                )
                val neckHeight = MenuEntryNeckHeight.toPx()
                // Slightly wider than the gap so the three parts overlap
                addRect(
                    Rect(
                        neckLeft - 1f,
                        (size.height - neckHeight) / 2,
                        neckLeft + neck + 1f,
                        (size.height + neckHeight) / 2
                    )
                )
            }
            Outline.Generic(path)
        }
}

// The destinations of the main menu, in the same order on every screen.
// Choosing the current screen only closes the menu.
@Composable
fun mainMenuItems(
    current: MainDestination,
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit
): List<MainMenuItem> = listOf(
    MainMenuItem(
        label = stringResource(R.string.menu_courses),
        iconRes = R.drawable.ic_description,
        isCurrent = current == MainDestination.COURSES,
        onClick = onCoursesClick
    ),
    MainMenuItem(
        label = stringResource(R.string.menu_calendar),
        iconRes = R.drawable.ic_event,
        isCurrent = current == MainDestination.CALENDAR,
        onClick = onCalendarClick
    ),
    MainMenuItem(
        label = stringResource(R.string.menu_library),
        iconRes = R.drawable.ic_menu_book,
        isCurrent = current == MainDestination.LIBRARY,
        onClick = onLibraryClick
    ),
    MainMenuItem(
        label = stringResource(R.string.menu_settings),
        iconRes = R.drawable.ic_settings,
        isCurrent = current == MainDestination.SETTINGS,
        onClick = onSettingsClick
    )
)
