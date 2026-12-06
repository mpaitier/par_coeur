package com.mpaitier.parcoeur.features.course.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.AddCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.DeleteCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.RenameCourseUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetNextDeadlinesUseCase
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CourseListItem(val course: Course, val nextDeadline: Deadline?)

data class CourseListUiState(
    val courses: List<CourseListItem> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class CourseListViewModel(
    getCoursesUseCase: GetCoursesUseCase,
    getNextDeadlinesUseCase: GetNextDeadlinesUseCase,
    private val addCourseUseCase: AddCourseUseCase,
    private val renameCourseUseCase: RenameCourseUseCase,
    private val deleteCourseUseCase: DeleteCourseUseCase
) : ViewModel() {
    private val today = LocalDate.now()

    val uiState: StateFlow<CourseListUiState> = combine(
        getCoursesUseCase(),
        getNextDeadlinesUseCase(today)
    ) { courses, nextDeadlines ->
        CourseListUiState(
            courses = courses.map { CourseListItem(course = it, nextDeadline = nextDeadlines[it.id]) },
            today = today,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, CourseListUiState())

    // onCreated receives the id of the new course: the screen opens it right away
    fun addCourse(name: String, onCreated: (courseId: String) -> Unit) {
        viewModelScope.launch {
            val course = addCourseUseCase(name)
            onCreated(course.id)
        }
    }

    fun renameCourse(id: String, name: String) {
        viewModelScope.launch { renameCourseUseCase(id, name) }
    }

    fun deleteCourse(id: String) {
        viewModelScope.launch { deleteCourseUseCase(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CourseListViewModel(
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    getNextDeadlinesUseCase = GetNextDeadlinesUseCase(AppContainer.deadlineRepository),
                    addCourseUseCase = AddCourseUseCase(AppContainer.courseRepository),
                    renameCourseUseCase = RenameCourseUseCase(AppContainer.courseRepository),
                    deleteCourseUseCase = AppContainer.deleteCourseUseCase()
                )
            }
        }
    }
}
