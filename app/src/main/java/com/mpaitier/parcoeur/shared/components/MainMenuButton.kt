package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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

// One destination of the unfolded menu: its label and a small round button.
// labelFirst puts the label on the left, for a menu on the right of the screen.
@Composable
fun MainMenuEntry(item: MainMenuItem, labelFirst: Boolean, onClick: () -> Unit) {
    // The current screen is filled with the main color, the others stay light
    val colors = MaterialTheme.colorScheme
    val label: @Composable () -> Unit = {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = if (item.isCurrent) colors.primary else colors.surfaceContainerHigh,
            contentColor = if (item.isCurrent) colors.onPrimary else colors.onSurface,
            shadowElevation = 2.dp
        ) {
            Text(
                text = item.label,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (item.isCurrent) FontWeight.Bold else null
            )
        }
    }
    // The small button (40 dp) is centered on the main one (56 dp)
    val button: @Composable () -> Unit = {
        SmallFloatingActionButton(
            onClick = onClick,
            modifier = Modifier.padding(horizontal = 8.dp),
            containerColor = if (item.isCurrent) colors.primary else colors.primaryContainer,
            contentColor = if (item.isCurrent) colors.onPrimary else colors.onPrimaryContainer
        ) {
            Icon(painter = painterResource(item.iconRes), contentDescription = null)
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (labelFirst) {
            label()
            button()
        } else {
            button()
            label()
        }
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
