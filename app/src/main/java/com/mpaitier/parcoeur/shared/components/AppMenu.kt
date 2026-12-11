package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Drop-down menu with the rounded look of the app
@Composable
fun AppDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content
        )
    }
}

// Rounded entry of an AppDropdownMenu. The selected entry is filled with the light main color,
// a destructive one (delete) is written in red. trailingIconRes is drawn after the text (the
// direction of a sort), read by screen readers as trailingIconDescription.
@Composable
fun AppMenuItem(
    text: String,
    onClick: () -> Unit,
    @DrawableRes iconRes: Int? = null,
    selected: Boolean = false,
    destructive: Boolean = false,
    @DrawableRes trailingIconRes: Int? = null,
    trailingIconDescription: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val contentColor = when {
        destructive -> colors.error
        selected -> colors.onPrimaryContainer
        else -> colors.onSurface
    }
    Row(
        modifier = Modifier
            .widthIn(min = 168.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(20.dp),
                tint = contentColor
            )
        }
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else null
        )
        if (trailingIconRes != null) {
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(trailingIconRes),
                contentDescription = trailingIconDescription,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(20.dp),
                tint = contentColor
            )
        }
    }
}
