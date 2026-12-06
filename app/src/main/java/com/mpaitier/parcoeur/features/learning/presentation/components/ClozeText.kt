package com.mpaitier.parcoeur.features.learning.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.core.theme.LevelColors
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseKind
import com.mpaitier.parcoeur.features.learning.domain.entities.ExercisePart

private val SuccessColor: Color = LevelColors.last()
private val ErrorColor: Color = LevelColors.first()

// Width of a blank: about one character per letter of the answer, so its size gives a hint
private fun blankWidth(answer: String) = (answer.length * 11 + 16).dp

// The definition text with its blanks, wrapped like a paragraph.
// correctBlanks is null until the exercise is checked; then each blank turns green or red,
// and a wrong blank shows the expected word.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClozeText(
    parts: List<ExercisePart>,
    kind: ExerciseKind,
    answers: Map<Int, String>,
    placedWords: Map<Int, String>,
    selectedBlank: Int?,
    correctBlanks: Set<Int>?,
    onBlankClick: (Int) -> Unit,
    onAnswerChange: (index: Int, text: String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        parts.forEach { part ->
            when (part) {
                is ExercisePart.Text -> Text(
                    text = part.text,
                    modifier = Modifier.align(Alignment.CenterVertically),
                    style = MaterialTheme.typography.bodyLarge
                )

                is ExercisePart.Blank -> {
                    val result = correctBlanks?.let { part.index in it }
                    when {
                        result == false -> CorrectionBox(text = part.answer, color = ErrorColor)

                        result == true && kind == ExerciseKind.PLACE_WORDS ->
                            CorrectionBox(text = part.answer, color = SuccessColor)

                        kind == ExerciseKind.PLACE_WORDS -> PlacedWordBlank(
                            word = placedWords[part.index],
                            answer = part.answer,
                            selected = selectedBlank == part.index,
                            onClick = { onBlankClick(part.index) }
                        )

                        else -> TypedBlank(
                            answer = part.answer,
                            prefix = if (kind == ExerciseKind.FIRST_LETTER) part.answer.take(1) else "",
                            value = answers[part.index].orEmpty(),
                            enabled = correctBlanks == null,
                            correct = result == true,
                            onValueChange = { onAnswerChange(part.index, it) }
                        )
                    }
                }
            }
        }
    }
}

// Level 1: an empty slot, or the word placed in it. Tapping it selects it.
@Composable
private fun PlacedWordBlank(word: String?, answer: String, selected: Boolean, onClick: () -> Unit) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Surface(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .widthIn(min = blankWidth(answer))
            .border(width = if (selected) 2.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(6.dp),
        color = if (word == null) Color.Transparent else MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = word.orEmpty(),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

// Levels 2 and 3: a field underlined like a blank, with the first letter before it at level 2.
// The field keeps its own text state (it survives a rotation) and reports every change.
@Composable
private fun TypedBlank(
    answer: String,
    prefix: String,
    value: String,
    enabled: Boolean,
    correct: Boolean,
    onValueChange: (String) -> Unit
) {
    val color = if (correct) SuccessColor else MaterialTheme.colorScheme.onSurface
    val state = rememberTextFieldState(initialText = value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { currentOnValueChange(it) }
    }

    Row(modifier = Modifier.padding(horizontal = 2.dp), verticalAlignment = Alignment.Bottom) {
        if (prefix.isNotEmpty()) {
            Text(text = prefix, style = MaterialTheme.typography.bodyLarge.copy(color = color))
        }
        BasicTextField(
            state = state,
            modifier = Modifier.widthIn(min = blankWidth(answer)),
            enabled = enabled,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = color),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorator = { innerTextField ->
                Column {
                    innerTextField()
                    HorizontalDivider(color = if (correct) SuccessColor else MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

// After the check: the expected word, on the color of the result
@Composable
private fun CorrectionBox(text: String, color: Color) {
    Surface(
        modifier = Modifier.padding(horizontal = 2.dp),
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.2f),
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
