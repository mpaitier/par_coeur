package com.mpaitier.parcoeur.shared.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R

// Action added between "edit" and "delete"
data class ItemAction(val text: String, @param:DrawableRes val iconRes: Int, val onClick: () -> Unit)

// "More" button of a list item, with an edit action, the extra actions and a delete action
@Composable
fun ItemActionsMenu(
    editLabel: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    extraActions: List<ItemAction> = emptyList()
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.action_more)
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppMenuItem(
                text = editLabel,
                iconRes = R.drawable.ic_edit,
                onClick = {
                    expanded = false
                    onEdit()
                }
            )
            extraActions.forEach { action ->
                AppMenuItem(
                    text = action.text,
                    iconRes = action.iconRes,
                    onClick = {
                        expanded = false
                        action.onClick()
                    }
                )
            }
            AppMenuItem(
                text = stringResource(R.string.action_delete),
                iconRes = R.drawable.ic_delete,
                destructive = true,
                onClick = {
                    expanded = false
                    onDelete()
                }
            )
        }
    }
}
