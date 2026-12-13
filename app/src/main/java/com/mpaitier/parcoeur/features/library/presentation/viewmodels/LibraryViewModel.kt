package com.mpaitier.parcoeur.features.library.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetAllChaptersUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.AddRecentColorUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.GetRecentColorsUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.CopyImagesUseCase
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.LibrarySearchResults
import com.mpaitier.parcoeur.features.library.domain.usecases.ArrangeLibraryResultsUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyChapterUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyCourseUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyDefinitionUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyFlashcardUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.ObserveAddedSourcesUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.SearchLibraryUseCase
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.domain.usecases.BlockAuthorUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.GetBlockedUsersUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.ReportLibraryEntryUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.usecases.AddYearUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.GetYearsUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.MatchYearPlaceUseCase
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// A course of the user and its chapters, to choose where a copy goes
data class CopyTarget(val course: Course, val chapters: List<Chapter>)

// Result of the last copy or report, shown under the search field
sealed interface LibraryMessage {
    data class Copied(val targetName: String) : LibraryMessage

    data object CopyFailed : LibraryMessage

    data object Reported : LibraryMessage

    data object ReportFailed : LibraryMessage

    data class Blocked(val username: String) : LibraryMessage
}

data class LibraryUiState(
    val query: String = "",
    val type: LibraryItemType = LibraryItemType.COURSE,
    // Hides the items the user already copied
    val onlyNotAdded: Boolean = false,
    // Entries returned by the last search, before they are arranged, and the
    // query that found them (the field may have changed since)
    val entries: List<LibraryEntry> = emptyList(),
    val searchedQuery: String = "",
    // Opens the section of the items found through their course or chapter
    val relatedExpanded: Boolean = false,
    val isSearching: Boolean = false,
    // false until the first search: the screen explains what can be searched
    val hasSearched: Boolean = false,
    val searchFailed: Boolean = false,
    val isCopying: Boolean = false,
    val message: LibraryMessage? = null,
    // Set once a course was copied: the screen opens it, in its year and period
    val copiedCourse: CopiedCourse? = null
)

data class CopiedCourse(val courseId: String, val place: YearPlace)

class LibraryViewModel(
    getCoursesUseCase: GetCoursesUseCase,
    getAllChaptersUseCase: GetAllChaptersUseCase,
    getYearsUseCase: GetYearsUseCase,
    getRecentColorsUseCase: GetRecentColorsUseCase,
    private val matchYearPlaceUseCase: MatchYearPlaceUseCase,
    private val addYearUseCase: AddYearUseCase,
    private val addRecentColorUseCase: AddRecentColorUseCase,
    observeAddedSourcesUseCase: ObserveAddedSourcesUseCase,
    private val arrangeLibraryResultsUseCase: ArrangeLibraryResultsUseCase,
    private val searchLibraryUseCase: SearchLibraryUseCase,
    private val copyCourseUseCase: CopyCourseUseCase,
    private val copyChapterUseCase: CopyChapterUseCase,
    private val copyDefinitionUseCase: CopyDefinitionUseCase,
    private val copyFlashcardUseCase: CopyFlashcardUseCase,
    private val reportLibraryEntryUseCase: ReportLibraryEntryUseCase,
    getBlockedUsersUseCase: GetBlockedUsersUseCase,
    private val blockAuthorUseCase: BlockAuthorUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(LibraryUiState())

    // Read directly by the search field: an update that goes through another
    // flow would reach the field late and move its cursor
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    // What the screen lists: direct matches, then those found through their
    // course or chapter. Arranged again whenever the user copies or deletes
    // something, so a copied item turns into "already added" right away, and
    // whenever an author is blocked, so their items disappear at once.
    val results: StateFlow<LibrarySearchResults> =
        combine(_state, observeAddedSourcesUseCase(), getBlockedUsersUseCase()) { current, added, blocked ->
            arrangeLibraryResultsUseCase(
                entries = current.entries,
                query = current.searchedQuery,
                added = added,
                onlyNotAdded = current.onlyNotAdded,
                blockedUserIds = blocked.mapTo(HashSet()) { it.userId }
            )
        }.stateInViewModel(viewModelScope, LibrarySearchResults())

    // Courses of the user, each with its chapters sorted by position
    val copyTargets: StateFlow<List<CopyTarget>> =
        combine(getCoursesUseCase(), getAllChaptersUseCase()) { courses, chapters ->
            val chaptersByCourse = chapters.groupBy { it.courseId }
            courses.map { course -> CopyTarget(course, chaptersByCourse[course.id].orEmpty().sortedBy { it.position }) }
        }.stateInViewModel(viewModelScope, emptyList())

    // Years of the user, where a copied course can go
    val years: StateFlow<List<StudyYear>> = getYearsUseCase().stateInViewModel(viewModelScope, emptyList())

    val recentColors: StateFlow<List<Int>> = getRecentColorsUseCase().stateInViewModel(viewModelScope, emptyList())

    private var searchJob: Job? = null

    fun onQueryChange(query: String) = _state.update { it.copy(query = query) }

    fun onTypeChange(type: LibraryItemType) {
        _state.update { it.copy(type = type) }
        if (_state.value.hasSearched) search()
    }

    fun onOnlyNotAddedChange(onlyNotAdded: Boolean) = _state.update { it.copy(onlyNotAdded = onlyNotAdded) }

    fun onRelatedExpandedChange(expanded: Boolean) = _state.update { it.copy(relatedExpanded = expanded) }

    // A new search replaces the one still running
    fun search() {
        val current = _state.value
        searchJob?.cancel()
        _state.update { it.copy(isSearching = true, searchFailed = false, message = null) }
        searchJob = viewModelScope.launch {
            val result = searchLibraryUseCase(current.query, current.type)
            _state.update {
                it.copy(
                    entries = result.getOrDefault(emptyList()),
                    searchedQuery = current.query,
                    relatedExpanded = false,
                    isSearching = false,
                    hasSearched = true,
                    searchFailed = result.isFailure
                )
            }
        }
    }

    // The year and period offered first for a copied course: those of the author, among the user's years
    fun suggestedPlace(entry: LibraryEntry): YearPlace =
        matchYearPlaceUseCase(years.value, entry.level, entry.naming, entry.periodType, entry.period)

    fun copyCourse(entry: LibraryEntry, place: YearPlace) = copy(targetName = "") {
        copyCourseUseCase(entry.itemId, place).onSuccess { courseId ->
            _state.update { it.copy(copiedCourse = CopiedCourse(courseId, place)) }
        }
    }

    // A year created from the copy dialog, selected there once saved
    fun addYear(draft: YearDraft, onCreated: (StudyYear) -> Unit) {
        viewModelScope.launch {
            onCreated(addYearUseCase(draft.level, draft.naming, draft.color, draft.periodType))
            addRecentColorUseCase(draft.color)
        }
    }

    fun copyChapter(entry: LibraryEntry, target: Course) = copy(targetName = target.name) {
        copyChapterUseCase(entry.itemId, target.id)
    }

    fun copyDefinition(entry: LibraryEntry, target: Chapter) = copy(targetName = target.title) {
        copyDefinitionUseCase(entry.itemId, target.id)
    }

    fun copyFlashcard(entry: LibraryEntry, target: Chapter) = copy(targetName = target.title) {
        copyFlashcardUseCase(entry.itemId, target.id)
    }

    // Saved in the Firestore cache right away, sent once online
    fun report(entry: LibraryEntry, target: ReportTarget, reason: ReportReason, comment: String) {
        viewModelScope.launch {
            val sent = reportLibraryEntryUseCase(entry, target, reason, comment)
            _state.update { it.copy(message = if (sent) LibraryMessage.Reported else LibraryMessage.ReportFailed) }
        }
    }

    fun blockAuthor(entry: LibraryEntry) {
        viewModelScope.launch {
            if (blockAuthorUseCase(entry.ownerId, entry.author)) {
                _state.update { it.copy(message = LibraryMessage.Blocked(entry.author)) }
            }
        }
    }

    // Called once the copied course is opened
    fun onCourseOpened() = _state.update { it.copy(copiedCourse = null) }

    private fun copy(targetName: String, action: suspend () -> Result<*>) {
        if (_state.value.isCopying) return
        _state.update { it.copy(isCopying = true, message = null) }
        viewModelScope.launch {
            val result = action()
            _state.update {
                it.copy(
                    isCopying = false,
                    message = if (result.isSuccess) LibraryMessage.Copied(targetName) else LibraryMessage.CopyFailed
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val library = AppContainer.libraryRepository
                val addChapter = AddChapterUseCase(AppContainer.chapterRepository, AppContainer.courseRepository)
                val addDefinition =
                    AddDefinitionUseCase(AppContainer.definitionRepository, AppContainer.chapterRepository)
                val addFlashcard = AddFlashcardUseCase(AppContainer.flashcardRepository, AppContainer.chapterRepository)
                val copyImages = CopyImagesUseCase(AppContainer.imageRepository)
                LibraryViewModel(
                    getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                    getAllChaptersUseCase = GetAllChaptersUseCase(AppContainer.chapterRepository),
                    getYearsUseCase = GetYearsUseCase(AppContainer.yearRepository),
                    getRecentColorsUseCase = GetRecentColorsUseCase(AppContainer.recentColorRepository),
                    matchYearPlaceUseCase = MatchYearPlaceUseCase(),
                    addYearUseCase = AddYearUseCase(AppContainer.yearRepository),
                    addRecentColorUseCase = AddRecentColorUseCase(AppContainer.recentColorRepository),
                    observeAddedSourcesUseCase = ObserveAddedSourcesUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    arrangeLibraryResultsUseCase = ArrangeLibraryResultsUseCase(),
                    searchLibraryUseCase = SearchLibraryUseCase(library),
                    copyCourseUseCase = CopyCourseUseCase(
                        library,
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository,
                        copyImages
                    ),
                    copyChapterUseCase = CopyChapterUseCase(
                        library,
                        addChapter,
                        addDefinition,
                        addFlashcard,
                        copyImages
                    ),
                    copyDefinitionUseCase = CopyDefinitionUseCase(library, addDefinition, copyImages),
                    copyFlashcardUseCase = CopyFlashcardUseCase(library, addFlashcard, copyImages),
                    reportLibraryEntryUseCase = ReportLibraryEntryUseCase(AppContainer.reportRepository),
                    getBlockedUsersUseCase = GetBlockedUsersUseCase(AppContainer.blockRepository),
                    blockAuthorUseCase = BlockAuthorUseCase(AppContainer.blockRepository)
                )
            }
        }
    }
}
