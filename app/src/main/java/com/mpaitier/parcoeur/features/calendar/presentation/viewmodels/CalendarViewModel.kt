package com.mpaitier.parcoeur.features.calendar.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.calendarMonths
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetAllChaptersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SortChaptersUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.domain.usecases.AddDeadlineUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlineDetailsUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.UpdateDeadlineUseCase
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineForm
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// months is the list scrolled from top to bottom; currentMonthIndex is where it opens
data class CalendarUiState(
    val months: List<YearMonth> = emptyList(),
    val currentMonthIndex: Int = 0,
    val today: LocalDate = LocalDate.now(),
    val deadlinesByDate: Map<LocalDate, List<DeadlineDetails>> = emptyMap(),
    val selectedDate: LocalDate? = null,
    val courses: List<Course> = emptyList(),
    val chaptersByCourse: Map<String, List<Chapter>> = emptyMap(),
    val isLoading: Boolean = true
) {
    // Deadlines of the day tapped by the user, shown at the bottom of the screen
    val selectedDeadlines: List<DeadlineDetails> get() = selectedDate?.let { deadlinesByDate[it] }.orEmpty()
}

class CalendarViewModel(
    getDeadlineDetailsUseCase: GetDeadlineDetailsUseCase,
    getCoursesUseCase: GetCoursesUseCase,
    getAllChaptersUseCase: GetAllChaptersUseCase,
    private val sortChaptersUseCase: SortChaptersUseCase,
    private val addDeadlineUseCase: AddDeadlineUseCase,
    private val updateDeadlineUseCase: UpdateDeadlineUseCase
) : ViewModel() {
    private val today = LocalDate.now()
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        getDeadlineDetailsUseCase(),
        selectedDate,
        getCoursesUseCase(),
        getAllChaptersUseCase()
    ) { deadlines, selected, courses, chapters ->
        val currentMonth = YearMonth.from(today)
        val months = calendarMonths(currentMonth, deadlines.map { YearMonth.from(it.deadline.date) }.toSet())
        CalendarUiState(
            months = months,
            currentMonthIndex = months.indexOf(currentMonth).coerceAtLeast(0),
            today = today,
            deadlinesByDate = deadlines.groupBy { it.deadline.date },
            selectedDate = selected,
            courses = courses,
            // Chapters listed in the order chosen for each course
            chaptersByCourse = courses.associate { course ->
                course.id to sortChaptersUseCase(chapters.filter { it.courseId == course.id }, course.chapterSortOrder)
            },
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, CalendarUiState())

    // Only days with deadlines can be selected
    fun selectDate(date: LocalDate) {
        selectedDate.value = date.takeIf { uiState.value.deadlinesByDate.containsKey(it) }
    }

    fun clearSelection() {
        selectedDate.value = null
    }

    fun addDeadline(courseId: String, form: DeadlineForm) {
        viewModelScope.launch {
            addDeadlineUseCase(courseId, form.title, form.date, form.chapterIds, form.reminderDays)
        }
    }

    fun updateDeadline(id: String, form: DeadlineForm) {
        viewModelScope.launch {
            updateDeadlineUseCase(id, form.title, form.date, form.chapterIds, form.reminderDays)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CalendarViewModel(
                    getDeadlineDetailsUseCase = GetDeadlineDetailsUseCase(
                        deadlineRepository = AppContainer.deadlineRepository,
                        courseRepository = AppContainer.courseRepository,
                        chapterRepository = AppContainer.chapterRepository
                    ),
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    getAllChaptersUseCase = GetAllChaptersUseCase(AppContainer.chapterRepository),
                    sortChaptersUseCase = SortChaptersUseCase(),
                    addDeadlineUseCase = AddDeadlineUseCase(AppContainer.deadlineRepository),
                    updateDeadlineUseCase = UpdateDeadlineUseCase(AppContainer.deadlineRepository)
                )
            }
        }
    }
}
