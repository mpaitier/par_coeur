package com.mpaitier.parcoeur.core.di

import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterFakeDataSource
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.course.data.datasources.CourseFakeDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineFakeDataSource
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionFakeDataSource
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository

// Manual dependency injection: one instance of each repository for the whole app.
// Switching to Firebase in beta only means changing the data sources created here.
object AppContainer {
    val courseRepository: CourseRepository by lazy {
        CourseRepositoryImpl(CourseFakeDataSource())
    }

    val chapterRepository: ChapterRepository by lazy {
        ChapterRepositoryImpl(ChapterFakeDataSource())
    }

    val definitionRepository: DefinitionRepository by lazy {
        DefinitionRepositoryImpl(DefinitionFakeDataSource())
    }

    val deadlineRepository: DeadlineRepository by lazy {
        DeadlineRepositoryImpl(DeadlineFakeDataSource())
    }

    // Use cases that depend on several repositories (cascading deletes)

    fun deleteChapterUseCase(): DeleteChapterUseCase = DeleteChapterUseCase(
        chapterRepository = chapterRepository,
        definitionRepository = definitionRepository
    )

    fun deleteCourseUseCase(): DeleteCourseUseCase = DeleteCourseUseCase(
        courseRepository = courseRepository,
        chapterRepository = chapterRepository,
        deadlineRepository = deadlineRepository,
        deleteChapter = deleteChapterUseCase()
    )
}
