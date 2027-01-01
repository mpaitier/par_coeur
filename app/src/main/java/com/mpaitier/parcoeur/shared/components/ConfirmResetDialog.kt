package com.mpaitier.parcoeur.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// Confirmation of a reset: the button has to be held for two seconds
@Composable
fun ConfirmResetDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ResetDialog(
        title = title,
        message = message,
        onDismiss = onDismiss,
        startButton = { modifier -> CancelButton(onClick = onDismiss, modifier = modifier) },
        endButton = { modifier ->
            HoldButton(text = stringResource(R.string.action_reset), onHeld = onConfirm, modifier = modifier)
        }
    )
}

// Last question before a large reset. The buttons have swapped places: pressing
// again where the first dialog was confirmed cancels.
@Composable
fun FinalResetDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ResetDialog(
        title = title,
        message = message,
        onDismiss = onDismiss,
        startButton = { modifier ->
            ResetDialogButton(
                text = stringResource(R.string.action_reset),
                color = MaterialTheme.colorScheme.error,
                onClick = onConfirm,
                modifier = modifier
            )
        },
        endButton = { modifier -> CancelButton(onClick = onDismiss, modifier = modifier) }
    )
}

// Both buttons take half of the width: their places do not depend on their texts
@Composable
private fun ResetDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    startButton: @Composable (Modifier) -> Unit,
    endButton: @Composable (Modifier) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                startButton(Modifier.weight(1f))
                endButton(Modifier.weight(1f))
            }
        }
    )
}

@Composable
private fun CancelButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ResetDialogButton(
        text = stringResource(R.string.action_cancel),
        color = MaterialTheme.colorScheme.primary,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun ResetDialogButton(text: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(text = text, color = color, textAlign = TextAlign.Center)
    }
}
