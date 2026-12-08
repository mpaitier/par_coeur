package com.mpaitier.parcoeur.features.year.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.color.domain.usecases.AddRecentColorUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.GetRecentColorsUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.usecases.AddYearUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.DeleteYearUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.GetYearsUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.UpdateYearUseCase
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// A year and the number of courses in each of its periods
data class YearListItem(val year: StudyYear, val courseCounts: Map<Int, Int>) {
    val courseCount: Int get() = courseCounts.values.sum()
}

data class YearListUiState(
    val years: List<YearListItem> = emptyList(),
    // Courses created before years existed, listed under "no year"
    val unplacedCourseCount: Int = 0,
    val recentColors: List<Int> = emptyList(),
    val isLoading: Boolean = true
)

class YearListViewModel(
    getYearsUseCase: GetYearsUseCase,
    getCoursesUseCase: GetCoursesUseCase,
    getRecentColorsUseCase: GetRecentColorsUseCase,
    private val addYearUseCase: AddYearUseCase,
    private val updateYearUseCase: UpdateYearUseCase,
    private val deleteYearUseCase: DeleteYearUseCase,
    private val addRecentColorUseCase: AddRecentColorUseCase
) : ViewModel() {
    // Year just created: the screen opens its periods right away, like a new course opens
    private val _newYearId = MutableStateFlow<String?>(null)
    val newYearId: StateFlow<String?> = _newYearId.asStateFlow()

    val uiState: StateFlow<YearListUiState> = combine(
        getYearsUseCase(),
        getCoursesUseCase(),
        getRecentColorsUseCase()
    ) { years, courses, recentColors ->
        val coursesByYear = courses.groupBy { it.yearId }
        YearListUiState(
            years = years.map { year ->
                YearListItem(
                    year = year,
                    courseCounts = coursesByYear[year.id].orEmpty().groupingBy { it.period }.eachCount()
                )
            },
            unplacedCourseCount = coursesByYear[""].orEmpty().size,
            recentColors = recentColors,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, YearListUiState())

    fun addYear(draft: YearDraft) {
        viewModelScope.launch {
            _newYearId.value = addYearUseCase(draft.level, draft.naming, draft.color, draft.periodType).id
            addRecentColorUseCase(draft.color)
        }
    }

    fun onNewYearShown() {
        _newYearId.value = null
    }

    fun updateYear(id: String, draft: YearDraft) {
        viewModelScope.launch {
            updateYearUseCase(id, draft.level, draft.naming, draft.color, draft.periodType)
            addRecentColorUseCase(draft.color)
        }
    }

    fun deleteYear(id: String) {
        viewModelScope.launch { deleteYearUseCase(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                YearListViewModel(
                    getYearsUseCase = GetYearsUseCase(AppContainer.yearRepository),
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    getRecentColorsUseCase = GetRecentColorsUseCase(AppContainer.recentColorRepository),
                    addYearUseCase = AddYearUseCase(AppContainer.yearRepository),
                    updateYearUseCase = UpdateYearUseCase(AppContainer.yearRepository, AppContainer.courseRepository),
                    deleteYearUseCase = AppContainer.deleteYearUseCase(),
                    addRecentColorUseCase = AddRecentColorUseCase(AppContainer.recentColorRepository)
                )
            }
        }
    }
}
