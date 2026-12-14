package com.mpaitier.parcoeur.features.image.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.image.domain.entities.ImageLimits

// (i) button next to the images: explains how to put an image on a free host
// and paste its link, which does not count in the limit of imported images
@Composable
fun ImageHostingInfoButton(modifier: Modifier = Modifier) {
    var showInfo by rememberSaveable { mutableStateOf(false) }

    IconButton(onClick = { showInfo = true }, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_info),
            contentDescription = stringResource(R.string.image_hosting_title),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(text = stringResource(R.string.image_hosting_title)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = stringResource(R.string.image_hosting_intro, ImageLimits.MAX_UPLOADS_PER_USER))
                    Text(text = stringResource(R.string.image_hosting_postimages))
                    Text(text = stringResource(R.string.image_hosting_imgbb))
                    Text(
                        text = stringResource(R.string.image_hosting_direct_link),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) {
                    Text(text = stringResource(R.string.image_hosting_ok))
                }
            }
        )
    }
}
