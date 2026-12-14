package com.mpaitier.parcoeur.features.moderation.presentation.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.moderation.presentation.components.TermsText
import com.mpaitier.parcoeur.shared.components.FloatingButtonsClearance
import com.mpaitier.parcoeur.shared.components.MainMenuFloatingButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

// The terms of use already accepted, opened from the settings
@Composable
fun TermsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.terms_title), onBack = onBack) }
    ) { padding ->
        TermsText(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, top = 16.dp, end = 24.dp, bottom = FloatingButtonsClearance)
        )
        MainMenuFloatingButton(modifier = Modifier.padding(padding))
    }
}
