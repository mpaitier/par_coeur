package com.mpaitier.parcoeur.shared.components.markdown

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.markdown.MarkdownAction
import com.mpaitier.parcoeur.core.markdown.MarkdownEdit
import com.mpaitier.parcoeur.core.markdown.applyMarkdownAction
import com.mpaitier.parcoeur.core.markdown.continueMarkdownList

private val FRAME_CORNER = 8.dp
private val TOOL_SIZE = 40.dp
private val TOOL_ICON_SIZE = 20.dp
private val TAB_CORNER = 6.dp
private val PREVIEW_MIN_HEIGHT = 120.dp

// A field for a text written in Markdown, laid out like the comment box of GitHub:
// "Écrire" and "Aperçu" tabs, and a toolbar shown while the field has the focus.
// The tools never take the focus: the cursor stays in the field and the keyboard
// stays open. framed draws the border (off when the field is already inside a card),
// fillHeight lets the field take the height left by its parent instead of minLines.
@Composable
fun MarkdownTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    minLines: Int = 6,
    framed: Boolean = true,
    fillHeight: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    // The field keeps its own text and selection and reports each change. value can
    // still change from outside (a form emptied after saving): the field then takes
    // the new text. A value that is only the last text reported, coming back late
    // while the user keeps typing, must not replace what was typed since.
    val state = rememberTextFieldState(initialText = value)
    var lastReported by remember { mutableStateOf(value) }
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) {
        if (value != lastReported && state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text ->
            if (text != currentValue) {
                lastReported = text
                currentOnValueChange(text)
            }
        }
    }
    var isFocused by remember { mutableStateOf(false) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    // Set when the user goes back to "Écrire": the cursor goes back into the field
    var focusOnWrite by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val frameColor = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.weight(1f) else Modifier)
                .then(
                    if (framed) {
                        Modifier
                            .clip(RoundedCornerShape(FRAME_CORNER))
                            .border(1.dp, frameColor, RoundedCornerShape(FRAME_CORNER))
                    } else {
                        Modifier
                    }
                )
        ) {
            Header(
                showPreview = showPreview,
                showTools = isFocused && !showPreview,
                framed = framed,
                onShowPreview = { preview ->
                    showPreview = preview
                    focusOnWrite = !preview
                    // The field leaves the screen without always being told it lost the focus
                    if (preview) isFocused = false
                },
                onAction = { action ->
                    val edit = applyMarkdownAction(state.toEdit(), action)
                    state.edit {
                        replace(0, length, edit.text)
                        selection = TextRange(edit.start, edit.end)
                    }
                }
            )
            if (showPreview) {
                Preview(markdown = value, textStyle = textStyle, fillHeight = fillHeight)
            } else {
                BasicTextField(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (fillHeight) Modifier.weight(1f) else Modifier)
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
                    inputTransformation = ListContinuation,
                    textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = if (fillHeight) 1 else minLines),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    // The padding is inside the field: a tap on it still puts the cursor in the text
                    decorator = { innerTextField ->
                        Box(modifier = Modifier.padding(12.dp)) {
                            if (state.text.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    style = textStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }
    }

    LaunchedEffect(showPreview, focusOnWrite) {
        if (!showPreview && focusOnWrite) {
            focusOnWrite = false
            focusRequester.requestFocus()
        }
    }
}

// The tabs, then the tools on a row of their own that scrolls sideways: a phone is
// too narrow to put them next to the tabs as GitHub does
@Composable
private fun Header(
    showPreview: Boolean,
    showTools: Boolean,
    framed: Boolean,
    onShowPreview: (Boolean) -> Unit,
    onAction: (MarkdownAction) -> Unit
) {
    val background = if (framed) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent
    Column(modifier = Modifier.background(background)) {
        Row(
            modifier = Modifier.padding(start = 8.dp, top = 8.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Tab(text = stringResource(R.string.markdown_write), selected = !showPreview) { onShowPreview(false) }
            Tab(text = stringResource(R.string.markdown_preview), selected = showPreview) { onShowPreview(true) }
        }
        AnimatedVisibility(visible = showTools) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp)
            ) {
                MarkdownAction.entries.forEach { action -> Tool(action = action, onClick = { onAction(action) }) }
            }
        }
        if (framed) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun Tab(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(topStart = TAB_CORNER, topEnd = TAB_CORNER)
    Text(
        text = text,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
            .then(
                if (selected) Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape) else Modifier
            )
            // A tab must not take the focus away from the field either
            .focusProperties { canFocus = false }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun Tool(action: MarkdownAction, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(TOOL_SIZE)
            .focusProperties { canFocus = false }
    ) {
        Icon(
            painter = painterResource(action.iconRes),
            contentDescription = stringResource(action.labelRes),
            modifier = Modifier.size(TOOL_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ColumnScope.Preview(markdown: String, textStyle: TextStyle, fillHeight: Boolean) {
    val modifier = Modifier
        .fillMaxWidth()
        .then(if (fillHeight) Modifier.weight(1f).verticalScroll(rememberScrollState()) else Modifier)
        .heightIn(min = if (fillHeight) 0.dp else PREVIEW_MIN_HEIGHT)
        .padding(12.dp)
    if (markdown.isBlank()) {
        Text(
            text = stringResource(R.string.markdown_nothing_to_preview),
            modifier = modifier,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        MarkdownText(markdown = markdown, modifier = modifier, style = textStyle)
    }
}

private fun TextFieldState.toEdit() = MarkdownEdit(text.toString(), selection.start, selection.end)

// A line break typed at the end of a list item starts the next item (see continueMarkdownList)
private object ListContinuation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val before = MarkdownEdit(originalText.toString(), originalSelection.start, originalSelection.end)
        val after = MarkdownEdit(toString(), selection.start, selection.end)
        continueMarkdownList(before, after)?.let { continued ->
            replace(0, length, continued.text)
            selection = TextRange(continued.start, continued.end)
        }
    }
}

private val MarkdownAction.iconRes: Int
    get() = when (this) {
        MarkdownAction.HEADING -> R.drawable.ic_format_heading
        MarkdownAction.BOLD -> R.drawable.ic_format_bold
        MarkdownAction.ITALIC -> R.drawable.ic_format_italic
        MarkdownAction.STRIKETHROUGH -> R.drawable.ic_format_strikethrough
        MarkdownAction.QUOTE -> R.drawable.ic_format_quote
        MarkdownAction.CODE -> R.drawable.ic_code
        MarkdownAction.LINK -> R.drawable.ic_link
        MarkdownAction.NUMBERED_LIST -> R.drawable.ic_format_list_numbered
        MarkdownAction.BULLETED_LIST -> R.drawable.ic_format_list_bulleted
        MarkdownAction.TASK_LIST -> R.drawable.ic_checklist
    }

private val MarkdownAction.labelRes: Int
    get() = when (this) {
        MarkdownAction.HEADING -> R.string.markdown_heading
        MarkdownAction.BOLD -> R.string.markdown_bold
        MarkdownAction.ITALIC -> R.string.markdown_italic
        MarkdownAction.STRIKETHROUGH -> R.string.markdown_strikethrough
        MarkdownAction.QUOTE -> R.string.markdown_quote
        MarkdownAction.CODE -> R.string.markdown_code
        MarkdownAction.LINK -> R.string.markdown_link
        MarkdownAction.NUMBERED_LIST -> R.string.markdown_numbered_list
        MarkdownAction.BULLETED_LIST -> R.string.markdown_bulleted_list
        MarkdownAction.TASK_LIST -> R.string.markdown_task_list
    }
