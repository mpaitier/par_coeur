package com.mpaitier.parcoeur.features.update.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.update.domain.entities.UpdateStatus
import com.mpaitier.parcoeur.features.update.presentation.viewmodels.AppUpdateViewModel

// Shows the app, unless this version no longer works with the data online:
// then a window that cannot be closed only leads to the store. An optional
// update is offered once, over the app, until "Later".
@Composable
fun AppUpdateGate(
    viewModel: AppUpdateViewModel = viewModel(factory = AppUpdateViewModel.Factory),
    content: @Composable () -> Unit
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val offerDismissed by viewModel.offerDismissed.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    // Checked again when the app comes back to the foreground
    LifecycleStartEffect(viewModel) {
        viewModel.check()
        onStopOrDispose { }
    }

    val current = status
    if (current is UpdateStatus.Required) {
        // Nothing of the app behind the window
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { }
        UpdateRequiredDialog(
            versionName = current.versionName,
            onUpdate = { openUpdatePage(uriHandler, current.updateUrl) }
        )
        return
    }
    content()
    if (current is UpdateStatus.Available && !offerDismissed) {
        UpdateAvailableDialog(
            versionName = current.versionName,
            onUpdate = {
                viewModel.dismissOffer()
                openUpdatePage(uriHandler, current.updateUrl)
            },
            onLater = viewModel::dismissOffer
        )
    }
}

@Composable
private fun UpdateRequiredDialog(versionName: String, onUpdate: () -> Unit) {
    AlertDialog(
        onDismissRequest = { },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text(text = stringResource(R.string.update_required_title)) },
        text = { Text(text = stringResource(R.string.update_required_message, versionLabel(versionName))) },
        confirmButton = {
            Button(onClick = onUpdate) { Text(text = stringResource(R.string.update_action)) }
        }
    )
}

@Composable
private fun UpdateAvailableDialog(versionName: String, onUpdate: () -> Unit, onLater: () -> Unit) {
    AlertDialog(
        onDismissRequest = onLater,
        title = { Text(text = stringResource(R.string.update_available_title)) },
        text = { Text(text = stringResource(R.string.update_available_message, versionLabel(versionName))) },
        confirmButton = {
            TextButton(onClick = onUpdate) { Text(text = stringResource(R.string.update_action)) }
        },
        dismissButton = {
            TextButton(onClick = onLater) { Text(text = stringResource(R.string.update_later)) }
        }
    )
}

// "0.5.0-beta.1", or "la plus récente" when the server gives no name
@Composable
fun versionLabel(versionName: String): String = versionName.ifBlank { stringResource(R.string.update_latest_version) }

// The store page, or the address given by the server
fun openUpdatePage(uriHandler: UriHandler, url: String) {
    try {
        uriHandler.openUri(url)
    } catch (_: IllegalArgumentException) {
        // No app can open the address: the dialog stays
    }
}
