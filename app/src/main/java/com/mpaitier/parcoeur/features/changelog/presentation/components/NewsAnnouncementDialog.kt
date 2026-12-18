package com.mpaitier.parcoeur.features.changelog.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.changelog.presentation.viewmodels.NewsAnnouncementViewModel

// Once per phone, for the versions that announce it: where to read what
// changed. "Voir les nouveautés" opens the tab, "Plus tard" only closes.
@Composable
fun NewsAnnouncementDialog(
    onOpenNews: () -> Unit,
    viewModel: NewsAnnouncementViewModel = viewModel(factory = NewsAnnouncementViewModel.Factory)
) {
    val visible by viewModel.visible.collectAsStateWithLifecycle()
    if (!visible) return

    AlertDialog(
        onDismissRequest = viewModel::dismiss,
        title = { Text(text = stringResource(R.string.news_announcement_title)) },
        text = { Text(text = stringResource(R.string.news_announcement_message)) },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.dismiss()
                    onOpenNews()
                }
            ) { Text(text = stringResource(R.string.news_announcement_open)) }
        },
        dismissButton = {
            TextButton(onClick = viewModel::dismiss) { Text(text = stringResource(R.string.news_announcement_later)) }
        }
    )
}
