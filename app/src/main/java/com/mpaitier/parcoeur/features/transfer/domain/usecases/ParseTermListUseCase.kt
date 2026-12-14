package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.transfer.domain.entities.CustomSeparators
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTermList
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkipReason
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkippedLine
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermSeparator

private const val BYTE_ORDER_MARK = '\uFEFF'
private const val QUOTE = '"'

// Reads a list of terms written one per line: "term<separator>definition".
//
// - The separator is the one asked for, or the one named by an Anki header
//   (#separator:tab), or else the one found on most lines: tab first, then
//   semicolon, colon and comma.
// - Only the first separator of a line counts: a definition may contain it.
//   With tabs, the columns after the second one are left out (tags of Anki).
// - A field between double quotes may hold the separator and line breaks,
//   like in a CSV, and "" stands for one quote. Quotes count only around a
//   whole field: elsewhere they are kept as written.
// - The header lines of an Anki export (#html:true, #tags column:3...) are
//   read and left out. With #html:true, the HTML becomes text and Markdown.
// - joinLooseLines: a line without separator continues the definition above
//   it, as in the exports of Quizlet where long definitions are cut. Otherwise
//   it is skipped, like a line without term or without definition.
// - custom: separators typed by the user, used as they are. The elements are
//   cut at each row separator (a line break when empty), then at the first
//   term separator; quotes and headers are not read.
class ParseTermListUseCase {
    operator fun invoke(
        text: String,
        separator: TermSeparator? = null,
        joinLooseLines: Boolean = false,
        custom: CustomSeparators? = null
    ): ParsedTermList {
        val normalized = text.removePrefix(BYTE_ORDER_MARK.toString()).replace("\r\n", "\n").replace('\r', '\n')
        if (custom != null) return parseCustom(normalized, custom, joinLooseLines)
        val header = readHeader(normalized)
        val chosen = separator ?: header.separator ?: detectSeparator(header.body)
        val records = splitRecords(header.body, chosen.char, firstLine = header.lineCount + 1)

        val terms = mutableListOf<ParsedTerm>()
        val skipped = mutableListOf<SkippedLine>()
        // The last line read gave an entry, so a loose line can continue it
        var canJoin = false
        var blankBefore = false

        records.forEach { record ->
            val fields = record.fields.filterIndexed { index, _ -> index + 1 !in header.excludedColumns }
            if (fields.all { it.isBlank() }) {
                blankBefore = true
                return@forEach
            }
            if (fields.size < 2) {
                val last = terms.lastOrNull()
                if (joinLooseLines && canJoin && last != null) {
                    val joint = if (blankBefore) "\n\n" else "\n"
                    val content = last.entry.content + joint + clean(fields.first(), header.html)
                    terms[terms.lastIndex] = last.copy(entry = last.entry.copy(content = content))
                } else {
                    skipped += SkippedLine(record.line, record.raw, SkipReason.NO_SEPARATOR)
                    canJoin = false
                }
                blankBefore = false
                return@forEach
            }
            blankBefore = false
            val term = clean(fields[0], header.html)
            val rest = if (chosen == TermSeparator.TAB) fields[1] else fields.drop(1).joinToString("${chosen.char}")
            val content = clean(rest, header.html)
            canJoin = term.isNotEmpty() && content.isNotEmpty()
            when {
                term.isEmpty() -> skipped.add(SkippedLine(record.line, record.raw, SkipReason.EMPTY_TERM))
                content.isEmpty() -> skipped.add(SkippedLine(record.line, record.raw, SkipReason.EMPTY_CONTENT))
                else -> terms.add(ParsedTerm(record.line, TermEntry(term, content)))
            }
        }
        return ParsedTermList(separator = chosen, terms = terms, skipped = skipped)
    }

    private fun parseCustom(text: String, custom: CustomSeparators, joinLooseLines: Boolean): ParsedTermList {
        val rowSeparator = custom.row.ifEmpty { "\n" }
        val terms = mutableListOf<ParsedTerm>()
        val skipped = mutableListOf<SkippedLine>()
        var canJoin = false
        var line = 1
        var start = 0
        while (start <= text.length) {
            val found = text.indexOf(rowSeparator, start)
            val end = if (found < 0) text.length else found
            val row = text.substring(start, end)
            // Line of the first character of the element, after the line breaks that open it
            val rowLine = line + row.takeWhile { it.isWhitespace() }.count { it == '\n' }
            line += row.count { it == '\n' } + rowSeparator.count { it == '\n' }
            start = end + rowSeparator.length

            if (row.isBlank()) continue
            val raw = row.trim()
            val index = if (custom.term.isEmpty()) -1 else row.indexOf(custom.term)
            if (index < 0) {
                val last = terms.lastOrNull()
                if (joinLooseLines && canJoin && last != null) {
                    val content = last.entry.content + "\n" + raw
                    terms[terms.lastIndex] = last.copy(entry = last.entry.copy(content = content))
                } else {
                    skipped.add(SkippedLine(rowLine, raw, SkipReason.NO_SEPARATOR))
                    canJoin = false
                }
                continue
            }
            val term = row.substring(0, index).trim()
            val content = row.substring(index + custom.term.length).trim()
            canJoin = term.isNotEmpty() && content.isNotEmpty()
            when {
                term.isEmpty() -> skipped.add(SkippedLine(rowLine, raw, SkipReason.EMPTY_TERM))
                content.isEmpty() -> skipped.add(SkippedLine(rowLine, raw, SkipReason.EMPTY_CONTENT))
                else -> terms.add(ParsedTerm(rowLine, TermEntry(term, content)))
            }
        }
        return ParsedTermList(separator = null, terms = terms, skipped = skipped)
    }

    // What the first lines of an Anki export tell, and the text after them
    private class Header(
        val body: String,
        val lineCount: Int,
        val separator: TermSeparator?,
        val html: Boolean,
        val excludedColumns: Set<Int>
    )

    private fun readHeader(text: String): Header {
        val lines = text.split('\n')
        var separator: TermSeparator? = null
        var html = false
        val excluded = mutableSetOf<Int>()
        var count = 0
        while (count < lines.size) {
            val match = HEADER_LINE.matchEntire(lines[count].trim()) ?: break
            val key = match.groupValues[1].trim().lowercase()
            val value = match.groupValues[2].trim()
            // "#Mitose: division..." is a term, not a header
            if (key !in HEADER_KEYS && !key.endsWith(" column")) break
            when {
                key == "separator" -> separator = separatorNamed(value)
                key == "html" -> html = value.equals("true", ignoreCase = true)
                key.endsWith(" column") -> value.toIntOrNull()?.let { excluded += it }
            }
            count++
        }
        return Header(
            body = lines.drop(count).joinToString("\n"),
            lineCount = count,
            separator = separator,
            html = html,
            excludedColumns = excluded
        )
    }

    private fun separatorNamed(value: String): TermSeparator? = when (value.lowercase()) {
        "tab", "\t" -> TermSeparator.TAB
        "semicolon", ";" -> TermSeparator.SEMICOLON
        "colon", ":" -> TermSeparator.COLON
        "comma", "," -> TermSeparator.COMMA
        else -> null
    }

    // The first separator found on at least half of the lines, or else the most frequent one
    private fun detectSeparator(text: String): TermSeparator {
        val lines = text.split('\n').filter { it.isNotBlank() }
        val counts = TermSeparator.entries.associateWith { separator -> lines.count { separator.char in it } }
        return TermSeparator.entries.firstOrNull { counts.getValue(it) * 2 >= lines.size && counts.getValue(it) > 0 }
            ?: TermSeparator.entries.maxBy { counts.getValue(it) }
    }

    // A line of the list, or several when a quoted field holds line breaks
    private class Record(val line: Int, val fields: List<String>, val raw: String)

    private fun splitRecords(text: String, separator: Char, firstLine: Int): List<Record> {
        val records = mutableListOf<Record>()
        var index = 0
        var line = firstLine
        while (index < text.length) {
            val start = index
            val startLine = line
            val fields = mutableListOf<String>()
            while (true) {
                val quoted = readQuotedField(text, index, separator)
                if (quoted != null) {
                    fields += quoted.value
                    line += quoted.lineBreaks
                    index = quoted.end
                } else {
                    var end = index
                    while (end < text.length && text[end] != separator && text[end] != '\n') end++
                    fields += text.substring(index, end)
                    index = end
                }
                if (index < text.length && text[index] == separator) index++ else break
            }
            records += Record(startLine, fields, text.substring(start, index))
            // Skips the line break that ends the record
            if (index < text.length) {
                index++
                line++
            }
        }
        return records
    }

    // end is the position right after the field and the spaces that follow it
    private class QuotedField(val value: String, val end: Int, val lineBreaks: Int)

    // A field between quotes, starting at start (spaces allowed before), or
    // null when the field is not entirely quoted: no closing quote, or text
    // between the closing quote and the end of the field
    private fun readQuotedField(text: String, start: Int, separator: Char): QuotedField? {
        var index = skipSpaces(text, start, separator)
        if (index >= text.length || text[index] != QUOTE) return null
        index++
        val value = StringBuilder()
        var lineBreaks = 0
        while (true) {
            if (index >= text.length) return null
            val char = text[index]
            if (char == QUOTE) {
                if (index + 1 < text.length && text[index + 1] == QUOTE) {
                    value.append(QUOTE)
                    index += 2
                    continue
                }
                break
            }
            if (char == '\n') lineBreaks++
            value.append(char)
            index++
        }
        val end = skipSpaces(text, index + 1, separator)
        val closesField = end >= text.length || text[end] == separator || text[end] == '\n'
        return if (closesField) QuotedField(value.toString(), end, lineBreaks) else null
    }

    private fun skipSpaces(text: String, start: Int, separator: Char): Int {
        var index = start
        while (index < text.length && (text[index] == ' ' || (text[index] == '\t' && separator != '\t'))) index++
        return index
    }

    private fun clean(field: String, html: Boolean): String = (if (html) htmlToText(field) else field).trim()

    // Line breaks stay line breaks, bold and italic become Markdown, the other tags go
    private fun htmlToText(html: String): String = html
        .replace(HTML_BREAK, "\n")
        .replace(HTML_BOLD, "**")
        .replace(HTML_ITALIC, "_")
        .replace(HTML_TAG, "")
        .replace("&nbsp;", " ")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace(HTML_NUMERIC_ENTITY) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null && Character.isValidCodePoint(code)) String(Character.toChars(code)) else match.value
        }
        .replace("&amp;", "&")
        .replace(BLANK_LINES, "\n\n")

    private companion object {
        val HEADER_LINE = Regex("#([a-z ]+):(.*)", RegexOption.IGNORE_CASE)
        val HEADER_KEYS = setOf("separator", "html", "tags", "columns", "notetype", "deck")
        val HTML_BREAK = Regex("<br\\s*/?>|</(div|p|li)>", RegexOption.IGNORE_CASE)
        val HTML_BOLD = Regex("</?(b|strong)>", RegexOption.IGNORE_CASE)
        val HTML_ITALIC = Regex("</?(i|em)>", RegexOption.IGNORE_CASE)
        val HTML_TAG = Regex("<[^>]*>")
        val HTML_NUMERIC_ENTITY = Regex("&#(\\d+);")
        val BLANK_LINES = Regex("\n{3,}")
    }
}
