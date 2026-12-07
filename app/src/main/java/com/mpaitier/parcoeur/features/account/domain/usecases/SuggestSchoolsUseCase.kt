package com.mpaitier.parcoeur.features.account.domain.usecases

import java.text.Normalizer
import java.util.Locale

// Schools whose name contains what the user typed, case and accents ignored:
// those starting with it first, then alphabetical order. Nothing to suggest
// before the first letters, nor once the name is typed exactly.
class SuggestSchoolsUseCase {
    operator fun invoke(schools: List<String>, typed: String): List<String> {
        val query = simplify(typed)
        if (query.length < MIN_LENGTH) return emptyList()
        val matching = schools.distinct().filter { simplify(it).contains(query) }
        if (matching.any { simplify(it) == query }) return emptyList()
        return matching
            .sortedWith(compareBy<String> { !simplify(it).startsWith(query) }.thenBy { simplify(it) })
            .take(MAX_SUGGESTIONS)
    }

    private fun simplify(text: String): String =
        Normalizer.normalize(text.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(accents, "")

    private companion object {
        val accents = "\\p{Mn}+".toRegex()
        const val MIN_LENGTH = 2
        const val MAX_SUGGESTIONS = 5
    }
}
