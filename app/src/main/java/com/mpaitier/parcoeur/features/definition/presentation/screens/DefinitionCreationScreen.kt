package com.mpaitier.parcoeur.features.definition.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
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
        onCreate = { term, content -> viewModel.createDefinition(term, content, onCreated = onBack) }
    )
}

// Looks like the page of a definition: the fields take the place of the text,
// and the learning part shows, faded, how the new definition will start
@Composable
private fun DefinitionCreationContent(onBack: () -> Unit, onCreate: (term: String, content: String) -> Unit) {
    var term by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var isSaving by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = term.ifBlank { stringResource(R.string.definition_add) },
                onBack = onBack
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    isSaving = true
                    onCreate(term.trim(), content.trim())
                },
                enabled = !isSaving && term.isNotBlank() && content.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
            ) {
                Text(text = stringResource(R.string.action_save))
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
            DefinitionFields(
                term = term,
                onTermChange = { term = it },
                content = content,
                onContentChange = { content = it }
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
        DefinitionCreationContent(onBack = {}, onCreate = { _, _ -> })
    }
}
