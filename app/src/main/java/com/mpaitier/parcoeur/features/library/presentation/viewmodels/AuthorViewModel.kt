package com.mpaitier.parcoeur.features.library.presentation.viewmodels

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
import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorProfile
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.domain.entities.PublicDefinition
import com.mpaitier.parcoeur.features.library.domain.entities.PublicFlashcard
import com.mpaitier.parcoeur.features.library.domain.usecases.FollowUserUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.GetAuthorProfileUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.GetFollowedUsersUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.GetSharedCourseUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.ObserveAddedSourcesUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.UnfollowUserUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.UpdateFollowedUsernameUseCase
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportReason
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.domain.usecases.BlockAuthorUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.GetBlockedUsersUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.ReportLibraryEntryUseCase
import com.mpaitier.parcoeur.features.moderation.domain.usecases.UnblockAuthorUseCase
import com.mpaitier.parcoeur.features.network.domain.usecases.ObserveNetworkUseCase
import com.mpaitier.parcoeur.navigation.Route
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthorUiState(
    val isLoading: Boolean = true,
    val loadFailed: Boolean = false,
    val profile: AuthorProfile? = null,
    // Course opened from the page, its content once loaded, and the chapter
    // opened in it. The page goes back up one level at a time.
    val openedCourse: LibraryEntry? = null,
    val course: PublicCourse? = null,
    val courseFailed: Boolean = false,
    val chapterId: String? = null,
    val isCopying: Boolean = false,
    val message: LibraryMessage? = null,
    // Set once a course was copied: the screen opens it, in its year and period
    val copiedCourse: CopiedCourse? = null
) {
    val chapter: PublicChapter? get() = course?.chapters?.firstOrNull { it.id == chapterId }
}

// The page of a user: what they share, read only, each item ready to be added
// to my own courses. Nothing here can be trained on.
class AuthorViewModel(
    savedStateHandle: SavedStateHandle,
    createCopier: (CoroutineScope) -> LibraryCopier,
    private val getAuthorProfileUseCase: GetAuthorProfileUseCase,
    private val getSharedCourseUseCase: GetSharedCourseUseCase,
    observeAddedSourcesUseCase: ObserveAddedSourcesUseCase,
    getBlockedUsersUseCase: GetBlockedUsersUseCase,
    private val blockAuthorUseCase: BlockAuthorUseCase,
    private val unblockAuthorUseCase: UnblockAuthorUseCase,
    private val reportLibraryEntryUseCase: ReportLibraryEntryUseCase,
    getFollowedUsersUseCase: GetFollowedUsersUseCase,
    private val followUserUseCase: FollowUserUseCase,
    private val unfollowUserUseCase: UnfollowUserUseCase,
    private val updateFollowedUsernameUseCase: UpdateFollowedUsernameUseCase,
    observeNetworkUseCase: ObserveNetworkUseCase
) : ViewModel() {
    // Offline, the screen says so instead of loading the page
    val isOnline: StateFlow<Boolean> = observeNetworkUseCase()

    private val ownerId = savedStateHandle.toRoute<Route.Author>().ownerId

    private val _state = MutableStateFlow(AuthorUiState())
    val state: StateFlow<AuthorUiState> = _state.asStateFlow()

    // Where a copy can go, read by the copy dialog
    val copier: LibraryCopier = createCopier(viewModelScope)

    // What the user already copied, to show "already added"
    val added: StateFlow<AddedSources> = observeAddedSourcesUseCase().stateInViewModel(viewModelScope, AddedSources())

    val isBlocked: StateFlow<Boolean> = getBlockedUsersUseCase()
        .map { users -> users.any { it.userId == ownerId } }
        .stateInViewModel(viewModelScope, false)

    val isFollowed: StateFlow<Boolean> = getFollowedUsersUseCase()
        .map { users -> users.any { it.userId == ownerId } }
        .stateInViewModel(viewModelScope, false)

    private var courseJob: Job? = null

    init {
        load()
        // Back online: what could not be loaded is loaded again
        viewModelScope.launch {
            isOnline.drop(1).filter { it }.collect {
                val current = _state.value
                if (current.loadFailed || current.profile == null) load()
                current.openedCourse?.takeIf { current.courseFailed }?.let { entry -> openCourse(entry) }
            }
        }
    }

    fun load() {
        _state.update { it.copy(isLoading = true, loadFailed = false) }
        viewModelScope.launch {
            val result = getAuthorProfileUseCase(ownerId)
            _state.update { it.copy(isLoading = false, loadFailed = result.isFailure, profile = result.getOrNull()) }
            // The list of followed users shows the username seen last
            result.getOrNull()?.let { profile -> updateFollowedUsernameUseCase(ownerId, profile.username) }
        }
    }

    fun toggleFollow() {
        val username = _state.value.profile?.username.orEmpty()
        viewModelScope.launch {
            if (isFollowed.value) unfollowUserUseCase(ownerId) else followUserUseCase(ownerId, username)
        }
    }

    fun openCourse(entry: LibraryEntry) {
        courseJob?.cancel()
        _state.update {
            it.copy(openedCourse = entry, course = null, courseFailed = false, chapterId = null, message = null)
        }
        courseJob = viewModelScope.launch {
            val result = getSharedCourseUseCase(entry.itemId)
            _state.update { it.copy(course = result.getOrNull(), courseFailed = result.isFailure) }
        }
    }

    fun openChapter(chapterId: String) = _state.update { it.copy(chapterId = chapterId, message = null) }

    // From a chapter to its course, from a course to the page. false on the page itself.
    fun goUp(): Boolean {
        val current = _state.value
        when {
            current.chapterId != null -> _state.update { it.copy(chapterId = null, message = null) }

            current.openedCourse != null -> {
                courseJob?.cancel()
                _state.update { it.copy(openedCourse = null, course = null, courseFailed = false, message = null) }
            }

            else -> return false
        }
        return true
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

    // A report needs an item of the author: their first course, or the page itself
    fun reportAuthor(reason: ReportReason, comment: String) {
        val profile = _state.value.profile ?: return
        val entry = profile.courses.firstOrNull() ?: LibraryEntry(
            id = "",
            type = LibraryItemType.COURSE,
            itemId = "",
            title = profile.username,
            author = profile.username,
            ownerId = ownerId
        )
        viewModelScope.launch {
            val sent = reportLibraryEntryUseCase(entry, ReportTarget.AUTHOR, reason, comment)
            _state.update { it.copy(message = if (sent) LibraryMessage.Reported else LibraryMessage.ReportFailed) }
        }
    }

    fun block() {
        val username = _state.value.profile?.username.orEmpty()
        viewModelScope.launch {
            if (blockAuthorUseCase(ownerId, username)) {
                _state.update { it.copy(message = LibraryMessage.Blocked(username)) }
            }
        }
    }

    fun unblock() {
        viewModelScope.launch { unblockAuthorUseCase(ownerId) }
    }

    // Called once the copied course is opened
    fun onCourseOpened() = _state.update { it.copy(copiedCourse = null) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AuthorViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    createCopier = { scope -> LibraryCopier.create(scope) },
                    getAuthorProfileUseCase = GetAuthorProfileUseCase(AppContainer.libraryRepository),
                    getSharedCourseUseCase = GetSharedCourseUseCase(AppContainer.libraryRepository),
                    observeAddedSourcesUseCase = ObserveAddedSourcesUseCase(
                        AppContainer.courseRepository,
                        AppContainer.chapterRepository,
                        AppContainer.definitionRepository,
                        AppContainer.flashcardRepository
                    ),
                    getBlockedUsersUseCase = GetBlockedUsersUseCase(AppContainer.blockRepository),
                    blockAuthorUseCase = BlockAuthorUseCase(
                        AppContainer.blockRepository,
                        AppContainer.followRepository
                    ),
                    unblockAuthorUseCase = UnblockAuthorUseCase(AppContainer.blockRepository),
                    reportLibraryEntryUseCase = ReportLibraryEntryUseCase(AppContainer.reportRepository),
                    getFollowedUsersUseCase = GetFollowedUsersUseCase(AppContainer.followRepository),
                    followUserUseCase = FollowUserUseCase(AppContainer.followRepository),
                    unfollowUserUseCase = UnfollowUserUseCase(AppContainer.followRepository),
                    updateFollowedUsernameUseCase = UpdateFollowedUsernameUseCase(AppContainer.followRepository),
                    observeNetworkUseCase = AppContainer.observeNetworkUseCase()
                )
            }
        }
    }
}

// The items read on the page, seen as library entries: the copy dialog and
// "already added" work on entries, whatever screen they come from

fun PublicChapter.toEntry(author: AuthorProfile): LibraryEntry = LibraryEntry(
    id = "${LibraryItemType.CHAPTER}-$id",
    type = LibraryItemType.CHAPTER,
    itemId = id,
    title = title,
    author = author.username,
    ownerId = author.ownerId
)

fun PublicDefinition.toEntry(author: AuthorProfile): LibraryEntry = LibraryEntry(
    id = "${LibraryItemType.DEFINITION}-$id",
    type = LibraryItemType.DEFINITION,
    itemId = id,
    title = term,
    author = author.username,
    ownerId = author.ownerId
)

fun PublicFlashcard.toEntry(author: AuthorProfile): LibraryEntry = LibraryEntry(
    id = "${LibraryItemType.FLASHCARD}-$id",
    type = LibraryItemType.FLASHCARD,
    itemId = id,
    title = question,
    author = author.username,
    ownerId = author.ownerId
)
