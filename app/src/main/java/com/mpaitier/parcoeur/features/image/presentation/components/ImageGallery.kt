package com.mpaitier.parcoeur.features.image.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.domain.entities.ElementImage

private const val THUMBNAIL_RATIO = 4f / 3f

// The images of a definition or of a flashcard question, in a row that
// scrolls sideways. Each one is shown whole in its box, never cropped. A tap
// opens the image in full screen.
@Composable
fun ImageGallery(images: List<ElementImage>, modifier: Modifier = Modifier, height: Dp = 120.dp) {
    if (images.isEmpty()) return
    var openedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        images.forEachIndexed { index, image ->
            ImageThumbnail(
                model = image.url,
                contentDescription = stringResource(R.string.image_description, index + 1),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(height)
                    .width(height * THUMBNAIL_RATIO)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { openedIndex = index }
            )
        }
    }

    openedIndex?.let { index ->
        ImageViewerDialog(
            images = images,
            initialIndex = index.coerceIn(images.indices),
            onDismiss = { openedIndex = null }
        )
    }
}
