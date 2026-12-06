package com.mpaitier.parcoeur.features.deadline.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCourseUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.AddDeadlineUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.DeleteDeadlineUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetDeadlinesUseCase
import com.mpaitier.parcoeur.features.deadline.domain.usecases.UpdateDeadlineUseCase
import com.mpaitier.parcoeur.navigation.Route
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DeadlineListUiState(
    val courseName: String = "",
    val deadlines: List<Deadline> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class DeadlineListViewModel(
    savedStateHandle: SavedStateHandle,
    getCourseUseCase: GetCourseUseCase,
    getDeadlinesUseCase: GetDeadlinesUseCase,
    private val addDeadlineUseCase: AddDeadlineUseCase,
    private val updateDeadlineUseCase: UpdateDeadlineUseCase,
    private val deleteDeadlineUseCase: DeleteDeadlineUseCase
) : ViewModel() {
    private val courseId = savedStateHandle.toRoute<Route.DeadlineList>().courseId

    val uiState: StateFlow<DeadlineListUiState> = combine(
        getCourseUseCase(courseId),
        getDeadlinesUseCase(courseId)
    ) { course, deadlines ->
        DeadlineListUiState(courseName = course?.name.orEmpty(), deadlines = deadlines, isLoading = false)
    }.stateInViewModel(viewModelScope, DeadlineListUiState())

    fun addDeadline(title: String, date: LocalDate) {
        viewModelScope.launch { addDeadlineUseCase(courseId, title, date) }
    }

    fun updateDeadline(id: String, title: String, date: LocalDate) {
        val current = uiState.value.deadlines.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            updateDeadlineUseCase(id, title, date, current.chapterIds, current.reminderDays)
        }
    }

    fun deleteDeadline(id: String) {
        viewModelScope.launch { deleteDeadlineUseCase(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = AppContainer.deadlineRepository
                DeadlineListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getCourseUseCase = GetCourseUseCase(AppContainer.courseRepository),
                    getDeadlinesUseCase = GetDeadlinesUseCase(repository),
                    addDeadlineUseCase = AddDeadlineUseCase(repository),
                    updateDeadlineUseCase = UpdateDeadlineUseCase(repository),
                    deleteDeadlineUseCase = DeleteDeadlineUseCase(repository)
                )
            }
        }
    }
}
