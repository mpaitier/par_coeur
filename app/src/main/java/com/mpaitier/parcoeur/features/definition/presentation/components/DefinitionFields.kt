package com.mpaitier.parcoeur.features.definition.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mpaitier.parcoeur.R

// Term and content fields, shared by the creation screen and the edit mode of a definition
@Composable
fun DefinitionFields(term: String, onTermChange: (String) -> Unit, content: String, onContentChange: (String) -> Unit) {
    OutlinedTextField(
        value = term,
        onValueChange = onTermChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.definition_term_label)) },
        singleLine = true
    )
    OutlinedTextField(
        value = content,
        onValueChange = onContentChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.definition_content_label)) },
        minLines = 6
    )
}
