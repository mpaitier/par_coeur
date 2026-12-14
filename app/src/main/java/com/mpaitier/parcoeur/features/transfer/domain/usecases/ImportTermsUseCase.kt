package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.UpdateDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.UpdateFlashcardUseCase
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportPlan
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermImportResult
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind

// Carries out a plan in a chapter, in the order of the list. New elements are
// created like by hand: public, in the library when the chapter is, without
// progress. A replaced element keeps its progress and its images.
class ImportTermsUseCase(
    private val addDefinition: AddDefinitionUseCase,
    private val updateDefinition: UpdateDefinitionUseCase,
    private val addFlashcard: AddFlashcardUseCase,
    private val updateFlashcard: UpdateFlashcardUseCase
) {
    suspend operator fun invoke(chapterId: String, kind: TransferKind, plan: TermImportPlan): TermImportResult {
        plan.additions.forEach { entry ->
            when (kind) {
                TransferKind.DEFINITIONS -> addDefinition(chapterId, term = entry.term, content = entry.content)
                TransferKind.FLASHCARDS -> addFlashcard(chapterId, question = entry.term, answer = entry.content)
            }
        }
        plan.replacements.forEach { replacement ->
            when (kind) {
                TransferKind.DEFINITIONS -> updateDefinition(
                    id = replacement.id,
                    term = replacement.term,
                    content = replacement.content
                )

                TransferKind.FLASHCARDS -> updateFlashcard(
                    id = replacement.id,
                    question = replacement.term,
                    answer = replacement.content
                )
            }
        }
        return TermImportResult(added = plan.additions.size, replaced = plan.replacements.size)
    }
}
