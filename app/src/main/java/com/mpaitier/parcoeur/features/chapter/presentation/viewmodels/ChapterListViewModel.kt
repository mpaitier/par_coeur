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
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChapterNumbersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChaptersProgressUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetChaptersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.RenameChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SortChaptersUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.SetChapterSortOrderUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetNextDeadlinesUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.navigation.Route
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// number is null when the course does not number its chapters
data class ChapterListItem(val chapter: Chapter, val number: Int?, val progress: LearningProgress)

data class ChapterListUiState(
    val course: Course? = null,
    val chapters: List<ChapterListItem> = emptyList(),
    val nextDeadline: Deadline? = null,
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class ChapterListViewModel(
    savedStateHandle: SavedStateHandle,
    getCourseUseCase: GetCourseUseCase,
    getChaptersUseCase: GetChaptersUseCase,
    getChaptersProgressUseCase: GetChaptersProgressUseCase,
    getNextDeadlinesUseCase: GetNextDeadlinesUseCase,
    private val sortChaptersUseCase: SortChaptersUseCase,
    private val getChapterNumbersUseCase: GetChapterNumbersUseCase,
    private val addChapterUseCase: AddChapterUseCase,
    private val renameChapterUseCase: RenameChapterUseCase,
    private val deleteChapterUseCase: DeleteChapterUseCase,
    private val setChapterSortOrderUseCase: SetChapterSortOrderUseCase
) : ViewModel() {
    private val courseId = savedStateHandle.toRoute<Route.ChapterList>().courseId
    private val today = LocalDate.now()

    val uiState: StateFlow<ChapterListUiState> = combine(
        getCourseUseCase(courseId),
        getChaptersUseCase(courseId),
        getChaptersProgressUseCase(),
        getNextDeadlinesUseCase(today)
    ) { course, chapters, progress, nextDeadlines ->
        ChapterListUiState(
            course = course,
            chapters = buildItems(course, chapters, progress),
            nextDeadline = nextDeadlines[courseId],
            today = today,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, ChapterListUiState())

    private fun buildItems(
        course: Course?,
        chapters: List<Chapter>,
        progress: Map<String, LearningProgress>
    ): List<ChapterListItem> {
        val numbers = if (course?.numberedChapters == true) getChapterNumbersUseCase(chapters) else emptyMap()
        val sortOrder = course?.chapterSortOrder ?: return emptyList()
        return sortChaptersUseCase(chapters, sortOrder).map {
            ChapterListItem(chapter = it, number = numbers[it.id], progress = progress[it.id] ?: LearningProgress.EMPTY)
        }
    }

    fun setSortOrder(sortOrder: ChapterSortOrder) {
        viewModelScope.launch { setChapterSortOrderUseCase(courseId, sortOrder) }
    }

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
                    getChaptersProgressUseCase = GetChaptersProgressUseCase(AppContainer.definitionRepository),
                    getNextDeadlinesUseCase = GetNextDeadlinesUseCase(AppContainer.deadlineRepository),
                    sortChaptersUseCase = SortChaptersUseCase(),
                    getChapterNumbersUseCase = GetChapterNumbersUseCase(),
                    addChapterUseCase = AddChapterUseCase(AppContainer.chapterRepository),
                    renameChapterUseCase = RenameChapterUseCase(AppContainer.chapterRepository),
                    deleteChapterUseCase = AppContainer.deleteChapterUseCase(),
                    setChapterSortOrderUseCase = SetChapterSortOrderUseCase(AppContainer.courseRepository)
                )
            }
        }
    }
}
