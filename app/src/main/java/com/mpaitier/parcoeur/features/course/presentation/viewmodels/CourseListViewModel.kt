package com.mpaitier.parcoeur.features.course.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.color.domain.usecases.AddRecentColorUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.GetRecentColorsUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesProgressUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.SetCourseVisibilityUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.UpdateCourseUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetNextDeadlinesUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CourseListItem(val course: Course, val progress: LearningProgress, val nextDeadline: Deadline?)

data class CourseListUiState(
    val courses: List<CourseListItem> = emptyList(),
    val recentColors: List<Int> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class CourseListViewModel(
    getCoursesUseCase: GetCoursesUseCase,
    getCoursesProgressUseCase: GetCoursesProgressUseCase,
    getNextDeadlinesUseCase: GetNextDeadlinesUseCase,
    getRecentColorsUseCase: GetRecentColorsUseCase,
    private val addCourseUseCase: AddCourseUseCase,
    private val updateCourseUseCase: UpdateCourseUseCase,
    private val deleteCourseUseCase: DeleteCourseUseCase,
    private val addRecentColorUseCase: AddRecentColorUseCase,
    private val setCourseVisibilityUseCase: SetCourseVisibilityUseCase
) : ViewModel() {
    private val today = LocalDate.now()

    val uiState: StateFlow<CourseListUiState> = combine(
        getCoursesUseCase(),
        getCoursesProgressUseCase(),
        getNextDeadlinesUseCase(today),
        getRecentColorsUseCase()
    ) { courses, progress, nextDeadlines, recentColors ->
        CourseListUiState(
            courses = courses.map {
                CourseListItem(
                    course = it,
                    progress = progress[it.id] ?: LearningProgress.EMPTY,
                    nextDeadline = nextDeadlines[it.id]
                )
            },
            recentColors = recentColors,
            today = today,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, CourseListUiState())

    // onCreated receives the id of the new course: the screen opens it right away
    fun addCourse(name: String, color: Int, numberedChapters: Boolean) {
        viewModelScope.launch {
            addCourseUseCase(name, color, numberedChapters)
            addRecentColorUseCase(color)
        }
    }

    fun updateCourse(id: String, name: String, color: Int, numberedChapters: Boolean) {
        viewModelScope.launch {
            updateCourseUseCase(id, name, color, numberedChapters)
            addRecentColorUseCase(color)
        }
    }

    fun deleteCourse(id: String) {
        viewModelScope.launch { deleteCourseUseCase(id) }
    }

    fun setCourseVisibility(id: String, isPublic: Boolean) {
        viewModelScope.launch { setCourseVisibilityUseCase(id, isPublic) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CourseListViewModel(
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    getCoursesProgressUseCase = GetCoursesProgressUseCase(
                        chapterRepository = AppContainer.chapterRepository,
                        definitionRepository = AppContainer.definitionRepository
                    ),
                    getNextDeadlinesUseCase = GetNextDeadlinesUseCase(AppContainer.deadlineRepository),
                    getRecentColorsUseCase = GetRecentColorsUseCase(AppContainer.recentColorRepository),
                    addCourseUseCase = AddCourseUseCase(AppContainer.courseRepository),
                    updateCourseUseCase = UpdateCourseUseCase(AppContainer.courseRepository),
                    deleteCourseUseCase = AppContainer.deleteCourseUseCase(),
                    addRecentColorUseCase = AddRecentColorUseCase(AppContainer.recentColorRepository),
                    setCourseVisibilityUseCase = SetCourseVisibilityUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository
                    )
                )
            }
        }
    }
}
