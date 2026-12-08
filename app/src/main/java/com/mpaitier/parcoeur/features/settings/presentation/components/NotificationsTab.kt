package com.mpaitier.parcoeur.features.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R

// Deadline reminders and vibrations: what the phone does to get the attention of the user
@Composable
fun NotificationsTab(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    vibrationsEnabled: Boolean,
    onVibrationsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsTabContent(modifier = modifier) {
        SettingsSection(title = stringResource(R.string.settings_reminders_section)) {
            SwitchRow(
                title = stringResource(R.string.settings_reminders),
                description = stringResource(R.string.settings_reminders_description),
                checked = notificationsEnabled,
                onCheckedChange = onNotificationsChange
            )
        }
        SettingsSection(title = stringResource(R.string.settings_vibrations_section)) {
            SwitchRow(
                title = stringResource(R.string.settings_vibrations),
                description = stringResource(R.string.settings_vibrations_description),
                checked = vibrationsEnabled,
                onCheckedChange = onVibrationsChange
            )
        }
    }
}

@Composable
private fun SwitchRow(title: String, description: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
