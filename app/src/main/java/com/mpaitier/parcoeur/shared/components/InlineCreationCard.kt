package com.mpaitier.parcoeur.shared.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// Card of an item being created, straight in its list: the name is typed in place,
// the check validates and the cross cancels (as does going back).
// leading is drawn before the field (the color of a course for instance),
// below under it (extra settings of the item).
@Composable
fun InlineCreationCard(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    leading: @Composable RowScope.() -> Unit = {},
    below: (@Composable ColumnScope.() -> Unit)? = null
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    BackHandler(onBack = onCancel)

    DashedOutline(color = MaterialTheme.colorScheme.primary, modifier = modifier.fillMaxWidth()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                leading()
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InlineField(
                            value = value,
                            onValueChange = onValueChange,
                            placeholder = placeholder,
                            focusRequester = focusRequester,
                            onConfirm = onConfirm,
                            onCancel = onCancel
                        )
                    }
                    below?.invoke(this)
                }
            }
        }
    }
}

@Composable
private fun RowScope.InlineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    focusRequester: FocusRequester,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .weight(1f)
            .padding(start = 4.dp)
            .focusRequester(focusRequester),
        placeholder = { Text(text = placeholder) },
        textStyle = MaterialTheme.typography.titleMedium,
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
    IconButton(onClick = onConfirm, enabled = value.isNotBlank()) {
        Icon(
            painter = painterResource(R.drawable.ic_check),
            contentDescription = stringResource(R.string.action_validate),
            tint = if (value.isNotBlank()) MaterialTheme.colorScheme.primary else Color.Unspecified
        )
    }
    IconButton(onClick = onCancel, modifier = Modifier.padding(end = 4.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.action_cancel)
        )
    }
}
