package com.mpaitier.parcoeur.features.course.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CourseListUiState(val courses: List<Course> = emptyList(), val isLoading: Boolean = true)

class CourseListViewModel(getCoursesUseCase: GetCoursesUseCase) : ViewModel() {
    val uiState: StateFlow<CourseListUiState> = getCoursesUseCase()
        .map { courses -> CourseListUiState(courses = courses, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CourseListUiState()
        )

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CourseListViewModel(getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository))
            }
        }
    }
}
