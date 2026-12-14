package com.mpaitier.parcoeur.features.transfer.presentation.components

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
import com.mpaitier.parcoeur.shared.components.AppDropdownMenu
import com.mpaitier.parcoeur.shared.components.AppMenuItem

// Menu of the top bar of a chapter or a course: import a list (chapter only) and export
@Composable
fun TransferMenu(
    exportLabel: String,
    onExport: () -> Unit,
    modifier: Modifier = Modifier,
    onImport: (() -> Unit)? = null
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
            if (onImport != null) {
                AppMenuItem(
                    text = stringResource(R.string.import_menu),
                    iconRes = R.drawable.ic_upload,
                    onClick = {
                        expanded = false
                        onImport()
                    }
                )
            }
            AppMenuItem(
                text = exportLabel,
                iconRes = R.drawable.ic_download,
                onClick = {
                    expanded = false
                    onExport()
                }
            )
        }
    }
}
