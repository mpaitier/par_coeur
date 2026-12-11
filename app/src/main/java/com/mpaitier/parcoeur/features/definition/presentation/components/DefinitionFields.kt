package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownTextField

// Term and content fields, shared by the creation screen and the edit mode of a definition.
// The content is written in Markdown.
// termFocusRequester lets the creation screen put the cursor back in the term.
@Composable
fun DefinitionFields(
    term: String,
    onTermChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    termFocusRequester: FocusRequester? = null
) {
    OutlinedTextField(
        value = term,
        onValueChange = onTermChange,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (termFocusRequester != null) Modifier.focusRequester(termFocusRequester) else Modifier),
        label = { Text(text = stringResource(R.string.definition_term_label)) },
        singleLine = true
    )
    MarkdownTextField(
        value = content,
        onValueChange = onContentChange,
        modifier = Modifier.fillMaxWidth(),
        label = stringResource(R.string.definition_content_label)
    )
}
