package com.mpaitier.parcoeur.features.course.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.luminance
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.theme.courseColorScheme
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCourseColorUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// What a screen inside a course knows: the course itself, a chapter, a definition or a flashcard
sealed interface CourseColorSource {
    data class Course(val courseId: String) : CourseColorSource

    data class Chapter(val chapterId: String) : CourseColorSource

    data class Definition(val definitionId: String) : CourseColorSource

    data class Flashcard(val flashcardId: String) : CourseColorSource
}

class CourseColorViewModel(color: Flow<Int?>) : ViewModel() {
    val color: StateFlow<Int?> = color.stateInViewModel(viewModelScope, null)

    companion object {
        fun factory(source: CourseColorSource): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val useCase = GetCourseColorUseCase(
                    AppContainer.courseRepository,
                    AppContainer.chapterRepository,
                    AppContainer.definitionRepository,
                    AppContainer.flashcardRepository
                )
                CourseColorViewModel(
                    when (source) {
                        is CourseColorSource.Course -> useCase.forCourse(source.courseId)
                        is CourseColorSource.Chapter -> useCase.forChapter(source.chapterId)
                        is CourseColorSource.Definition -> useCase.forDefinition(source.definitionId)
                        is CourseColorSource.Flashcard -> useCase.forFlashcard(source.flashcardId)
                    }
                )
            }
        }
    }
}

// Shows content in the colors of its course; the app theme until the course is known.
// Light or dark follows the app theme in place.
@Composable
fun CourseThemed(source: CourseColorSource, content: @Composable () -> Unit) {
    val viewModel: CourseColorViewModel =
        viewModel(key = source.toString(), factory = CourseColorViewModel.factory(source))
    val courseColor by viewModel.color.collectAsStateWithLifecycle()
    val base = MaterialTheme.colorScheme
    val color = courseColor
    if (color == null) {
        content()
        return
    }
    val darkTheme = base.surface.luminance() < DARK_LUMINANCE
    val colorScheme = remember(color, darkTheme, base) { courseColorScheme(color, darkTheme, base) }
    MaterialTheme(colorScheme = colorScheme, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        content()
    }
}

private const val DARK_LUMINANCE = 0.5f
