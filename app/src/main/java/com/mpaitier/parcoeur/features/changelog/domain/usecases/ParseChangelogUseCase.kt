package com.mpaitier.parcoeur.features.changelog.domain.usecases

import com.mpaitier.parcoeur.features.changelog.domain.entities.ChangelogRelease
import java.time.LocalDate
import java.time.format.DateTimeParseException

// Cuts a changelog in the Keep a Changelog format into its versions, newest
// first as in the file. A version starts at "## [version] - yyyy-mm-dd"
// ("## [Non publié]" has no date). The text before the first version and the
// links at the end ("[0.4.0]: https://…") are left out.
class ParseChangelogUseCase {
    operator fun invoke(text: String): List<ChangelogRelease> {
        val releases = mutableListOf<ChangelogRelease>()
        var header: Header? = null
        val body = StringBuilder()

        fun close() {
            header?.let { releases += ChangelogRelease(it.version, it.date, body.toString().trim()) }
            body.clear()
        }

        for (line in text.lines()) {
            val found = HEADER.matchEntire(line.trim())
            when {
                found != null -> {
                    close()
                    header = Header(found.groupValues[1].trim(), parseDate(found.groupValues[2]))
                }

                LINK.matches(line.trim()) -> Unit

                header != null -> body.appendLine(line)
            }
        }
        close()
        return releases
    }

    private data class Header(val version: String, val date: LocalDate?)

    private fun parseDate(text: String): LocalDate? = try {
        if (text.isBlank()) null else LocalDate.parse(text.trim())
    } catch (_: DateTimeParseException) {
        null
    }

    private companion object {
        val HEADER = Regex("""^## \[([^\]]+)](?:\s*-\s*(\S+))?\s*$""")
        val LINK = Regex("""^\[[^\]]+]:\s*\S+\s*$""")
    }
}
