package com.mpaitier.parcoeur.shared.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// "Dans la librairie" when the item is really shared, "Privé" when it was
// made private itself. Nothing when it is public but its parent is not:
// it simply follows the parent. iconOnly keeps the globe or the lock alone,
// for small cards; the text is then read by screen readers only.
@Composable
fun VisibilityLabel(isShared: Boolean, isPublic: Boolean, modifier: Modifier = Modifier, iconOnly: Boolean = false) {
    val (iconRes, textRes) = when {
        isShared -> R.drawable.ic_public to R.string.visibility_shared
        !isPublic -> R.drawable.ic_lock to R.string.visibility_private
        else -> return
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = if (iconOnly) stringResource(textRes) else null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        if (!iconOnly) {
            Text(
                text = stringResource(textRes),
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Menu action that switches between public and private
@Composable
fun visibilityAction(isPublic: Boolean, onToggle: () -> Unit): ItemAction = ItemAction(
    text = stringResource(if (isPublic) R.string.visibility_make_private else R.string.visibility_make_public),
    iconRes = if (isPublic) R.drawable.ic_lock else R.drawable.ic_public,
    onClick = onToggle
)
