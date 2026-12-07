package com.mpaitier.parcoeur.core.di

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.mpaitier.parcoeur.core.storage.SharedPreferencesListStore
import com.mpaitier.parcoeur.features.auth.data.datasources.FirebaseAuthDataSource
import com.mpaitier.parcoeur.features.auth.data.repositories.AuthRepositoryImpl
import com.mpaitier.parcoeur.features.auth.domain.repositories.AuthRepository
import com.mpaitier.parcoeur.features.chapter.data.datasources.ChapterLocalDataSource
import com.mpaitier.parcoeur.features.chapter.data.models.ChapterModel
import com.mpaitier.parcoeur.features.chapter.data.repositories.ChapterRepositoryImpl
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.color.data.repositories.RecentColorRepositoryImpl
import com.mpaitier.parcoeur.features.color.domain.repositories.RecentColorRepository
import com.mpaitier.parcoeur.features.course.data.datasources.CourseLocalDataSource
import com.mpaitier.parcoeur.features.course.data.models.CourseModel
import com.mpaitier.parcoeur.features.course.data.repositories.CourseRepositoryImpl
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.deadline.data.datasources.DeadlineLocalDataSource
import com.mpaitier.parcoeur.features.deadline.data.models.DeadlineModel
import com.mpaitier.parcoeur.features.deadline.data.repositories.DeadlineRepositoryImpl
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlineDetailsUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetUpcomingRemindersUseCase
import com.mpaitier.parcoeur.features.definition.data.datasources.DefinitionLocalDataSource
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.repositories.DefinitionRepositoryImpl
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.settings.data.models.SettingsModel
import com.mpaitier.parcoeur.features.settings.data.repositories.SettingsRepositoryImpl
import com.mpaitier.parcoeur.features.settings.domain.repositories.SettingsRepository
import java.time.LocalDate
import kotlinx.serialization.builtins.serializer

// Manual dependency injection: one instance of each repository for the whole app.
// Data is saved in SharedPreferences; switching to Firebase in beta only means
// changing the data sources created here.
object AppContainer {
    private const val PREFERENCES_NAME = "par_coeur_data"

    private lateinit var preferences: SharedPreferences

    // Called once by ParCoeurApplication, before any screen is shown
    fun init(context: Context) {
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(FirebaseAuthDataSource(FirebaseAuth.getInstance()))
    }

    val courseRepository: CourseRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "courses",
            serializer = CourseModel.serializer(),
            defaultItems = CourseLocalDataSource.SAMPLE_COURSES
        )
        CourseRepositoryImpl(CourseLocalDataSource(store))
    }

    val chapterRepository: ChapterRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "chapters",
            serializer = ChapterModel.serializer(),
            defaultItems = ChapterLocalDataSource.SAMPLE_CHAPTERS
        )
        ChapterRepositoryImpl(ChapterLocalDataSource(store))
    }

    val definitionRepository: DefinitionRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "definitions",
            serializer = DefinitionModel.serializer(),
            defaultItems = DefinitionLocalDataSource.SAMPLE_DEFINITIONS
        )
        DefinitionRepositoryImpl(DefinitionLocalDataSource(store))
    }

    val recentColorRepository: RecentColorRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "recent_colors",
            serializer = Int.serializer()
        )
        RecentColorRepositoryImpl(store)
    }

    val settingsRepository: SettingsRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "settings",
            serializer = SettingsModel.serializer()
        )
        SettingsRepositoryImpl(store)
    }

    val deadlineRepository: DeadlineRepository by lazy {
        val store = SharedPreferencesListStore(
            preferences = preferences,
            key = "deadlines",
            serializer = DeadlineModel.serializer(),
            defaultItems = DeadlineLocalDataSource.sampleDeadlines(LocalDate.now())
        )
        DeadlineRepositoryImpl(DeadlineLocalDataSource(store))
    }

    // Use cases that depend on several repositories

    fun getUpcomingRemindersUseCase(): GetUpcomingRemindersUseCase = GetUpcomingRemindersUseCase(
        GetDeadlineDetailsUseCase(
            deadlineRepository = deadlineRepository,
            courseRepository = courseRepository,
            chapterRepository = chapterRepository
        ),
        settingsRepository = settingsRepository
    )

    fun deleteChapterUseCase(): DeleteChapterUseCase = DeleteChapterUseCase(
        chapterRepository = chapterRepository,
        definitionRepository = definitionRepository,
        deadlineRepository = deadlineRepository
    )

    fun deleteCourseUseCase(): DeleteCourseUseCase = DeleteCourseUseCase(
        courseRepository = courseRepository,
        chapterRepository = chapterRepository,
        deadlineRepository = deadlineRepository,
        deleteChapter = deleteChapterUseCase()
    )
}
