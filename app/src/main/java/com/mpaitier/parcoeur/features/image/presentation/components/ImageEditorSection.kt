package com.mpaitier.parcoeur.features.image.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage
import com.mpaitier.parcoeur.features.image.domain.entities.ImageInput
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits
import com.mpaitier.parcoeur.features.image.domain.entities.ImageOrigin
import com.mpaitier.parcoeur.features.image.domain.entities.ImageQuota

private val THUMBNAIL_SIZE = 88.dp
private val REMOVE_BUTTON_SIZE = 28.dp
private val REMOVE_ICON_SIZE = 16.dp
private const val REMOVE_BACKGROUND_ALPHA = 0.8f

// The images of an element being written: thumbnails that can be removed and
// a button to add one from a link or from the device. The files picked on the
// device are only sent when the element is saved.
// quota is where the user stands before this editor is saved; original holds
// the images the element had when the editor opened.
@Composable
fun ImageEditorSection(
    images: List<ImageInput>,
    onImagesChange: (List<ImageInput>) -> Unit,
    quota: ImageQuota,
    original: List<ElementImage>,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.image_section_title),
    enabled: Boolean = true
) {
    val currentImages by rememberUpdatedState(images)
    val currentOnImagesChange by rememberUpdatedState(onImagesChange)
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showLinkDialog by rememberSaveable { mutableStateOf(false) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) currentOnImagesChange(currentImages + ImageInput.Device(uri.toString()))
    }

    val quotaAfter = quota.afterSave(original, images)
    val isFull = images.size >= ImageLimits.MAX_PER_ELEMENT

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (images.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.image_count, images.size, ImageLimits.MAX_PER_ELEMENT),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                TextButton(onClick = { showMenu = true }, enabled = enabled && !isFull) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add_photo),
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(text = stringResource(R.string.image_add))
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.image_add_link)) },
                        leadingIcon = {
                            Icon(painter = painterResource(R.drawable.ic_link), contentDescription = null)
                        },
                        onClick = {
                            showMenu = false
                            showLinkDialog = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(text = stringResource(R.string.image_add_device)) },
                        leadingIcon = {
                            Icon(painter = painterResource(R.drawable.ic_image), contentDescription = null)
                        },
                        enabled = !quotaAfter.isWeekReached && !quotaAfter.isStorageFull,
                        onClick = {
                            showMenu = false
                            pickImage.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        if (images.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                images.forEachIndexed { index, image ->
                    EditableThumbnail(
                        image = image,
                        description = stringResource(R.string.image_description, index + 1),
                        enabled = enabled,
                        onRemove = { onImagesChange(images.filterIndexed { i, _ -> i != index }) }
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when {
                    isFull -> stringResource(R.string.image_max_reached, ImageLimits.MAX_PER_ELEMENT)

                    quotaAfter.isStorageFull -> stringResource(R.string.image_storage_full, ImageLimits.MAX_STORED)

                    quotaAfter.isWeekReached ->
                        stringResource(R.string.image_week_reached, ImageLimits.MAX_SENT_PER_WEEK)

                    else -> stringResource(R.string.image_hint, quotaAfter.leftThisWeek, ImageLimits.MAX_SENT_PER_WEEK)
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ImageHostingInfoButton()
        }
    }

    if (showLinkDialog) {
        ImageLinkDialog(
            onConfirm = { url ->
                showLinkDialog = false
                onImagesChange(images + ImageInput.Existing(ElementImage(url = url, origin = ImageOrigin.LINK)))
            },
            onDismiss = { showLinkDialog = false }
        )
    }
}

@Composable
private fun EditableThumbnail(image: ImageInput, description: String, enabled: Boolean, onRemove: () -> Unit) {
    Box(modifier = Modifier.size(THUMBNAIL_SIZE)) {
        ImageThumbnail(
            model = image.displayModel,
            contentDescription = description,
            modifier = Modifier.size(THUMBNAIL_SIZE)
        )
        if (enabled) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(REMOVE_BUTTON_SIZE),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = REMOVE_BACKGROUND_ALPHA)
            ) {
                IconButton(onClick = onRemove) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.image_remove),
                        modifier = Modifier.size(REMOVE_ICON_SIZE)
                    )
                }
            }
        }
    }
}
