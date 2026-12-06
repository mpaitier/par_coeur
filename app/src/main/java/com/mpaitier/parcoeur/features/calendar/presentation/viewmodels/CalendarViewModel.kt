package com.mpaitier.parcoeur.features.calendar.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.calendarMonths
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlineDetailsUseCase
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

// months is the list scrolled from top to bottom; currentMonthIndex is where it opens
data class CalendarUiState(
    val months: List<YearMonth> = emptyList(),
    val currentMonthIndex: Int = 0,
    val today: LocalDate = LocalDate.now(),
    val deadlinesByDate: Map<LocalDate, List<DeadlineDetails>> = emptyMap(),
    val selectedDate: LocalDate? = null,
    val isLoading: Boolean = true
) {
    // Deadlines of the day tapped by the user, shown at the bottom of the screen
    val selectedDeadlines: List<DeadlineDetails> get() = selectedDate?.let { deadlinesByDate[it] }.orEmpty()
}

class CalendarViewModel(getDeadlineDetailsUseCase: GetDeadlineDetailsUseCase) : ViewModel() {
    private val today = LocalDate.now()
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        getDeadlineDetailsUseCase(),
        selectedDate
    ) { deadlines, selected ->
        val currentMonth = YearMonth.from(today)
        val months = calendarMonths(currentMonth, deadlines.map { YearMonth.from(it.deadline.date) }.toSet())
        CalendarUiState(
            months = months,
            currentMonthIndex = months.indexOf(currentMonth).coerceAtLeast(0),
            today = today,
            deadlinesByDate = deadlines.groupBy { it.deadline.date },
            selectedDate = selected,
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CalendarViewModel(
                    getDeadlineDetailsUseCase = GetDeadlineDetailsUseCase(
                        deadlineRepository = AppContainer.deadlineRepository,
                        courseRepository = AppContainer.courseRepository,
                        chapterRepository = AppContainer.chapterRepository
                    )
                )
            }
        }
    }
}
