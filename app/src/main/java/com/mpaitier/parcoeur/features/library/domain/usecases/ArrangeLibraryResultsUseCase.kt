package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryResult

// Items the user does not have yet come first, then those already copied,
// each sorted by title. onlyNotAdded drops the copied ones.
class ArrangeLibraryResultsUseCase {
    operator fun invoke(entries: List<LibraryEntry>, added: AddedSources, onlyNotAdded: Boolean): List<LibraryResult> =
        entries
            .map { LibraryResult(entry = it, alreadyAdded = it in added) }
            .filterNot { onlyNotAdded && it.alreadyAdded }
            .sortedWith(compareBy({ it.alreadyAdded }, { it.entry.title.lowercase() }))
}
