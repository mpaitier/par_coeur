package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear

// Opened by a tap on a year: one button per period, in the color of its season
// (autumn, winter, spring), with the number of courses it holds
@Composable
fun PeriodDialog(year: StudyYear, courseCounts: Map<Int, Int>, onPick: (period: Int) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(
                modifier = Modifier.padding(start = 8.dp, top = 8.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.action_cancel)
                        )
                    }
                    Text(
                        text = yearLabel(year),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                year.periodType.periods.forEach { period ->
                    PeriodButton(
                        label = periodLabel(year.periodType, period),
                        courseCount = courseCounts[period] ?: 0,
                        color = seasonColor(year.periodType.season(period)),
                        onClick = { onPick(period) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodButton(label: String, courseCount: Int, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text(text = label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        Text(
            text = pluralStringResource(R.plurals.year_course_count, courseCount, courseCount),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
