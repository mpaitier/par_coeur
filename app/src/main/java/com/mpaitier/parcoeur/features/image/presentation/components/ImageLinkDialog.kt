package com.mpaitier.parcoeur.features.image.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.domain.entities.isValidImageLink

private val PREVIEW_HEIGHT = 160.dp

// Asks for the address of an image on the web. The image is loaded as it is
// typed: it can only be added once it shows, since the app displays it the same way.
@Composable
fun ImageLinkDialog(onConfirm: (url: String) -> Unit, onDismiss: () -> Unit) {
    var link by rememberSaveable { mutableStateOf("") }
    val url = link.trim()
    // A new address starts a new load
    var state by remember(url) { mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty) }
    val focus = remember { FocusRequester() }
    val isValid = isValidImageLink(url)
    val loaded = isValid && state is AsyncImagePainter.State.Success

    LaunchedEffect(Unit) { focus.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.image_link_title), modifier = Modifier.weight(1f))
                ImageHostingInfoButton()
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus),
                    label = { Text(text = stringResource(R.string.image_link_label)) },
                    placeholder = { Text(text = "https://") },
                    singleLine = true,
                    isError = link.isNotBlank() && !isValid,
                    supportingText = if (link.isNotBlank() && !isValid) {
                        { Text(text = stringResource(R.string.image_link_invalid)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done)
                )
                if (isValid) {
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PREVIEW_HEIGHT),
                        contentScale = ContentScale.Fit,
                        onState = { state = it }
                    )
                    when (state) {
                        is AsyncImagePainter.State.Error -> Text(
                            text = stringResource(R.string.image_link_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )

                        is AsyncImagePainter.State.Success -> Unit

                        else -> Text(
                            text = stringResource(R.string.image_link_loading),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(url) }, enabled = loaded) {
                Text(text = stringResource(R.string.action_validate))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}
