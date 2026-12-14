package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.transfer.domain.entities.DuplicatePolicy
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExistingTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermReplacement

// Decides what an import adds and replaces. Two terms are the same when they
// only differ by case and spaces: "Mitose" and " mitose ".
//
// - SKIP: an entry whose term is already in the chapter, or earlier in the
//   list, is left out.
// - REPLACE: an entry whose term is in the chapter gives it its definition,
//   keeping its progress and images; when a term is several times in the list,
//   the last definition wins. An identical definition changes nothing.
// - KEEP_BOTH: everything is added.
class PlanTermImportUseCase {
    operator fun invoke(
        entries: List<TermEntry>,
        existing: List<ExistingTerm>,
        policy: DuplicatePolicy
    ): TermImportPlan = when (policy) {
        DuplicatePolicy.KEEP_BOTH -> TermImportPlan(additions = entries, replacements = emptyList(), ignored = 0)

        DuplicatePolicy.SKIP -> {
            val duplicates = duplicates(entries, existing)
            TermImportPlan(
                additions = entries.filterIndexed { index, _ -> index !in duplicates },
                replacements = emptyList(),
                ignored = duplicates.size
            )
        }

        DuplicatePolicy.REPLACE -> replace(entries, existing)
    }

    // Indexes of the entries whose term is already in the chapter or earlier in the list
    fun duplicates(entries: List<TermEntry>, existing: List<ExistingTerm>): Set<Int> {
        val seen = existing.mapTo(HashSet()) { termKey(it.term) }
        return entries.indices.filterTo(HashSet()) { index -> !seen.add(termKey(entries[index].term)) }
    }

    private fun replace(entries: List<TermEntry>, existing: List<ExistingTerm>): TermImportPlan {
        // The first element of the chapter with this term is the one replaced
        val existingByKey = existing.asReversed().associateBy { termKey(it.term) }
        // A term seen again keeps its place and takes the new definition
        val additions = LinkedHashMap<String, TermEntry>()
        val replacements = LinkedHashMap<String, TermReplacement>()
        var ignored = 0
        entries.forEach { entry ->
            val key = termKey(entry.term)
            val target = existingByKey[key]
            val previous = if (target == null) {
                additions.put(key, entry)
            } else {
                replacements.put(key, TermReplacement(id = target.id, term = target.term, content = entry.content))
            }
            if (previous != null) ignored++
        }
        val changed = replacements.values.filter { replacement ->
            val target = existingByKey.getValue(termKey(replacement.term))
            replacement.content.trim() != target.content.trim()
        }
        return TermImportPlan(
            additions = additions.values.toList(),
            replacements = changed,
            ignored = ignored + replacements.size - changed.size
        )
    }

    private fun termKey(term: String): String = term.trim().lowercase().replace(SPACES, " ")

    private companion object {
        val SPACES = Regex("\\s+")
    }
}
