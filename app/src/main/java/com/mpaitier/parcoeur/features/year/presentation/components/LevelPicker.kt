package com.mpaitier.parcoeur.features.year.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.year.domain.entities.LevelNaming
import com.mpaitier.parcoeur.features.year.domain.entities.StudyLevel

private val CellWidth = 112.dp
private val FieldShape = RoundedCornerShape(12.dp)

// Field showing the chosen level. It opens a grid of 5 rows (the levels) and
// 2 columns (the namings): L1 next to 1re année, up to M2 next to 5e année.
@Composable
fun LevelPicker(
    level: StudyLevel,
    naming: LevelNaming,
    onPick: (StudyLevel, LevelNaming) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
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
                text = levelLabel(level, naming),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
            Icon(painter = painterResource(R.drawable.ic_expand_more), contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                StudyLevel.entries.forEach { rowLevel ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        LevelNaming.entries.forEach { columnNaming ->
                            LevelCell(
                                text = levelLabel(rowLevel, columnNaming),
                                selected = rowLevel == level && columnNaming == naming,
                                onClick = {
                                    expanded = false
                                    onPick(rowLevel, columnNaming)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelCell(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = text,
        modifier = Modifier
            .width(CellWidth)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = if (selected) colors.onPrimaryContainer else colors.onSurface,
        textAlign = TextAlign.Center
    )
}
