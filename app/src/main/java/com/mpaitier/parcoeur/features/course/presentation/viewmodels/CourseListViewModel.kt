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
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class CourseListUiState(val courses: List<Course> = emptyList(), val isLoading: Boolean = true)

class CourseListViewModel(getCoursesUseCase: GetCoursesUseCase, private val addCourseUseCase: AddCourseUseCase) :
    ViewModel() {
    val uiState: StateFlow<CourseListUiState> = getCoursesUseCase()
        .map { courses -> CourseListUiState(courses = courses, isLoading = false) }
        .stateInViewModel(viewModelScope, CourseListUiState())

    // onCreated receives the id of the new course: the screen opens it right away
    fun addCourse(name: String, onCreated: (courseId: String) -> Unit) {
        viewModelScope.launch {
            val course = addCourseUseCase(name)
            onCreated(course.id)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CourseListViewModel(
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    addCourseUseCase = AddCourseUseCase(AppContainer.courseRepository)
                )
            }
        }
    }
}
