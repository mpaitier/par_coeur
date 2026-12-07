package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.definition.presentation.components.DefinitionFields
import com.mpaitier.parcoeur.features.definition.presentation.viewmodels.DefinitionCreationViewModel
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import com.mpaitier.parcoeur.features.learning.presentation.components.LevelTimeline
import com.mpaitier.parcoeur.features.learning.presentation.components.lastPracticeLabel
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

private const val PREVIEW_ALPHA = 0.5f

@Composable
fun DefinitionCreationScreen(
    onBack: () -> Unit,
    viewModel: DefinitionCreationViewModel = viewModel(factory = DefinitionCreationViewModel.Factory)
) {
    DefinitionCreationContent(
        onBack = onBack,
        onCreate = { term, content, onCreated -> viewModel.createDefinition(term, content, onCreated) }
    )
}

// Looks like the page of a definition: the fields take the place of the text,
// and the learning part shows, faded, how the new definition will start
@Composable
// onCreate saves the definition, then calls its last parameter once it is saved
private fun DefinitionCreationContent(
    onBack: () -> Unit,
    onCreate: (term: String, content: String, onCreated: () -> Unit) -> Unit
) {
    var term by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    // With "add another", saving empties the form instead of leaving the screen
    var addAnother by rememberSaveable { mutableStateOf(false) }
    var lastAdded by rememberSaveable { mutableStateOf<String?>(null) }
    val termFocus = remember { FocusRequester() }
    val save = {
        val savedTerm = term.trim()
        isSaving = true
        onCreate(savedTerm, content.trim()) {
            if (addAnother) {
                lastAdded = savedTerm
                term = ""
                content = ""
                isSaving = false
                termFocus.requestFocus()
            } else {
                onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = term.ifBlank { stringResource(R.string.definition_add) },
                onBack = onBack
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = addAnother, role = Role.Switch, onValueChange = { addAnother = it }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.definition_add_another),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(checked = addAnother, onCheckedChange = null)
                }
                Button(
                    onClick = save,
                    enabled = !isSaving && term.isNotBlank() && content.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.action_save))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            lastAdded?.let {
                Text(
                    text = stringResource(R.string.definition_added, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            DefinitionFields(
                term = term,
                onTermChange = { term = it },
                content = content,
                onContentChange = { content = it },
                termFocusRequester = termFocus
            )
            Column(modifier = Modifier.alpha(PREVIEW_ALPHA), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LevelTimeline(level = LearningLevel.NOT_STARTED)
                Text(
                    text = lastPracticeLabel(null),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DefinitionCreationPreview() {
    ParCoeurTheme {
        DefinitionCreationContent(onBack = {}, onCreate = { _, _, _ -> })
    }
}
