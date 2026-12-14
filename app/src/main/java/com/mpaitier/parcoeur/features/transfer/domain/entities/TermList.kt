package com.mpaitier.parcoeur.features.transfer.domain.entities

// One line of an imported or exported list: a term and its definition, or a
// question and its answer
data class TermEntry(val term: String, val content: String)

// Character between the term and the definition on a line
enum class TermSeparator(val char: Char) {
    TAB('\t'),
    SEMICOLON(';'),
    COLON(':'),
    COMMA(',')
}

// Separators typed by the user, of any length, like the custom ones of the
// export of Quizlet. An empty row separator means a line break.
data class CustomSeparators(val term: String, val row: String = "")

// What a list fills in a chapter: definitions (term, text) or flashcards (question, answer)
enum class TransferKind {
    DEFINITIONS,
    FLASHCARDS
}

// What to do with a term already in the chapter, or twice in the list
enum class DuplicatePolicy {
    SKIP,
    REPLACE,
    KEEP_BOTH
}

// An entry read from the text. line is the number of the line where it starts, from 1.
data class ParsedTerm(val line: Int, val entry: TermEntry)

enum class SkipReason {
    NO_SEPARATOR,
    EMPTY_TERM,
    EMPTY_CONTENT
}

// A line that gives no entry, as it was written, to show in the preview
data class SkippedLine(val line: Int, val text: String, val reason: SkipReason)

// separator is the one used to read the text: chosen by the user, named by
// an Anki header or found in the text; null with custom separators
data class ParsedTermList(val separator: TermSeparator?, val terms: List<ParsedTerm>, val skipped: List<SkippedLine>)

// A definition or a flashcard already in the chapter
data class ExistingTerm(val id: String, val term: String, val content: String)

// New content of an existing element; its term keeps the spelling of the chapter
data class TermReplacement(val id: String, val term: String, val content: String)

// What an import will do. ignored counts the entries left out as duplicates.
data class TermImportPlan(val additions: List<TermEntry>, val replacements: List<TermReplacement>, val ignored: Int) {
    val isEmpty: Boolean get() = additions.isEmpty() && replacements.isEmpty()
}

data class TermImportResult(val added: Int, val replaced: Int)

// CSV with semicolons opens in Excel and LibreOffice; text with tabs is what
// Quizlet and Anki import and export
enum class ExportFormat(val separator: TermSeparator, val extension: String) {
    CSV(TermSeparator.SEMICOLON, "csv"),
    TEXT(TermSeparator.TAB, "txt")
}

// A file to share: its name without extension, and its text
data class ExportFile(val name: String, val extension: String, val content: String)

// The files of a course, one per chapter, shared in one archive
data class CourseExport(val name: String, val files: List<ExportFile>)

// A file ready to be shared with another app
data class SharedFile(val uri: String, val mimeType: String)
