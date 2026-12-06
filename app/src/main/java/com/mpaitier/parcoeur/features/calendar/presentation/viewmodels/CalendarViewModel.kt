package com.mpaitier.parcoeur.features.calendar.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlineDetailsUseCase
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

data class CalendarUiState(
    val month: YearMonth = YearMonth.now(),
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
    private val month = MutableStateFlow(YearMonth.from(today))
    private val selectedDate = MutableStateFlow<LocalDate?>(null)

    val uiState: StateFlow<CalendarUiState> = combine(
        getDeadlineDetailsUseCase(),
        month,
        selectedDate
    ) { deadlines, displayedMonth, selected ->
        CalendarUiState(
            month = displayedMonth,
            today = today,
            deadlinesByDate = deadlines.groupBy { it.deadline.date },
            selectedDate = selected,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, CalendarUiState())

    fun showPreviousMonth() {
        month.update { it.minusMonths(1) }
    }

    fun showNextMonth() {
        month.update { it.plusMonths(1) }
    }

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
