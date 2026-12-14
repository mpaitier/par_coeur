package com.mpaitier.parcoeur.features.transfer.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R

// Buttons of the top bar of a chapter or a course: import a list (chapter
// only) and export. The arrow of the import goes in, the one of the export goes out.
@Composable
fun TransferButtons(exportDescription: String, onExport: () -> Unit, onImport: (() -> Unit)? = null) {
    if (onImport != null) {
        IconButton(onClick = onImport) {
            Icon(
                painter = painterResource(R.drawable.ic_download),
                contentDescription = stringResource(R.string.import_menu)
            )
        }
    }
    IconButton(onClick = onExport) {
        Icon(painter = painterResource(R.drawable.ic_upload), contentDescription = exportDescription)
    }
}
