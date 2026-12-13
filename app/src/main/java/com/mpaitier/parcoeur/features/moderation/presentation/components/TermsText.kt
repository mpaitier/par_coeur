package com.mpaitier.parcoeur.features.moderation.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText

// The terms of use, written in Markdown in res/raw/terms_of_use.md
@Composable
fun TermsText(modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val markdown = remember(resources) {
        resources.openRawResource(R.raw.terms_of_use).bufferedReader().use { it.readText() }
    }
    MarkdownText(markdown = markdown, modifier = modifier)
}
