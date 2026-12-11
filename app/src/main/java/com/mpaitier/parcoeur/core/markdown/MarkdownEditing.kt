package com.mpaitier.parcoeur.core.markdown

// Text being edited with its selection. start and end are equal when only the cursor shows.
data class MarkdownEdit(val text: String, val start: Int, val end: Int = start)

// The buttons of the Markdown toolbar, in the order they are shown (as on GitHub)
enum class MarkdownAction {
    HEADING,
    BOLD,
    ITALIC,
    STRIKETHROUGH,
    QUOTE,
    CODE,
    LINK,
    NUMBERED_LIST,
    BULLETED_LIST,
    TASK_LIST
}

private const val LINK_PLACEHOLDER = "url"
private const val CODE_FENCE = "```"

private val headingPrefix = Regex("""^#{1,6} """)
private val quotePrefix = Regex("""^> ?""")
private val bulletPrefix = Regex("""^[-*+] (?!\[[ xX]] )""")
private val taskPrefix = Regex("""^[-*+] \[[ xX]] """)
private val numberPrefix = Regex("""^\d{1,9}[.)] """)

// Any list marker, replaced when the line becomes another kind of list
private val anyListPrefix = Regex("""^([-*+] \[[ xX]] |[-*+] |\d{1,9}[.)] )""")

// A list item or a quote line, to go on with on the next line: indent, marker, text
private val continuablePrefix = Regex("""^(\s*)([-*+] \[[ xX]] |[-*+] |\d{1,9}[.)] |> )(.*)$""")
private val numberMarker = Regex("""^(\d{1,9})([.)]) $""")

fun applyMarkdownAction(edit: MarkdownEdit, action: MarkdownAction): MarkdownEdit {
    val normalized = edit.copy(
        start = minOf(edit.start, edit.end).coerceIn(0, edit.text.length),
        end = maxOf(edit.start, edit.end).coerceIn(0, edit.text.length)
    )
    return when (action) {
        MarkdownAction.BOLD -> toggleWrap(normalized, "**")
        MarkdownAction.ITALIC -> toggleWrap(normalized, "_")
        MarkdownAction.STRIKETHROUGH -> toggleWrap(normalized, "~~")
        MarkdownAction.CODE -> code(normalized)
        MarkdownAction.LINK -> link(normalized)
        MarkdownAction.HEADING -> toggleLines(normalized, headingPrefix, null) { "### " }
        MarkdownAction.QUOTE -> toggleLines(normalized, quotePrefix, null) { "> " }
        MarkdownAction.BULLETED_LIST -> toggleLines(normalized, bulletPrefix, anyListPrefix) { "- " }
        MarkdownAction.TASK_LIST -> toggleLines(normalized, taskPrefix, anyListPrefix) { "- [ ] " }
        MarkdownAction.NUMBERED_LIST -> toggleLines(normalized, numberPrefix, anyListPrefix) { "${it + 1}. " }
    }
}

// Puts the marker on both sides of the selection, or takes it away if it is already there.
// With no selection, the cursor lands between the two markers.
private fun toggleWrap(edit: MarkdownEdit, marker: String): MarkdownEdit {
    val (text, start, end) = edit
    val length = marker.length
    val around = start >= length &&
        text.startsWith(marker, start - length) &&
        text.startsWith(marker, end)
    if (around) {
        val unwrapped = text.removeRange(end, end + length).removeRange(start - length, start)
        return MarkdownEdit(unwrapped, start - length, end - length)
    }
    val selected = text.substring(start, end)
    if (selected.length >= 2 * length && selected.startsWith(marker) && selected.endsWith(marker)) {
        val inner = selected.substring(length, selected.length - length)
        return MarkdownEdit(text.replaceRange(start, end, inner), start, start + inner.length)
    }
    return MarkdownEdit(text.replaceRange(start, end, marker + selected + marker), start + length, end + length)
}

// Inline code, or a code block when the selection takes several lines
private fun code(edit: MarkdownEdit): MarkdownEdit {
    val selected = edit.text.substring(edit.start, edit.end)
    if (!selected.contains('\n')) return toggleWrap(edit, "`")
    val before = if (edit.start > 0 && edit.text[edit.start - 1] != '\n') "\n" else ""
    val after = if (edit.end < edit.text.length && edit.text[edit.end] != '\n') "\n" else ""
    val opening = "$before$CODE_FENCE\n"
    val block = "$opening$selected\n$CODE_FENCE$after"
    val start = edit.start + opening.length
    return MarkdownEdit(edit.text.replaceRange(edit.start, edit.end, block), start, start + selected.length)
}

// [text](url) with "url" selected, ready to be replaced. A selected address
// becomes the target and the cursor goes where the text is written.
private fun link(edit: MarkdownEdit): MarkdownEdit {
    val selected = edit.text.substring(edit.start, edit.end)
    if (selected.startsWith("http://") || selected.startsWith("https://")) {
        return MarkdownEdit(edit.text.replaceRange(edit.start, edit.end, "[]($selected)"), edit.start + 1)
    }
    val inserted = "[$selected]($LINK_PLACEHOLDER)"
    val text = edit.text.replaceRange(edit.start, edit.end, inserted)
    if (selected.isEmpty()) return MarkdownEdit(text, edit.start + 1)
    val urlStart = edit.start + selected.length + 3
    return MarkdownEdit(text, urlStart, urlStart + LINK_PLACEHOLDER.length)
}

// Adds a prefix to every line touched by the selection, or removes it when all of them
// already have it. replaced is another prefix the new one takes the place of (a list
// marker of another kind). prefix receives the position of the line among the changed ones.
private fun toggleLines(edit: MarkdownEdit, existing: Regex, replaced: Regex?, prefix: (Int) -> String): MarkdownEdit {
    val text = edit.text
    val blockStart = text.lastIndexOf('\n', edit.start - 1) + 1
    val blockEnd = text.indexOf('\n', edit.end).let { if (it == -1) text.length else it }
    val lines = text.substring(blockStart, blockEnd).split("\n")
    // Empty lines of a selection over several lines are left as they are
    val targets = lines.indices.filter { lines.size == 1 || lines[it].isNotBlank() }
    val removing = targets.isNotEmpty() && targets.all { existing.containsMatchIn(lines[it]) }

    var position = 0
    val changed = lines.mapIndexed { index, line ->
        when {
            index !in targets -> line
            removing -> existing.replaceFirst(line, "")
            else -> prefix(position++) + (replaced?.replaceFirst(line, "") ?: line)
        }
    }
    val newBlock = changed.joinToString("\n")
    val newText = text.replaceRange(blockStart, blockEnd, newBlock)
    if (edit.start != edit.end || lines.size != 1) {
        return MarkdownEdit(newText, blockStart, blockStart + newBlock.length)
    }
    // A cursor stays in the same place of its text
    val shift = newBlock.length - lines.first().length
    return MarkdownEdit(newText, (edit.start + shift).coerceIn(blockStart, blockStart + newBlock.length))
}

// Called after each change of the field: when a line break was just typed at the end of
// a list item or a quote, the next line starts with the same marker (the next number for
// a numbered list). A break typed on an empty item ends the list instead and removes it.
// Returns null when nothing has to change.
fun continueMarkdownList(before: MarkdownEdit, after: MarkdownEdit): MarkdownEdit? {
    val cursor = after.start
    val typedBreak = before.start == before.end &&
        after.start == after.end &&
        after.text.length == before.text.length + 1 &&
        cursor == before.start + 1 &&
        after.text[cursor - 1] == '\n' &&
        after.text.removeRange(cursor - 1, cursor) == before.text
    if (!typedBreak) return null

    val lineStart = after.text.lastIndexOf('\n', cursor - 2) + 1
    val line = after.text.substring(lineStart, cursor - 1)
    val match = continuablePrefix.find(line) ?: return null
    val (indent, marker, content) = match.destructured
    if (content.isBlank()) {
        val text = after.text.removeRange(lineStart, cursor)
        return MarkdownEdit(text, lineStart)
    }
    val next = numberMarker.find(marker)?.let { number ->
        "${number.groupValues[1].toLong() + 1}${number.groupValues[2]} "
    } ?: marker.replace("[x]", "[ ]").replace("[X]", "[ ]")
    val inserted = indent + next
    return MarkdownEdit(after.text.replaceRange(cursor, cursor, inserted), cursor + inserted.length)
}
