package com.mpaitier.parcoeur.features.settings.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.settings.domain.entities.AppSettings
import com.mpaitier.parcoeur.features.settings.domain.entities.ThemeMode
import com.mpaitier.parcoeur.features.settings.presentation.viewmodels.SettingsViewModel
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.rememberFloatingButtonsState
import com.mpaitier.parcoeur.shared.components.rememberNotificationPermissionRequest

@Composable
fun SettingsScreen(
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    SettingsContent(
        settings = settings,
        accountEmail = user?.email,
        onCoursesClick = onCoursesClick,
        onCalendarClick = onCalendarClick,
        floatingButtons = floatingButtons,
        onThemeModeChange = viewModel::setThemeMode,
        onNotificationsChange = { enabled ->
            viewModel.setNotificationsEnabled(enabled)
            // Turning reminders on is useless without the Android permission
            if (enabled) requestNotificationPermission()
        },
        onSignOut = viewModel::signOut
    )
}

@Composable
private fun SettingsContent(
    settings: AppSettings,
    accountEmail: String?,
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onThemeModeChange: (ThemeMode) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.settings_title)) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionTitle(text = stringResource(R.string.settings_appearance))
                Column(modifier = Modifier.selectableGroup()) {
                    ThemeMode.entries.forEach { mode ->
                        ThemeOption(
                            label = themeLabel(mode),
                            selected = mode == settings.themeMode,
                            onClick = { onThemeModeChange(mode) }
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SectionTitle(text = stringResource(R.string.settings_notifications))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_reminders),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.settings_reminders_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = settings.notificationsEnabled, onCheckedChange = onNotificationsChange)
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                SectionTitle(text = stringResource(R.string.settings_account))
                accountEmail?.let {
                    Text(
                        text = it,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                OutlinedButton(onClick = onSignOut, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(text = stringResource(R.string.settings_sign_out))
                }
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.SETTINGS,
                    onCoursesClick = onCoursesClick,
                    onCalendarClick = onCalendarClick,
                    onSettingsClick = {}
                )
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

// The whole row is clickable, not only the radio button
@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = label, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun themeLabel(mode: ThemeMode): String = stringResource(
    when (mode) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }
)

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    ParCoeurTheme {
        SettingsContent(
            settings = AppSettings(),
            accountEmail = "me@example.com",
            onCoursesClick = {},
            onCalendarClick = {},
            floatingButtons = rememberFloatingButtonsState(),
            onThemeModeChange = {},
            onNotificationsChange = {},
            onSignOut = {}
        )
    }
}
