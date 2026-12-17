package com.mpaitier.parcoeur.features.chapter.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.presentation.components.AssignTeachersDialog
import com.mpaitier.parcoeur.features.chapter.presentation.components.ChapterCard
import com.mpaitier.parcoeur.features.chapter.presentation.components.ChapterSortMenu
import com.mpaitier.parcoeur.features.chapter.presentation.components.ManageTeachersDialog
import com.mpaitier.parcoeur.features.chapter.presentation.components.NewChapterTeachers
import com.mpaitier.parcoeur.features.chapter.presentation.components.ReorderChapterRow
import com.mpaitier.parcoeur.features.chapter.presentation.components.TeacherGroupSection
import com.mpaitier.parcoeur.features.chapter.presentation.components.chapterTitle
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListItem
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListUiState
import com.mpaitier.parcoeur.features.chapter.presentation.viewmodels.ChapterListViewModel
import com.mpaitier.parcoeur.features.course.domain.entities.ChapterSortOrder
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.entities.Teacher
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.presentation.components.NextDeadlineBanner
import com.mpaitier.parcoeur.features.flashcard.domain.entities.FlashcardFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseSeries
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.presentation.components.FlashcardGameActions
import com.mpaitier.parcoeur.features.learning.presentation.components.GameChapter
import com.mpaitier.parcoeur.features.learning.presentation.components.GamesDialog
import com.mpaitier.parcoeur.features.transfer.domain.entities.TransferKind
import com.mpaitier.parcoeur.features.transfer.presentation.components.TermExportDialog
import com.mpaitier.parcoeur.features.transfer.presentation.components.TransferButtons
import com.mpaitier.parcoeur.features.transfer.presentation.viewmodels.ExportTarget
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingButtonKey
import com.mpaitier.parcoeur.shared.components.FloatingButtonSpec
import com.mpaitier.parcoeur.shared.components.FloatingButtons
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.InlineCreationCard
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TextInputDialog
import com.mpaitier.parcoeur.shared.components.mainMenuItemsFromHere
import java.time.LocalDate

private const val NEW_CHAPTER_KEY = "new-chapter"

// Screen of a course: its chapters
@Composable
fun ChapterListScreen(
    onBack: () -> Unit,
    onChapterClick: (chapterId: String) -> Unit,
    onDeadlinesClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onStartExercises: (definitionIds: List<String>) -> Unit,
    onStartFlashcards: (flashcardIds: List<String>) -> Unit,
    viewModel: ChapterListViewModel = viewModel(factory = ChapterListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var exporting by rememberSaveable { mutableStateOf(false) }

    ChapterListContent(
        uiState = uiState,
        onBack = onBack,
        onChapterClick = onChapterClick,
        onDeadlinesClick = onDeadlinesClick,
        onExport = { exporting = true },
        floatingButtons = floatingButtons,
        games = GamesActions(
            count = viewModel::countDefinitions,
            onStart = { filter, series ->
                val ids = viewModel.pickDefinitions(filter, series)
                if (ids.isNotEmpty()) onStartExercises(ids)
            },
            countFlashcards = viewModel::countFlashcards,
            onStartFlashcards = { filter, series ->
                val ids = viewModel.pickFlashcards(filter, series)
                if (ids.isNotEmpty()) onStartFlashcards(ids)
            }
        ),
        onSortOrderChange = viewModel::setSortOrder,
        onMoveChapter = viewModel::moveChapter,
        onConfirmReorder = viewModel::confirmReordering,
        onCancelReorder = viewModel::cancelReordering,
        onAddChapter = viewModel::addChapter,
        onToggleGroup = viewModel::toggleGroup,
        onRenameChapter = viewModel::renameChapter,
        onDeleteChapter = viewModel::deleteChapter,
        onSetChapterVisibility = viewModel::setChapterVisibility,
        teacherActions = TeacherActions(
            onAdd = viewModel::addTeacher,
            onRename = viewModel::renameTeacher,
            onRemove = viewModel::removeTeacher,
            onSetChapterTeachers = viewModel::setChapterTeachers
        )
    )

    val courseId = uiState.course?.id
    if (exporting && courseId != null) {
        TermExportDialog(
            target = ExportTarget.Course(courseId),
            initialKind = TransferKind.DEFINITIONS,
            onDismiss = { exporting = false }
        )
    }
}

// The exercises of the course (see GamesDialog)
private data class GamesActions(
    val count: (ExerciseFilter) -> Int,
    val onStart: (filter: ExerciseFilter, series: ExerciseSeries) -> Unit,
    val countFlashcards: (FlashcardFilter) -> Int,
    val onStartFlashcards: (filter: FlashcardFilter, series: ExerciseSeries) -> Unit
)

// What the screen can do with the teachers of the course and of its chapters
private data class TeacherActions(
    val onAdd: (name: String) -> Unit,
    val onRename: (id: String, name: String) -> Unit,
    val onRemove: (id: String) -> Unit,
    val onSetChapterTeachers: (chapterId: String, teacherIds: List<String>) -> Unit
) {
    companion object {
        val NONE = TeacherActions(onAdd = {}, onRename = { _, _ -> }, onRemove = {}, onSetChapterTeachers = { _, _ -> })
    }
}

@Composable
private fun ChapterListContent(
    uiState: ChapterListUiState,
    onBack: () -> Unit,
    onChapterClick: (id: String) -> Unit,
    onDeadlinesClick: () -> Unit,
    onExport: () -> Unit,
    floatingButtons: FloatingButtonsState,
    games: GamesActions,
    onSortOrderChange: (ChapterSortOrder) -> Unit,
    onMoveChapter: (id: String, offset: Int) -> Unit,
    onConfirmReorder: () -> Unit,
    onCancelReorder: () -> Unit,
    onAddChapter: (title: String, teacherIds: List<String>) -> Unit,
    onToggleGroup: (teacherId: String) -> Unit,
    onRenameChapter: (id: String, title: String) -> Unit,
    onDeleteChapter: (id: String) -> Unit,
    onSetChapterVisibility: (id: String, isPublic: Boolean) -> Unit,
    teacherActions: TeacherActions
) {
    val reorderChapters = uiState.reorderChapters
    if (reorderChapters != null) {
        ReorderChaptersContent(
            chapters = reorderChapters,
            onMove = onMoveChapter,
            onConfirm = onConfirmReorder,
            onCancel = onCancelReorder
        )
        return
    }

    // Inline creation: plain remember, so leaving the screen drops the chapter being created
    var isCreating by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newTeacherIds by remember { mutableStateOf(emptySet<String>()) }
    val listState = rememberLazyListState()
    LaunchedEffect(isCreating) {
        // The card being created comes after the chapters, or after their groups
        if (isCreating) listState.animateScrollToItem(uiState.groups?.size ?: uiState.chapters.size)
    }
    var renamingChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var managingTeachers by rememberSaveable { mutableStateOf(false) }
    var showGames by rememberSaveable { mutableStateOf(false) }
    var teachersChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    val teachers = uiState.course?.teachers.orEmpty()
    val deadlinePager = rememberPagerState { uiState.deadlines.size }
    val deadlineChapterIds = uiState.deadlines.getOrNull(deadlinePager.currentPage)?.chapterIds.orEmpty()
    // A chapter may be in the groups of several teachers: the same card in each
    val chapterCard: @Composable (ChapterListItem) -> Unit = { item ->
        val chapter = item.chapter
        ChapterCard(
            chapter = chapter,
            number = item.number,
            progress = item.progress,
            stats = item.stats,
            highlighted = chapter.id in deadlineChapterIds,
            onClick = { onChapterClick(chapter.id) },
            onRename = { renamingChapterId = chapter.id },
            onDelete = { deletingChapterId = chapter.id },
            onEditTeachers = { teachersChapterId = chapter.id },
            onToggleVisibility = { onSetChapterVisibility(chapter.id, !chapter.isPublic) },
            teacherNames = item.teacherNames
        )
    }

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = uiState.course?.name.orEmpty(),
                onBack = onBack,
                actions = {
                    uiState.course?.let { course ->
                        ChapterSortMenu(
                            selected = course.chapterSortOrder,
                            numberedChapters = course.numberedChapters,
                            onSelect = onSortOrderChange
                        )
                    }
                    IconButton(onClick = { managingTeachers = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_school),
                            contentDescription = stringResource(R.string.teachers_title)
                        )
                    }
                    IconButton(onClick = onDeadlinesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_event),
                            contentDescription = stringResource(R.string.deadline_list_open)
                        )
                    }
                    TransferButtons(
                        exportDescription = stringResource(R.string.export_course_menu),
                        onExport = onExport
                    )
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(padding)) {
                // One page per upcoming deadline: the one shown picks the chapters to revise
                if (uiState.deadlines.isNotEmpty()) {
                    HorizontalPager(state = deadlinePager) { page ->
                        NextDeadlineBanner(
                            deadline = uiState.deadlines[page],
                            today = uiState.today,
                            onClick = onDeadlinesClick,
                            index = page,
                            count = uiState.deadlines.size
                        )
                    }
                }
                if (teachers.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.teachers_list, teachers.joinToString { it.name }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { managingTeachers = true }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    uiState.isLoading -> Unit

                    uiState.chapters.isEmpty() && !isCreating -> EmptyState(
                        message = stringResource(R.string.chapter_list_empty)
                    )

                    else -> LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .imePadding(),
                        state = listState,
                        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val groups = uiState.groups
                        if (groups == null) {
                            items(items = uiState.chapters, key = { it.chapter.id }) { item -> chapterCard(item) }
                        } else {
                            items(items = groups, key = { "group-${it.teacherId}" }) { group ->
                                TeacherGroupSection(
                                    name = group.name.ifEmpty { stringResource(R.string.chapter_group_no_teacher) },
                                    count = group.items.size,
                                    open = group.teacherId !in uiState.foldedGroups,
                                    onToggle = { onToggleGroup(group.teacherId) }
                                ) {
                                    group.items.forEach { item -> key(item.chapter.id) { chapterCard(item) } }
                                }
                            }
                        }
                        if (isCreating) {
                            item(key = NEW_CHAPTER_KEY) {
                                InlineCreationCard(
                                    value = newTitle,
                                    onValueChange = { newTitle = it },
                                    placeholder = stringResource(R.string.chapter_title_label),
                                    onConfirm = {
                                        // In the order of the course
                                        val teacherIds = teachers.map { it.id }.filter { it in newTeacherIds }
                                        onAddChapter(newTitle.trim(), teacherIds)
                                        isCreating = false
                                    },
                                    onCancel = { isCreating = false },
                                    leading = { Spacer(modifier = Modifier.width(12.dp)) },
                                    below = if (teachers.isEmpty()) {
                                        null
                                    } else {
                                        {
                                            NewChapterTeachers(
                                                teachers = teachers,
                                                selectedIds = newTeacherIds,
                                                onToggle = { id ->
                                                    newTeacherIds = if (id in newTeacherIds) {
                                                        newTeacherIds - id
                                                    } else {
                                                        newTeacherIds + id
                                                    }
                                                }
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
            FloatingButtons(
                state = floatingButtons,
                buttons = listOfNotNull(
                    FloatingButtonSpec(
                        key = FloatingButtonKey.ADD,
                        iconRes = R.drawable.ic_add,
                        label = stringResource(R.string.chapter_add),
                        onClick = {
                            newTitle = ""
                            newTeacherIds = emptySet()
                            isCreating = true
                        }
                    ).takeIf { !isCreating },
                    FloatingButtonSpec(
                        key = FloatingButtonKey.GAMES,
                        iconRes = R.drawable.ic_extension,
                        label = stringResource(R.string.games_title),
                        onClick = { showGames = true }
                    )
                ),
                modifier = Modifier.padding(padding),
                menuItems = mainMenuItemsFromHere()
            )
        }
    }

    uiState.chapters.firstOrNull { it.chapter.id == renamingChapterId }?.chapter?.let { chapter ->
        TextInputDialog(
            title = stringResource(R.string.chapter_rename),
            label = stringResource(R.string.chapter_title_label),
            confirmLabel = stringResource(R.string.action_rename),
            initialValue = chapter.title,
            onConfirm = { title ->
                renamingChapterId = null
                onRenameChapter(chapter.id, title)
            },
            onDismiss = { renamingChapterId = null }
        )
    }

    uiState.chapters.firstOrNull { it.chapter.id == teachersChapterId }?.chapter?.let { chapter ->
        AssignTeachersDialog(
            chapterTitle = chapter.title,
            teachers = teachers,
            selectedIds = chapter.teacherIds,
            onConfirm = { teacherIds ->
                teachersChapterId = null
                teacherActions.onSetChapterTeachers(chapter.id, teacherIds)
            },
            onManageTeachers = { managingTeachers = true },
            onDismiss = { teachersChapterId = null }
        )
    }

    if (showGames) {
        GamesDialog(
            count = games.count,
            onStart = { filter, series ->
                showGames = false
                games.onStart(filter, series)
            },
            flashcards = FlashcardGameActions(
                count = games.countFlashcards,
                onStart = { filter, series ->
                    showGames = false
                    games.onStartFlashcards(filter, series)
                }
            ),
            onDismiss = { showGames = false },
            chapters = uiState.chapters.map { item ->
                GameChapter(id = item.chapter.id, title = chapterTitle(item.chapter, item.number))
            }
        )
    }

    // After the chapter dialog, so it opens on top of it
    if (managingTeachers) {
        ManageTeachersDialog(
            teachers = teachers,
            onAdd = teacherActions.onAdd,
            onRename = teacherActions.onRename,
            onRemove = teacherActions.onRemove,
            onDismiss = { managingTeachers = false }
        )
    }

    uiState.chapters.firstOrNull { it.chapter.id == deletingChapterId }?.chapter?.let { chapter ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.chapter_delete_title),
            message = stringResource(R.string.chapter_delete_message, chapter.title),
            onConfirm = {
                deletingChapterId = null
                onDeleteChapter(chapter.id)
            },
            onDismiss = { deletingChapterId = null }
        )
    }
}

// Chapters in their future numbered order, with arrows to move them, until "Valider"
@Composable
private fun ReorderChaptersContent(
    chapters: List<Chapter>,
    onMove: (id: String, offset: Int) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)

    Scaffold(
        topBar = {
            ParCoeurTopAppBar(
                title = stringResource(R.string.chapter_reorder_title),
                onBack = onCancel,
                actions = {
                    TextButton(onClick = onConfirm) {
                        Text(text = stringResource(R.string.action_validate))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(items = chapters, key = { _, chapter -> chapter.id }) { index, chapter ->
                ReorderChapterRow(
                    number = index + 1,
                    title = chapter.title,
                    canMoveUp = index > 0,
                    canMoveDown = index < chapters.lastIndex,
                    onMoveUp = { onMove(chapter.id, -1) },
                    onMoveDown = { onMove(chapter.id, 1) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterListPreview() {
    ParCoeurTheme {
        ChapterListContent(
            uiState = ChapterListUiState(
                course = Course(
                    id = "c",
                    name = "Biologie cellulaire",
                    numberedChapters = true,
                    teachers = listOf(Teacher(id = "t", name = "Mme Martin"))
                ),
                chapters = listOf(
                    ChapterListItem(
                        chapter = Chapter(id = "1", courseId = "c", title = "La cellule", position = 1),
                        number = 1,
                        progress = LearningProgress(learned = 2, total = 4)
                    ),
                    ChapterListItem(
                        chapter = Chapter(id = "2", courseId = "c", title = "La division cellulaire", position = 2),
                        number = 2,
                        progress = LearningProgress.EMPTY
                    )
                ),
                deadlines = listOf(
                    Deadline(
                        id = "d",
                        courseId = "c",
                        title = "Partiel",
                        date = LocalDate.of(2027, 1, 15),
                        chapterIds = listOf("1")
                    ),
                    Deadline(id = "e", courseId = "c", title = "Oral", date = LocalDate.of(2027, 2, 3))
                ),
                today = LocalDate.of(2027, 1, 10),
                isLoading = false
            ),
            onBack = {},
            onChapterClick = {},
            onDeadlinesClick = {},
            onExport = {},
            floatingButtons = remember { FloatingButtonsState(emptyMap()) },
            games = GamesActions(
                count = { 0 },
                onStart = { _, _ -> },
                countFlashcards = { 0 },
                onStartFlashcards = { _, _ -> }
            ),
            onSortOrderChange = {},
            onMoveChapter = { _, _ -> },
            onConfirmReorder = {},
            onCancelReorder = {},
            onAddChapter = { _, _ -> },
            onToggleGroup = {},
            onRenameChapter = { _, _ -> },
            onDeleteChapter = {},
            onSetChapterVisibility = { _, _ -> },
            teacherActions = TeacherActions.NONE
        )
    }
}
