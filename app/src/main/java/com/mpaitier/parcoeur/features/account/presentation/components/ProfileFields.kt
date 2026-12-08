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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.account.domain.entities.UsernameError
import com.mpaitier.parcoeur.features.account.domain.usecases.USERNAME_MAX_LENGTH
import com.mpaitier.parcoeur.features.account.domain.usecases.USERNAME_MIN_LENGTH

// Username, school and class year, in the settings and in the profile step
// after a sign up. The schools already known appear under the field while
// the user types.
@Composable
fun ProfileFields(
    username: String,
    usernameError: UsernameError?,
    onUsernameChange: (String) -> Unit,
    school: String,
    promo: String,
    schoolSuggestions: List<String>,
    onSchoolChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = stringResource(R.string.profile_username)) },
            supportingText = {
                Text(
                    text = usernameError?.let { usernameErrorMessage(it) }
                        ?: stringResource(R.string.profile_username_help, USERNAME_MIN_LENGTH, USERNAME_MAX_LENGTH)
                )
            },
            isError = usernameError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next
            )
        )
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

@Composable
private fun usernameErrorMessage(error: UsernameError): String = when (error) {
    UsernameError.TOO_SHORT, UsernameError.TOO_LONG ->
        stringResource(R.string.profile_username_length, USERNAME_MIN_LENGTH, USERNAME_MAX_LENGTH)

    UsernameError.INVALID_CHARACTERS -> stringResource(R.string.profile_username_characters)

    UsernameError.TAKEN -> stringResource(R.string.profile_username_taken)

    UsernameError.NETWORK -> stringResource(R.string.profile_username_network)

    UsernameError.UNKNOWN -> stringResource(R.string.profile_username_failed)
}
