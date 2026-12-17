package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.FoldedTeacherGroupsRepository

// Every group is open until the user folds it
class GetFoldedTeacherGroupsUseCase(private val repository: FoldedTeacherGroupsRepository) {
    operator fun invoke(courseId: String): Set<String> = repository.get(courseId)
}

// Folds an open group, opens a folded one. Returns the folded groups.
class ToggleTeacherGroupUseCase(private val repository: FoldedTeacherGroupsRepository) {
    operator fun invoke(courseId: String, teacherId: String): Set<String> {
        val folded = repository.get(courseId)
        val next = if (teacherId in folded) folded - teacherId else folded + teacherId
        repository.set(courseId, next)
        return next
    }
}
