package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter

// Number shown before each chapter title: its rank by position, starting at 1.
// Positions can have gaps after a deletion, the numbers never do.
class GetChapterNumbersUseCase {
    operator fun invoke(chapters: List<Chapter>): Map<String, Int> =
        chapters.sortedBy { it.position }.withIndex().associate { (index, chapter) -> chapter.id to index + 1 }
}
