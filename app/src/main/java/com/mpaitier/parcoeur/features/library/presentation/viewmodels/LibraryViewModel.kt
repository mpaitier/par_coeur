package com.mpaitier.parcoeur.features.library.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorSummary
import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.LibrarySearchResults
import com.mpaitier.parcoeur.features.library.domain.usecases.ArrangeLibraryResultsUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.GetFollowedUsersUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.ObserveAddedSourcesUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.SearchAuthorsUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.SearchLibraryUseCase
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.domain.usecases.BlockAuthorUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.GetBlockedUsersUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.ReportLibraryEntryUseCase
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    // Searches usernames instead of items: the results open the page of a user
    val searchUsers: Boolean = false,
    // Hides the items the user already copied
    val onlyNotAdded: Boolean = false,
    // Entries returned by the last search, before they are arranged, and the
    // query that found them (the field may have changed since)
    val entries: List<LibraryEntry> = emptyList(),
    val foundAuthors: List<AuthorSummary> = emptyList(),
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
    createCopier: (CoroutineScope) -> LibraryCopier,
    observeAddedSourcesUseCase: ObserveAddedSourcesUseCase,
    private val arrangeLibraryResultsUseCase: ArrangeLibraryResultsUseCase,
    private val searchLibraryUseCase: SearchLibraryUseCase,
    private val searchAuthorsUseCase: SearchAuthorsUseCase,
    private val reportLibraryEntryUseCase: ReportLibraryEntryUseCase,
    getBlockedUsersUseCase: GetBlockedUsersUseCase,
    private val blockAuthorUseCase: BlockAuthorUseCase,
    getFollowedUsersUseCase: GetFollowedUsersUseCase,
    observeNetworkUseCase: ObserveNetworkUseCase
) : ViewModel() {
    private val blockedUsers = getBlockedUsersUseCase()

    // Offline, the screen says so instead of searching: Firestore would answer
    // from its cache, with old or missing results and no error
    val isOnline: StateFlow<Boolean> = observeNetworkUseCase()

    private val _state = MutableStateFlow(LibraryUiState())

    // Read directly by the search field: an update that goes through another
    // flow would reach the field late and move its cursor
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    // Where a copy can go, read by the copy dialog
    val copier: LibraryCopier = createCopier(viewModelScope)

    // What the screen lists: direct matches, then those found through their
    // course or chapter. Arranged again whenever the user copies or deletes
    // something, so a copied item turns into "already added" right away, and
    // whenever an author is blocked, so their items disappear at once.
    val results: StateFlow<LibrarySearchResults> =
        combine(_state, observeAddedSourcesUseCase(), blockedUsers) { current, added, blocked ->
            arrangeLibraryResultsUseCase(
                entries = current.entries,
                query = current.searchedQuery,
                added = added,
                onlyNotAdded = current.onlyNotAdded,
                blockedUserIds = blocked.mapTo(HashSet()) { it.userId }
            )
        }.stateInViewModel(viewModelScope, LibrarySearchResults())

    // Users found by their username, without those the user blocked
    val authors: StateFlow<List<AuthorSummary>> = combine(_state, blockedUsers) { current, blocked ->
        val blockedIds = blocked.mapTo(HashSet()) { it.userId }
        current.foundAuthors.filterNot { it.ownerId in blockedIds }
    }.stateInViewModel(viewModelScope, emptyList())

    // Shown before a search, and in the users filter while the field is empty
    val followedUsers: StateFlow<List<FollowedUser>> =
        getFollowedUsersUseCase().stateInViewModel(viewModelScope, emptyList())

    private var searchJob: Job? = null

    init {
        // Back online: the last search is done again, its results may be missing or old
        viewModelScope.launch {
            isOnline.drop(1).filter { it }.collect {
                if (_state.value.hasSearched) search()
            }
        }
    }

    fun onQueryChange(query: String) = _state.update { it.copy(query = query) }

    fun onTypeChange(type: LibraryItemType) {
        _state.update { it.copy(type = type, searchUsers = false) }
        if (_state.value.hasSearched) search()
    }

    fun onSearchUsers() {
        _state.update { it.copy(searchUsers = true) }
        if (_state.value.hasSearched) search()
    }

    fun onOnlyNotAddedChange(onlyNotAdded: Boolean) = _state.update { it.copy(onlyNotAdded = onlyNotAdded) }

    fun onRelatedExpandedChange(expanded: Boolean) = _state.update { it.copy(relatedExpanded = expanded) }

    // A new search replaces the one still running. Offline, nothing is searched
    // (the screen shows why); the search is done once the network is back.
    fun search() {
        val current = _state.value
        if (!isOnline.value) {
            _state.update { it.copy(hasSearched = true) }
            return
        }
        searchJob?.cancel()
        _state.update { it.copy(isSearching = true, searchFailed = false, message = null) }
        searchJob = viewModelScope.launch {
            if (current.searchUsers) {
                val result = searchAuthorsUseCase(current.query)
                _state.update {
                    it.copy(
                        foundAuthors = result.getOrDefault(emptyList()),
                        isSearching = false,
                        hasSearched = true,
                        searchFailed = result.isFailure
                    )
                }
                return@launch
            }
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

    // Copies the entry under name; a copied course is then opened
    fun copy(entry: LibraryEntry, destination: CopyDestination, name: String) {
        if (_state.value.isCopying) return
        _state.update { it.copy(isCopying = true, message = null) }
        viewModelScope.launch {
            val result = copier.copy(entry, destination, name)
            val place = (destination as? CopyDestination.Place)?.place
            val copiedCourseId = result.getOrNull()
            _state.update {
                it.copy(
                    isCopying = false,
                    message = if (result.isSuccess) {
                        LibraryMessage.Copied(destination.targetName)
                    } else {
                        LibraryMessage.CopyFailed
                    },
                    copiedCourse = if (place != null && copiedCourseId != null) {
                        CopiedCourse(copiedCourseId, place)
                    } else {
                        null
                    }
                )
            }
        }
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

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LibraryViewModel(
                    createCopier = { scope -> LibraryCopier.create(scope) },
                    observeAddedSourcesUseCase = ObserveAddedSourcesUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    arrangeLibraryResultsUseCase = ArrangeLibraryResultsUseCase(),
                    searchLibraryUseCase = SearchLibraryUseCase(AppContainer.libraryRepository),
                    searchAuthorsUseCase = SearchAuthorsUseCase(AppContainer.libraryRepository),
                    reportLibraryEntryUseCase = ReportLibraryEntryUseCase(AppContainer.reportRepository),
                    getBlockedUsersUseCase = GetBlockedUsersUseCase(AppContainer.blockRepository),
                    blockAuthorUseCase = BlockAuthorUseCase(
                        AppContainer.blockRepository,
                        AppContainer.followRepository
                    ),
                    getFollowedUsersUseCase = GetFollowedUsersUseCase(AppContainer.followRepository),
                    observeNetworkUseCase = AppContainer.observeNetworkUseCase()
                )
            }
        }
    }
}
