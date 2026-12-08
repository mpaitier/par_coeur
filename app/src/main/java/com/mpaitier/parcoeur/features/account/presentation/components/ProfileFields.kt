package com.mpaitier.parcoeur.features.account.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R

// School and class year, in the settings and in the profile step after a sign up.
// The schools already known appear under the field while the user types.
@Composable
fun ProfileFields(
    school: String,
    promo: String,
    schoolSuggestions: List<String>,
    onSchoolChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = school,
            onValueChange = onSchoolChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.profile_school)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            )
        )
        if (schoolSuggestions.isNotEmpty()) {
            SchoolSuggestions(suggestions = schoolSuggestions, onPick = onSchoolChange)
        }
        OutlinedTextField(
            value = promo,
            onValueChange = onPromoChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.profile_promo)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
        )
    }
}

@Composable
private fun SchoolSuggestions(suggestions: List<String>, onPick: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column {
            suggestions.forEachIndexed { index, school ->
                if (index > 0) HorizontalDivider()
                Text(
                    text = school,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(school) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
