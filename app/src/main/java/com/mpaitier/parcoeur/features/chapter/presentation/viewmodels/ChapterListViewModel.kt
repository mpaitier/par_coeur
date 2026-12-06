package com.mpaitier.parcoeur.features.chapter.presentation.viewmodels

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
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.DeleteChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChaptersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.RenameChapterUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCourseUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ChapterListUiState(
    val courseName: String = "",
    val chapters: List<Chapter> = emptyList(),
    val isLoading: Boolean = true
)

class ChapterListViewModel(
    savedStateHandle: SavedStateHandle,
    getCourseUseCase: GetCourseUseCase,
    getChaptersUseCase: GetChaptersUseCase,
    private val addChapterUseCase: AddChapterUseCase,
    private val renameChapterUseCase: RenameChapterUseCase,
    private val deleteChapterUseCase: DeleteChapterUseCase
) : ViewModel() {
    private val courseId = savedStateHandle.toRoute<Route.ChapterList>().courseId

    val uiState: StateFlow<ChapterListUiState> = combine(
        getCourseUseCase(courseId),
        getChaptersUseCase(courseId)
    ) { course, chapters ->
        ChapterListUiState(courseName = course?.name.orEmpty(), chapters = chapters, isLoading = false)
    }.stateInViewModel(viewModelScope, ChapterListUiState())

    fun addChapter(title: String) {
        viewModelScope.launch { addChapterUseCase(courseId, title) }
    }

    fun renameChapter(id: String, title: String) {
        viewModelScope.launch { renameChapterUseCase(id, title) }
    }

    fun deleteChapter(id: String) {
        viewModelScope.launch { deleteChapterUseCase(id) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ChapterListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getCourseUseCase = GetCourseUseCase(AppContainer.courseRepository),
                    getChaptersUseCase = GetChaptersUseCase(AppContainer.chapterRepository),
                    addChapterUseCase = AddChapterUseCase(AppContainer.chapterRepository),
                    renameChapterUseCase = RenameChapterUseCase(AppContainer.chapterRepository),
                    deleteChapterUseCase = AppContainer.deleteChapterUseCase()
                )
            }
        }
    }
}
