package com.mpaitier.parcoeur.features.library.presentation.components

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
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.shared.components.AppDropdownMenu
import com.mpaitier.parcoeur.shared.components.AppMenuItem

// "More" button of a library result: report the item or the user who shared
// it, or block that user. The author actions need their user id, missing only
// on very old entries.
@Composable
fun LibraryEntryMenu(
    entry: LibraryEntry,
    onReport: (ReportTarget) -> Unit,
    onBlockAuthor: () -> Unit,
    modifier: Modifier = Modifier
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
                text = stringResource(R.string.report_content),
                iconRes = R.drawable.ic_flag,
                onClick = {
                    expanded = false
                    onReport(ReportTarget.CONTENT)
                }
            )
            if (entry.ownerId.isNotBlank()) {
                AppMenuItem(
                    text = stringResource(R.string.report_author),
                    iconRes = R.drawable.ic_flag,
                    onClick = {
                        expanded = false
                        onReport(ReportTarget.AUTHOR)
                    }
                )
                AppMenuItem(
                    text = stringResource(R.string.library_block_author),
                    iconRes = R.drawable.ic_block,
                    destructive = true,
                    onClick = {
                        expanded = false
                        onBlockAuthor()
                    }
                )
            }
        }
    }
}
