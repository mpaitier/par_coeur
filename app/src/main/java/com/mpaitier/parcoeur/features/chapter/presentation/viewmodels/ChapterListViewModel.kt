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
import com.mpaitier.parcoeur.features.chapter.domain.usecases.ReorderChaptersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SetChapterTeachersUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SetChapterVisibilityUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.SortChaptersUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.AddTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCourseUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.RemoveTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.RenameTeacherUseCase
import com.mpaitier.parcoeur.features.course.domain.usecases.SetChapterSortOrderUseCase
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.usecases.GetUpcomingDeadlinesUseCase
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.GetCourseFlashcardsUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.PickFlashcardsUseCase
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.learning.domain.usecases.GetCourseDefinitionsUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.GetReviewStatsUseCase
import com.mpaitier.parcoeur.features.learning.domain.usecases.PickExerciseDefinitionsUseCase
import com.mpaitier.parcoeur.navigation.Route
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// number is null when the course does not number its chapters
// teacherNames are the names of the course teachers chosen for the chapter
data class ChapterListItem(
    val chapter: Chapter,
    val number: Int?,
    val progress: LearningProgress,
    val teacherNames: List<String> = emptyList(),
    val stats: ReviewStats = ReviewStats.EMPTY
)

// reorderChapters is not null while the user reorders the chapters, in the order being built.
// deadlines are the upcoming ones of the course, the closest first.
data class ChapterListUiState(
    val course: Course? = null,
    val chapters: List<ChapterListItem> = emptyList(),
    val reorderChapters: List<Chapter>? = null,
    val deadlines: List<Deadline> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val isLoading: Boolean = true
)

class ChapterListViewModel(
    savedStateHandle: SavedStateHandle,
    getCourseUseCase: GetCourseUseCase,
    getChaptersUseCase: GetChaptersUseCase,
    getChaptersProgressUseCase: GetChaptersProgressUseCase,
    getReviewStatsUseCase: GetReviewStatsUseCase,
    getUpcomingDeadlinesUseCase: GetUpcomingDeadlinesUseCase,
    private val sortChaptersUseCase: SortChaptersUseCase,
    private val getChapterNumbersUseCase: GetChapterNumbersUseCase,
    private val addChapterUseCase: AddChapterUseCase,
    private val renameChapterUseCase: RenameChapterUseCase,
    private val deleteChapterUseCase: DeleteChapterUseCase,
    private val setChapterSortOrderUseCase: SetChapterSortOrderUseCase,
    private val reorderChaptersUseCase: ReorderChaptersUseCase,
    private val addTeacherUseCase: AddTeacherUseCase,
    private val renameTeacherUseCase: RenameTeacherUseCase,
    private val removeTeacherUseCase: RemoveTeacherUseCase,
    private val setChapterTeachersUseCase: SetChapterTeachersUseCase,
    private val setChapterVisibilityUseCase: SetChapterVisibilityUseCase,
    getCourseDefinitionsUseCase: GetCourseDefinitionsUseCase,
    private val pickExerciseDefinitionsUseCase: PickExerciseDefinitionsUseCase,
    getCourseFlashcardsUseCase: GetCourseFlashcardsUseCase,
    private val pickFlashcardsUseCase: PickFlashcardsUseCase
) : ViewModel() {
    private val courseId = savedStateHandle.toRoute<Route.ChapterList>().courseId
    private val today = LocalDate.now()

    // Ids in the order chosen so far, null outside reorder mode
    private val reorderIds = MutableStateFlow<List<String>?>(null)

    // Definitions of the whole course, for the learning games. Read on demand
    // by the games dialog, so kept up to date even without a collector.
    private val courseDefinitions: StateFlow<List<Definition>> =
        getCourseDefinitionsUseCase(courseId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Flashcards of the whole course, read the same way by the exercises dialog
    private val courseFlashcards: StateFlow<List<Flashcard>> =
        getCourseFlashcardsUseCase(courseId).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<ChapterListUiState> = combine(
        getCourseUseCase(courseId),
        getChaptersUseCase(courseId),
        combine(getChaptersProgressUseCase(), getReviewStatsUseCase.byChapter(), ::Pair),
        getUpcomingDeadlinesUseCase(courseId, today),
        reorderIds
    ) { course, chapters, (progress, stats), deadlines, ids ->
        val chaptersById = chapters.associateBy { it.id }
        ChapterListUiState(
            course = course,
            chapters = buildItems(course, chapters, progress, stats),
            reorderChapters = ids?.mapNotNull { chaptersById[it] },
            deadlines = deadlines,
            today = today,
            isLoading = false
        )
    }.stateInViewModel(viewModelScope, ChapterListUiState())

    private fun buildItems(
        course: Course?,
        chapters: List<Chapter>,
        progress: Map<String, LearningProgress>,
        stats: Map<String, ReviewStats>
    ): List<ChapterListItem> {
        val numbers = if (course?.numberedChapters == true) getChapterNumbersUseCase(chapters) else emptyMap()
        val sortOrder = course?.chapterSortOrder ?: return emptyList()
        val teacherNames = course.teachers.associate { it.id to it.name }
        return sortChaptersUseCase(chapters, sortOrder).map {
            ChapterListItem(
                chapter = it,
                number = numbers[it.id],
                progress = progress[it.id] ?: LearningProgress.EMPTY,
                teacherNames = it.teacherIds.mapNotNull { id -> teacherNames[id] },
                stats = stats[it.id] ?: ReviewStats.EMPTY
            )
        }
    }

    // Sorting by number first lets the user check and change the order
    fun setSortOrder(sortOrder: ChapterSortOrder) {
        if (sortOrder == ChapterSortOrder.NUMBER) {
            startReordering()
        } else {
            viewModelScope.launch { setChapterSortOrderUseCase(courseId, sortOrder) }
        }
    }

    private fun startReordering() {
        val byNumber = sortChaptersUseCase(uiState.value.chapters.map { it.chapter }, ChapterSortOrder.NUMBER)
        reorderIds.value = byNumber.map { it.id }
    }

    // offset is -1 to move up, +1 to move down
    fun moveChapter(id: String, offset: Int) {
        reorderIds.update { ids ->
            val list = ids?.toMutableList() ?: return@update ids
            val from = list.indexOf(id)
            val to = from + offset
            if (from == -1 || to !in list.indices) return@update ids
            list.add(to, list.removeAt(from))
            list
        }
    }

    fun confirmReordering() {
        val ids = reorderIds.value ?: return
        reorderIds.value = null
        viewModelScope.launch {
            reorderChaptersUseCase(ids)
            setChapterSortOrderUseCase(courseId, ChapterSortOrder.NUMBER)
        }
    }

    fun cancelReordering() {
        reorderIds.value = null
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

    fun addTeacher(name: String) {
        viewModelScope.launch { addTeacherUseCase(courseId, name) }
    }

    fun renameTeacher(teacherId: String, name: String) {
        viewModelScope.launch { renameTeacherUseCase(courseId, teacherId, name) }
    }

    fun removeTeacher(teacherId: String) {
        viewModelScope.launch { removeTeacherUseCase(courseId, teacherId) }
    }

    fun setChapterTeachers(chapterId: String, teacherIds: List<String>) {
        viewModelScope.launch { setChapterTeachersUseCase(chapterId, teacherIds) }
    }

    fun countDefinitions(filter: ExerciseFilter): Int =
        pickExerciseDefinitionsUseCase.count(courseDefinitions.value, filter)

    // Ids of the definitions to practice, in order: one at random or all of them shuffled
    fun pickDefinitions(filter: ExerciseFilter, all: Boolean): List<String> = if (all) {
        pickExerciseDefinitionsUseCase.all(courseDefinitions.value, filter)
    } else {
        pickExerciseDefinitionsUseCase.one(courseDefinitions.value, filter)
    }

    fun countFlashcards(filter: FlashcardFilter): Int = pickFlashcardsUseCase.count(courseFlashcards.value, filter)

    // Ids of the flashcards to answer, in order: one at random or all of them shuffled
    fun pickFlashcards(filter: FlashcardFilter, all: Boolean): List<String> = if (all) {
        pickFlashcardsUseCase.all(courseFlashcards.value, filter)
    } else {
        pickFlashcardsUseCase.one(courseFlashcards.value, filter)
    }

    fun setChapterVisibility(chapterId: String, isPublic: Boolean) {
        viewModelScope.launch { setChapterVisibilityUseCase(chapterId, isPublic) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ChapterListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    getCourseUseCase = GetCourseUseCase(AppContainer.courseRepository),
                    getChaptersUseCase = GetChaptersUseCase(AppContainer.chapterRepository),
                    getChaptersProgressUseCase = GetChaptersProgressUseCase(AppContainer.definitionRepository),
                    getReviewStatsUseCase = GetReviewStatsUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    getUpcomingDeadlinesUseCase = GetUpcomingDeadlinesUseCase(AppContainer.deadlineRepository),
                    sortChaptersUseCase = SortChaptersUseCase(),
                    getChapterNumbersUseCase = GetChapterNumbersUseCase(),
                    addChapterUseCase = AddChapterUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.courseRepository
                    ),
                    renameChapterUseCase = RenameChapterUseCase(AppContainer.chapterRepository),
                    deleteChapterUseCase = AppContainer.deleteChapterUseCase(),
                    setChapterSortOrderUseCase = SetChapterSortOrderUseCase(AppContainer.courseRepository),
                    reorderChaptersUseCase = ReorderChaptersUseCase(AppContainer.chapterRepository),
                    addTeacherUseCase = AddTeacherUseCase(AppContainer.courseRepository),
                    renameTeacherUseCase = RenameTeacherUseCase(AppContainer.courseRepository),
                    removeTeacherUseCase = RemoveTeacherUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository
                    ),
                    setChapterTeachersUseCase = SetChapterTeachersUseCase(AppContainer.chapterRepository),
                    setChapterVisibilityUseCase = SetChapterVisibilityUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.courseRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    getCourseDefinitionsUseCase = GetCourseDefinitionsUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository
                    ),
                    pickExerciseDefinitionsUseCase = PickExerciseDefinitionsUseCase(),
                    getCourseFlashcardsUseCase = GetCourseFlashcardsUseCase(
                        AppContainer.chapterRepository,
                        AppContainer.flashcardRepository
                    ),
                    pickFlashcardsUseCase = PickFlashcardsUseCase()
                )
            }
        }
    }
}
