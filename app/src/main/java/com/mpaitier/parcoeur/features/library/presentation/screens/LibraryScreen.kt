package com.mpaitier.parcoeur.features.library.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorSummary
import com.mpaitier.parcoeur.features.library.domain.entities.FollowedUser
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryResult
import com.mpaitier.parcoeur.features.library.domain.entities.LibrarySearchResults
import com.mpaitier.parcoeur.features.library.presentation.components.AuthorResultCard
import com.mpaitier.parcoeur.features.library.presentation.components.CopyEntryDialog
import com.mpaitier.parcoeur.features.library.presentation.components.LibraryFeedback
import com.mpaitier.parcoeur.features.library.presentation.components.LibraryResultCard
import com.mpaitier.parcoeur.features.library.presentation.components.typeLabel
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryUiState
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.LibraryViewModel
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.presentation.components.BlockAuthorDialog
import com.mpaitier.parcoeur.features.moderation.presentation.components.ReportDialog
import com.mpaitier.parcoeur.features.network.presentation.components.OfflineMessage
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems

// Search in what the other users shared, and copy it into my courses
@Composable
fun LibraryScreen(
    onCoursesClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onOpenCourse: (courseId: String, place: YearPlace) -> Unit,
    onOpenAuthor: (ownerId: String) -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: LibraryViewModel = viewModel(factory = LibraryViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val authors by viewModel.authors.collectAsStateWithLifecycle()
    val followedUsers by viewModel.followedUsers.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    // Entry waiting for the user to choose where its copy goes
    var pendingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    // Entry being reported, and whether the item or its author is
    var reportedEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var reportTarget by rememberSaveable { mutableStateOf(ReportTarget.CONTENT) }
    // Entry whose author the user is about to block
    var blockingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    // A copied course opens right away
    LaunchedEffect(state.copiedCourse) {
        state.copiedCourse?.let { copied ->
            viewModel.onCourseOpened()
            onOpenCourse(copied.courseId, copied.place)
        }
    }

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.library_title)) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SearchBar(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = {
                        focusManager.clearFocus()
                        viewModel.search()
                    },
                    onTypeChange = viewModel::onTypeChange,
                    onSearchUsers = viewModel::onSearchUsers,
                    onOnlyNotAddedChange = viewModel::onOnlyNotAddedChange
                )
                if (!isOnline) {
                    // Right away, without waiting for a search to fail
                    OfflineMessage(message = stringResource(R.string.offline_library))
                } else if (state.searchUsers) {
                    AuthorResults(
                        state = state,
                        authors = authors,
                        followedUsers = followedUsers,
                        onOpenAuthor = onOpenAuthor
                    )
                } else {
                    LibraryResults(
                        state = state,
                        results = results,
                        followedUsers = followedUsers,
                        onOpenUser = onOpenAuthor,
                        onRelatedExpandedChange = viewModel::onRelatedExpandedChange,
                        // Every copy first asks where it goes
                        onAdd = { entry -> pendingEntryId = entry.id },
                        onOpenAuthor = { entry -> onOpenAuthor(entry.ownerId) },
                        onReport = { entry, target ->
                            reportTarget = target
                            reportedEntryId = entry.id
                        },
                        onBlockAuthor = { entry -> blockingEntryId = entry.id }
                    )
                }
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.LIBRARY,
                    onCoursesClick = onCoursesClick,
                    onCalendarClick = onCalendarClick,
                    onLibraryClick = {},
                    onSettingsClick = onSettingsClick
                )
            )
        }
    }

    (results.direct + results.related).firstOrNull { it.entry.id == reportedEntryId }?.entry?.let { entry ->
        ReportDialog(
            target = reportTarget,
            subject = when (reportTarget) {
                ReportTarget.CONTENT -> entry.title
                ReportTarget.AUTHOR -> entry.author
            },
            onConfirm = { reason, comment ->
                reportedEntryId = null
                viewModel.report(entry, reportTarget, reason, comment)
            },
            onDismiss = { reportedEntryId = null }
        )
    }

    (results.direct + results.related).firstOrNull { it.entry.id == blockingEntryId }?.entry?.let { entry ->
        BlockAuthorDialog(
            username = entry.author,
            onConfirm = {
                blockingEntryId = null
                viewModel.blockAuthor(entry)
            },
            onDismiss = { blockingEntryId = null }
        )
    }

    (results.direct + results.related).firstOrNull { it.entry.id == pendingEntryId }?.entry?.let { entry ->
        CopyEntryDialog(
            entry = entry,
            copier = viewModel.copier,
            onConfirm = { destination, name ->
                pendingEntryId = null
                viewModel.copy(entry, destination, name)
            },
            onDismiss = { pendingEntryId = null }
        )
    }
}

@Composable
private fun SearchBar(
    state: LibraryUiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onTypeChange: (LibraryItemType) -> Unit,
    onSearchUsers: () -> Unit,
    onOnlyNotAddedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = stringResource(
                        if (state.searchUsers) R.string.profile_username else R.string.library_search_hint
                    )
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() })
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LibraryItemType.entries.forEach { type ->
                FilterChip(
                    selected = !state.searchUsers && state.type == type,
                    onClick = { onTypeChange(type) },
                    label = { Text(text = stringResource(typeLabel(type))) }
                )
            }
            FilterChip(
                selected = state.searchUsers,
                onClick = onSearchUsers,
                label = { Text(text = stringResource(R.string.library_type_users)) }
            )
            // Users are never "added": the filter only applies to items
            if (!state.searchUsers) {
                VerticalDivider(modifier = Modifier.padding(vertical = 8.dp))
                FilterChip(
                    selected = state.onlyNotAdded,
                    onClick = { onOnlyNotAddedChange(!state.onlyNotAdded) },
                    label = { Text(text = stringResource(R.string.library_only_not_added)) }
                )
            }
        }
        if (state.isSearching || state.isCopying) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        LibraryFeedback(message = state.message)
    }
}

@Composable
private fun AuthorResults(
    state: LibraryUiState,
    authors: List<AuthorSummary>,
    followedUsers: List<FollowedUser>,
    onOpenAuthor: (ownerId: String) -> Unit
) {
    when {
        // An empty field lists the followed users
        !state.hasSearched || state.query.isBlank() -> if (followedUsers.isEmpty()) {
            EmptyState(message = stringResource(R.string.library_users_intro))
        } else {
            FollowedUsers(users = followedUsers, onOpen = onOpenAuthor)
        }

        state.searchFailed -> EmptyState(message = stringResource(R.string.library_search_failed))

        authors.isEmpty() && !state.isSearching -> EmptyState(message = stringResource(R.string.library_no_user))

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = authors, key = { it.ownerId }) { author ->
                AuthorResultCard(author = author, onClick = { onOpenAuthor(author.ownerId) })
            }
        }
    }
}

// The users followed, to open their page again
@Composable
private fun FollowedUsers(users: List<FollowedUser>, onOpen: (ownerId: String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = FOLLOWED_HEADER_KEY) {
            Text(
                text = stringResource(R.string.library_following_section),
                modifier = Modifier.padding(vertical = 4.dp),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        items(items = users, key = { it.userId }) { user ->
            AuthorResultCard(
                author = AuthorSummary(ownerId = user.userId, username = user.username, school = "", promo = ""),
                onClick = { onOpen(user.userId) }
            )
        }
    }
}

private const val FOLLOWED_HEADER_KEY = "followed-header"

@Composable
private fun LibraryResults(
    state: LibraryUiState,
    results: LibrarySearchResults,
    followedUsers: List<FollowedUser>,
    onOpenUser: (ownerId: String) -> Unit,
    onRelatedExpandedChange: (Boolean) -> Unit,
    onAdd: (LibraryEntry) -> Unit,
    onOpenAuthor: (LibraryEntry) -> Unit,
    onReport: (LibraryEntry, ReportTarget) -> Unit,
    onBlockAuthor: (LibraryEntry) -> Unit
) {
    when {
        // Before the first search, the followed users take the place of the explanation
        !state.hasSearched -> if (followedUsers.isEmpty()) {
            EmptyState(message = stringResource(R.string.library_intro))
        } else {
            FollowedUsers(users = followedUsers, onOpen = onOpenUser)
        }

        state.searchFailed -> EmptyState(message = stringResource(R.string.library_search_failed))

        results.isEmpty && !state.isSearching -> EmptyState(message = stringResource(R.string.library_no_result))

        else -> {
            // With no direct match, the related items are the whole answer: shown at once
            val relatedShown = state.relatedExpanded || results.direct.isEmpty()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                resultItems(
                    results = results.direct,
                    isCopying = state.isCopying,
                    onAdd = onAdd,
                    onOpenAuthor = onOpenAuthor,
                    onReport = onReport,
                    onBlockAuthor = onBlockAuthor
                )
                if (results.related.isNotEmpty()) {
                    item(key = RELATED_HEADER_KEY) {
                        RelatedHeader(
                            type = state.type,
                            count = results.related.size,
                            expanded = relatedShown,
                            onClick = { onRelatedExpandedChange(!relatedShown) }
                        )
                    }
                    if (relatedShown) {
                        resultItems(
                            results = results.related,
                            isCopying = state.isCopying,
                            onAdd = onAdd,
                            onOpenAuthor = onOpenAuthor,
                            onReport = onReport,
                            onBlockAuthor = onBlockAuthor
                        )
                    }
                }
            }
        }
    }
}

private const val RELATED_HEADER_KEY = "related-header"

private fun LazyListScope.resultItems(
    results: List<LibraryResult>,
    isCopying: Boolean,
    onAdd: (LibraryEntry) -> Unit,
    onOpenAuthor: (LibraryEntry) -> Unit,
    onReport: (LibraryEntry, ReportTarget) -> Unit,
    onBlockAuthor: (LibraryEntry) -> Unit
) {
    items(items = results, key = { it.entry.id }) { result ->
        LibraryResultCard(
            entry = result.entry,
            alreadyAdded = result.alreadyAdded,
            enabled = !isCopying,
            onAdd = { onAdd(result.entry) },
            onOpenAuthor = { onOpenAuthor(result.entry) },
            onReport = { target -> onReport(result.entry, target) },
            onBlockAuthor = { onBlockAuthor(result.entry) }
        )
    }
}

// Opens or closes the items found through the name of their course or chapter
@Composable
private fun RelatedHeader(type: LibraryItemType, count: Int, expanded: Boolean, onClick: () -> Unit) {
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "related-arrow")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(relatedLabel(type), count),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Icon(
            painter = painterResource(R.drawable.ic_expand_more),
            contentDescription = null,
            modifier = Modifier.rotate(rotation),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

// Courses never have related items: only chapters, definitions and flashcards sit inside something
@StringRes
private fun relatedLabel(type: LibraryItemType): Int = when (type) {
    LibraryItemType.COURSE, LibraryItemType.CHAPTER -> R.string.library_related_courses
    LibraryItemType.DEFINITION, LibraryItemType.FLASHCARD -> R.string.library_related_chapters
}
