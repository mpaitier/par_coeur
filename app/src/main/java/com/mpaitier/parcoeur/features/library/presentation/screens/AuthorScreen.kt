package com.mpaitier.parcoeur.features.library.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.library.domain.entities.AddedSources
import com.mpaitier.parcoeur.features.library.domain.entities.AuthorProfile
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.entities.PublicChapter
import com.mpaitier.parcoeur.features.library.domain.entities.PublicCourse
import com.mpaitier.parcoeur.features.library.presentation.components.AuthorCourseCard
import com.mpaitier.parcoeur.features.library.presentation.components.AuthorHeader
import com.mpaitier.parcoeur.features.library.presentation.components.CopyEntryDialog
import com.mpaitier.parcoeur.features.library.presentation.components.LibraryAddButton
import com.mpaitier.parcoeur.features.library.presentation.components.LibraryFeedback
import com.mpaitier.parcoeur.features.library.presentation.components.SharedChapterCard
import com.mpaitier.parcoeur.features.library.presentation.components.SharedCourseHeader
import com.mpaitier.parcoeur.features.library.presentation.components.SharedDefinitionCard
import com.mpaitier.parcoeur.features.library.presentation.components.SharedFlashcardCard
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.AuthorUiState
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.AuthorViewModel
import com.mpaitier.parcoeur.features.library.presentation.viewmodels.toEntry
import com.mpaitier.parcoeur.features.moderation.domain.entities.ReportTarget
import com.mpaitier.parcoeur.features.moderation.presentation.components.BlockAuthorDialog
import com.mpaitier.parcoeur.features.moderation.presentation.components.ReportDialog
import com.mpaitier.parcoeur.features.network.presentation.components.OfflineMessage
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.shared.components.AppDropdownMenu
import com.mpaitier.parcoeur.shared.components.AppMenuItem
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonsClearance
import com.mpaitier.parcoeur.shared.components.MainMenuFloatingButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar

private enum class AuthorDialog { NONE, REPORT, BLOCK }

// The page of a user, in three levels: their shared courses, the chapters of
// one course, then the definitions and flashcards of one chapter. Everything
// is read only; each item can be added to my own courses.
@Composable
fun AuthorScreen(
    onBack: () -> Unit,
    onOpenCourse: (courseId: String, place: YearPlace) -> Unit,
    viewModel: AuthorViewModel = viewModel(factory = AuthorViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val added by viewModel.added.collectAsStateWithLifecycle()
    val isBlocked by viewModel.isBlocked.collectAsStateWithLifecycle()
    val isFollowed by viewModel.isFollowed.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    // Item waiting for the user to choose where its copy goes
    var copying by remember { mutableStateOf<LibraryEntry?>(null) }
    var dialog by rememberSaveable { mutableStateOf(AuthorDialog.NONE) }
    val profile = state.profile

    // Back goes up one level before leaving the page
    BackHandler(enabled = state.openedCourse != null) { viewModel.goUp() }

    LaunchedEffect(state.copiedCourse) {
        state.copiedCourse?.let { copied ->
            viewModel.onCourseOpened()
            onOpenCourse(copied.courseId, copied.place)
        }
    }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = state.chapter?.title ?: state.openedCourse?.title ?: profile?.username.orEmpty(),
                onBack = { if (!viewModel.goUp()) onBack() },
                actions = {
                    if (profile != null) {
                        AuthorMenu(
                            isBlocked = isBlocked,
                            onReport = { dialog = AuthorDialog.REPORT },
                            onBlock = { dialog = AuthorDialog.BLOCK },
                            onUnblock = viewModel::unblock
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.isCopying) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            LibraryFeedback(message = state.message, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            AuthorContent(
                state = state,
                isOnline = isOnline,
                isBlocked = isBlocked,
                isFollowed = isFollowed,
                added = added,
                onFollowChange = viewModel::toggleFollow,
                onRetry = viewModel::load,
                onUnblock = viewModel::unblock,
                onOpenCourse = viewModel::openCourse,
                onOpenChapter = viewModel::openChapter,
                onAdd = { entry -> copying = entry }
            )
        }
        MainMenuFloatingButton(modifier = Modifier.padding(padding))
    }

    copying?.let { entry ->
        CopyEntryDialog(
            entry = entry,
            copier = viewModel.copier,
            onConfirm = { destination, name ->
                copying = null
                viewModel.copy(entry, destination, name)
            },
            onDismiss = { copying = null }
        )
    }

    when (dialog) {
        AuthorDialog.NONE -> Unit

        AuthorDialog.REPORT -> ReportDialog(
            target = ReportTarget.AUTHOR,
            subject = profile?.username.orEmpty(),
            onConfirm = { reason, comment ->
                dialog = AuthorDialog.NONE
                viewModel.reportAuthor(reason, comment)
            },
            onDismiss = { dialog = AuthorDialog.NONE }
        )

        AuthorDialog.BLOCK -> BlockAuthorDialog(
            username = profile?.username.orEmpty(),
            onConfirm = {
                dialog = AuthorDialog.NONE
                viewModel.block()
            },
            onDismiss = { dialog = AuthorDialog.NONE }
        )
    }
}

@Composable
private fun AuthorContent(
    state: AuthorUiState,
    isOnline: Boolean,
    isBlocked: Boolean,
    isFollowed: Boolean,
    added: AddedSources,
    onFollowChange: () -> Unit,
    onRetry: () -> Unit,
    onUnblock: () -> Unit,
    onOpenCourse: (LibraryEntry) -> Unit,
    onOpenChapter: (String) -> Unit,
    onAdd: (LibraryEntry) -> Unit
) {
    val profile = state.profile
    val course = state.course
    val chapter = state.chapter
    val openedCourse = state.openedCourse
    when {
        // Right away, without waiting for a load to fail
        !isOnline -> OfflineMessage(message = stringResource(R.string.offline_author))

        state.isLoading -> Loading()

        state.loadFailed || profile == null -> FailedState(onRetry = onRetry)

        isBlocked -> BlockedState(username = profile.username, onUnblock = onUnblock)

        openedCourse == null -> ProfileLevel(
            profile = profile,
            isFollowed = isFollowed,
            onFollowChange = onFollowChange,
            added = added,
            enabled = !state.isCopying,
            onOpenCourse = onOpenCourse,
            onAdd = onAdd
        )

        state.courseFailed -> EmptyState(message = stringResource(R.string.author_course_unavailable))

        course == null -> Loading()

        chapter == null -> CourseLevel(
            entry = openedCourse,
            course = course,
            profile = profile,
            added = added,
            enabled = !state.isCopying,
            onOpenChapter = onOpenChapter,
            onAdd = onAdd
        )

        else -> ChapterLevel(
            chapter = chapter,
            profile = profile,
            added = added,
            enabled = !state.isCopying,
            onAdd = onAdd
        )
    }
}

@Composable
private fun ProfileLevel(
    profile: AuthorProfile,
    isFollowed: Boolean,
    onFollowChange: () -> Unit,
    added: AddedSources,
    enabled: Boolean,
    onOpenCourse: (LibraryEntry) -> Unit,
    onAdd: (LibraryEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = FloatingButtonsClearance),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            AuthorHeader(
                profile = profile,
                isFollowed = isFollowed,
                onFollowChange = onFollowChange,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        if (profile.isEmpty) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.author_nothing_shared),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(items = profile.courses, key = { it.id }) { entry ->
            AuthorCourseCard(
                entry = entry,
                alreadyAdded = entry in added,
                enabled = enabled,
                onOpen = { onOpenCourse(entry) },
                onAdd = { onAdd(entry) }
            )
        }
    }
}

@Composable
private fun CourseLevel(
    entry: LibraryEntry,
    course: PublicCourse,
    profile: AuthorProfile,
    added: AddedSources,
    enabled: Boolean,
    onOpenChapter: (String) -> Unit,
    onAdd: (LibraryEntry) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = FloatingButtonsClearance),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            SharedCourseHeader(
                entry = entry,
                chapterCount = course.chapters.size,
                alreadyAdded = entry in added,
                enabled = enabled,
                onAdd = { onAdd(entry) }
            )
        }
        // The chapters come by position: numbered from 1 when the course numbers them
        itemsIndexed(items = course.chapters, key = { _, chapter -> chapter.id }) { index, chapter ->
            val chapterEntry = chapter.toEntry(profile)
            SharedChapterCard(
                chapter = chapter,
                number = if (course.numberedChapters) index + 1 else null,
                alreadyAdded = chapterEntry in added,
                enabled = enabled,
                onOpen = { onOpenChapter(chapter.id) },
                onAdd = { onAdd(chapterEntry) }
            )
        }
    }
}

@Composable
private fun ChapterLevel(
    chapter: PublicChapter,
    profile: AuthorProfile,
    added: AddedSources,
    enabled: Boolean,
    onAdd: (LibraryEntry) -> Unit
) {
    var showFlashcards by rememberSaveable(chapter.id) { mutableStateOf(chapter.definitions.isEmpty()) }
    val chapterEntry = chapter.toEntry(profile)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = FloatingButtonsClearance),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showFlashcards,
                        onClick = { showFlashcards = false },
                        label = {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.author_count_definition,
                                    chapter.definitions.size,
                                    chapter.definitions.size
                                )
                            )
                        }
                    )
                    FilterChip(
                        selected = showFlashcards,
                        onClick = { showFlashcards = true },
                        label = {
                            Text(
                                text = pluralStringResource(
                                    R.plurals.author_count_flashcard,
                                    chapter.flashcards.size,
                                    chapter.flashcards.size
                                )
                            )
                        }
                    )
                }
                LibraryAddButton(
                    type = LibraryItemType.CHAPTER,
                    alreadyAdded = chapterEntry in added,
                    enabled = enabled,
                    onClick = { onAdd(chapterEntry) },
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
        if (showFlashcards) {
            items(items = chapter.flashcards, key = { it.id }) { flashcard ->
                val entry = flashcard.toEntry(profile)
                SharedFlashcardCard(
                    flashcard = flashcard,
                    alreadyAdded = entry in added,
                    enabled = enabled,
                    onAdd = { onAdd(entry) }
                )
            }
        } else {
            items(items = chapter.definitions, key = { it.id }) { definition ->
                val entry = definition.toEntry(profile)
                SharedDefinitionCard(
                    definition = definition,
                    alreadyAdded = entry in added,
                    enabled = enabled,
                    onAdd = { onAdd(entry) }
                )
            }
        }
    }
}

// Report or block the user, or unblock them
@Composable
private fun AuthorMenu(isBlocked: Boolean, onReport: () -> Unit, onBlock: () -> Unit, onUnblock: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.action_more)
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppMenuItem(
                text = stringResource(R.string.report_author),
                iconRes = R.drawable.ic_flag,
                onClick = {
                    expanded = false
                    onReport()
                }
            )
            if (isBlocked) {
                AppMenuItem(
                    text = stringResource(R.string.privacy_unblock),
                    iconRes = R.drawable.ic_block,
                    onClick = {
                        expanded = false
                        onUnblock()
                    }
                )
            } else {
                AppMenuItem(
                    text = stringResource(R.string.library_block_author),
                    iconRes = R.drawable.ic_block,
                    destructive = true,
                    onClick = {
                        expanded = false
                        onBlock()
                    }
                )
            }
        }
    }
}

@Composable
private fun Loading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun FailedState(onRetry: () -> Unit) {
    CenteredMessage(message = stringResource(R.string.author_load_failed)) {
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.author_retry))
        }
    }
}

// The content of a blocked user stays hidden until they are unblocked
@Composable
private fun BlockedState(username: String, onUnblock: () -> Unit) {
    CenteredMessage(message = stringResource(R.string.author_blocked, username)) {
        Button(onClick = onUnblock) {
            Text(text = stringResource(R.string.privacy_unblock))
        }
    }
}

@Composable
private fun CenteredMessage(message: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}
