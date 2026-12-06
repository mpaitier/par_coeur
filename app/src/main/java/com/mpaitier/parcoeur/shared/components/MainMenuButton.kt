package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

data class MainMenuItem(val label: String, @DrawableRes val iconRes: Int, val onClick: () -> Unit)

// Round button at the bottom right of the main screens. A tap unfolds the destinations
// above it (courses, calendar, settings), each with its label.
@Composable
fun MainMenuButton(items: List<MainMenuItem>, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (expanded) {
            items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = item.label,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    SmallFloatingActionButton(
                        onClick = {
                            expanded = false
                            item.onClick()
                        },
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                    ) {
                        Icon(painter = painterResource(item.iconRes), contentDescription = null)
                    }
                }
            }
        }
        FloatingActionButton(onClick = { expanded = !expanded }) {
            Icon(
                painter = painterResource(if (expanded) R.drawable.ic_close else R.drawable.ic_menu),
                contentDescription = stringResource(if (expanded) R.string.menu_close else R.string.menu_open)
            )
        }
    }
}

// The destinations of the main menu, in the same order on every screen
@Composable
fun mainMenuItems(
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit
): List<MainMenuItem> = listOf(
    MainMenuItem(
        label = stringResource(R.string.menu_courses),
        iconRes = R.drawable.ic_description,
        onClick = onCoursesClick
    ),
    MainMenuItem(
        label = stringResource(R.string.menu_calendar),
        iconRes = R.drawable.ic_event,
        onClick = onCalendarClick
    ),
    MainMenuItem(
        label = stringResource(R.string.menu_settings),
        iconRes = R.drawable.ic_settings,
        onClick = onSettingsClick
    )
)
