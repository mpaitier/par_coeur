package com.mpaitier.parcoeur.features.chapter.domain.usecases

import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository

class SetChapterTeachersUseCase(private val repository: ChapterRepository) {
    suspend operator fun invoke(chapterId: String, teacherIds: List<String>) {
        repository.setTeachers(chapterId, teacherIds.distinct())
    }
}
