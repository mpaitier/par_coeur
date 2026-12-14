package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry

private const val QUOTE = "\""

// Writes one entry per line, "term<separator>definition", in the format read
// back by ParseTermListUseCase. A field holding the separator, a quote, a line
// break or spaces at its ends goes between quotes, its quotes doubled, like in
// a CSV. The CSV ends its lines with CRLF for Excel. The Markdown is kept.
class FormatTermListUseCase {
    operator fun invoke(entries: List<TermEntry>, format: ExportFormat): String {
        val separator = format.separator.char
        val lineEnd = if (format == ExportFormat.CSV) "\r\n" else "\n"
        return entries.joinToString(separator = "") { entry ->
            field(entry.term, separator) + separator + field(entry.content, separator) + lineEnd
        }
    }

    private fun field(value: String, separator: Char): String {
        val needsQuotes = value != value.trim() ||
            value.any { it == separator || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) QUOTE + value.replace(QUOTE, QUOTE + QUOTE) + QUOTE else value
    }
}
