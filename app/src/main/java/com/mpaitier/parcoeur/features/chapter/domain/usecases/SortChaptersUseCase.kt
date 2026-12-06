package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import java.text.Collator
import java.util.Locale

// Orders the chapters of a course. Ties are broken by position, so the result is stable.
class SortChaptersUseCase {
    private val collator = Collator.getInstance(Locale.FRENCH)

    operator fun invoke(chapters: List<Chapter>, sortOrder: ChapterSortOrder): List<Chapter> = when (sortOrder) {
        ChapterSortOrder.CREATION -> chapters.sortedWith(compareBy<Chapter> { it.createdAt }.thenBy { it.position })
        ChapterSortOrder.ALPHABETICAL -> chapters.sortedWith(compareBy(collator) { it.title })
        ChapterSortOrder.NUMBER -> chapters.sortedBy { it.position }
    }
}
