package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.shared.components.AppDropdownMenu
import com.mpaitier.parcoeur.shared.components.AppMenuItem

private val FieldShape = RoundedCornerShape(12.dp)

// Chooses a year among those of the user and one of its periods, to move a
// course or to copy one from the library. A year can be created on the way:
// onCreateYear saves it and gives it back, and it gets selected.
// suggestion fills the year dialog, with the year of the original course for a copy.
// nameLabel adds a name field above the year, to rename a course while copying it.
@Composable
fun YearPlaceDialog(
    title: String,
    confirmLabel: String,
    years: List<StudyYear>,
    initialPlace: YearPlace,
    recentColors: List<Int>,
    onCreateYear: (draft: YearDraft, onCreated: (StudyYear) -> Unit) -> Unit,
    onConfirm: (YearPlace) -> Unit,
    onDismiss: () -> Unit,
    suggestion: YearDraft = YearDraft(),
    message: String? = null,
    nameLabel: String? = null,
    name: String = "",
    onNameChange: (String) -> Unit = {}
) {
    var place by remember { mutableStateOf(initialPlace) }
    var creatingYear by remember { mutableStateOf(false) }
    val year = years.firstOrNull { it.id == place.yearId }
    // A period that the year does not have (or none yet) falls back to the first one
    val period = year?.periodType?.periods?.let { periods -> place.period.takeIf { it in periods } ?: periods.first }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (nameLabel != null) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(text = nameLabel) },
                        singleLine = true
                    )
                }
                YearField(
                    years = years,
                    selected = year,
                    onPick = { picked -> place = YearPlace(picked.id, place.period) },
                    onCreate = { creatingYear = true }
                )
                if (year != null && period != null) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        year.periodType.periods.forEach { candidate ->
                            val color = seasonColor(year.periodType.season(candidate))
                            FilterChip(
                                selected = candidate == period,
                                onClick = { place = YearPlace(year.id, candidate) },
                                label = { Text(text = periodLabel(year.periodType, candidate)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color,
                                    selectedLabelColor = SeasonContentColor
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (year != null && period != null) onConfirm(YearPlace(year.id, period)) },
                enabled = year != null
            ) {
                Text(text = confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )

    if (creatingYear) {
        YearDialog(
            initial = suggestion,
            recentColors = recentColors,
            editing = false,
            onConfirm = { draft ->
                creatingYear = false
                onCreateYear(draft) { created -> place = YearPlace(created.id, place.period) }
            },
            onDismiss = { creatingYear = false }
        )
    }
}

@Composable
private fun YearField(years: List<StudyYear>, selected: StudyYear?, onPick: (StudyYear) -> Unit, onCreate: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FieldShape)
                .border(1.dp, MaterialTheme.colorScheme.outline, FieldShape)
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selected?.let { yearLabel(it) } ?: stringResource(R.string.year_none_yet),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected != null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Icon(painter = painterResource(R.drawable.ic_expand_more), contentDescription = null)
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            years.forEach { year ->
                AppMenuItem(
                    text = yearLabel(year),
                    selected = year.id == selected?.id,
                    onClick = {
                        expanded = false
                        onPick(year)
                    }
                )
            }
            AppMenuItem(
                text = stringResource(R.string.year_new_entry),
                iconRes = R.drawable.ic_add,
                onClick = {
                    expanded = false
                    onCreate()
                }
            )
        }
    }
}
