package com.mpaitier.parcoeur.core.di

import com.mpaitier.parcoeur.features.course.data.datasources.CourseFakeDataSource
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository

// Manual dependency injection: one instance of each repository for the whole app.
// Switching to Firebase in beta only means changing the data sources created here.
object AppContainer {
    val courseRepository: CourseRepository by lazy {
        CourseRepositoryImpl(CourseFakeDataSource())
    }
}
