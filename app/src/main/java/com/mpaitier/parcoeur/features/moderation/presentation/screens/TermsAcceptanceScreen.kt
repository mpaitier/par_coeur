package com.mpaitier.parcoeur.features.moderation.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.moderation.presentation.components.TermsText
import com.mpaitier.parcoeur.features.moderation.presentation.viewmodels.TermsViewModel
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// Shown before anything else to a new account, and to everyone when the terms
// change. It cannot be skipped: the only ways out are to accept or to sign out.
@Composable
fun TermsAcceptanceScreen(viewModel: TermsViewModel = viewModel(factory = TermsViewModel.Factory)) {
    TermsAcceptanceContent(onAccept = viewModel::accept, onSignOut = viewModel::signOut)
}

@Composable
private fun TermsAcceptanceContent(onAccept: () -> Unit, onSignOut: () -> Unit) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.terms_title)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.terms_acceptance_intro),
                    style = MaterialTheme.typography.bodyLarge
                )
                TermsText()
            }
            HorizontalDivider()
            // The buttons stay visible while the text scrolls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(onClick = onAccept, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.terms_accept))
                }
                TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Text(text = stringResource(R.string.settings_sign_out))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TermsAcceptancePreview() {
    ParCoeurTheme {
        TermsAcceptanceContent(onAccept = {}, onSignOut = {})
    }
}
