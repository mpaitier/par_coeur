package com.mpaitier.parcoeur.features.course.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.chapter.presentation.components.ManageTeachersDialog
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.presentation.components.CourseCard
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListItem
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListUiState
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListViewModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.features.learning.domain.entities.ReviewStats
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import com.mpaitier.parcoeur.features.year.presentation.components.YearPlaceDialog
import com.mpaitier.parcoeur.features.year.presentation.components.yearPlaceLabel
import com.mpaitier.parcoeur.shared.components.ColorPickerDialog
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.FloatingAddAction
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.InlineCreationCard
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.presetColors
import java.time.LocalDate

private const val NEW_COURSE_KEY = "new-course"
private const val UNPLACED_INFO_KEY = "unplaced-info"
private val NewCourseStripeWidth = 48.dp

@Composable
fun CourseListScreen(
    onBack: () -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: CourseListViewModel = viewModel(factory = CourseListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val newCourseId by viewModel.newCourseId.collectAsStateWithLifecycle()
    // Back to the years, by the arrow or the system: the app will open there next time
    val leave = {
        viewModel.leave()
        onBack()
    }
    BackHandler(onBack = leave)

    CourseListContent(
        uiState = uiState,
        onBack = leave,
        onCourseClick = onCourseClick,
        onCalendarClick = onCalendarClick,
        onLibraryClick = onLibraryClick,
        onSettingsClick = onSettingsClick,
        floatingButtons = floatingButtons,
        onAddCourse = viewModel::addCourse,
        onUpdateCourse = viewModel::updateCourse,
        onDeleteCourse = viewModel::deleteCourse,
        onSetCourseVisibility = viewModel::setCourseVisibility,
        moveActions = MoveCourseActions(onMove = viewModel::moveCourse, onCreateYear = viewModel::addYear),
        newCourseId = newCourseId,
        newCourseTeachers = NewCourseTeacherActions(
            onAdd = viewModel::addTeacher,
            onRename = viewModel::renameTeacher,
            onRemove = viewModel::removeTeacher,
            onDone = viewModel::dismissNewCourse
        )
    )
}

// Moving a course to another year or period, creating a year on the way if needed
private class MoveCourseActions(
    val onMove: (courseId: String, target: YearPlace) -> Unit,
    val onCreateYear: (draft: YearDraft, onCreated: (StudyYear) -> Unit) -> Unit
) {
    companion object {
        val NONE = MoveCourseActions(onMove = { _, _ -> }, onCreateYear = { _, _ -> })
    }
}

// Teachers of the course just created, offered once in a dialog
private class NewCourseTeacherActions(
    val onAdd: (courseId: String, name: String) -> Unit,
    val onRename: (courseId: String, teacherId: String, name: String) -> Unit,
    val onRemove: (courseId: String, teacherId: String) -> Unit,
    val onDone: () -> Unit
) {
    companion object {
        val NONE = NewCourseTeacherActions(
            onAdd = { _, _ -> },
            onRename = { _, _, _ -> },
            onRemove = { _, _ -> },
            onDone = {}
        )
    }
}

@Composable
private fun CourseListContent(
    uiState: CourseListUiState,
    onBack: () -> Unit,
    onCourseClick: (id: String) -> Unit,
    onCalendarClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onAddCourse: (name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onUpdateCourse: (id: String, name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onDeleteCourse: (id: String) -> Unit,
    onSetCourseVisibility: (id: String, isPublic: Boolean) -> Unit,
    moveActions: MoveCourseActions,
    newCourseId: String?,
    newCourseTeachers: NewCourseTeacherActions
) {
    // Course being created or edited in place. Plain remember: leaving the screen drops it.
    var draft by remember { mutableStateOf<CourseDraft?>(null) }
    var showColorPicker by remember { mutableStateOf(false) }
    // Only ids are saved: they survive a rotation, unlike Course objects
    var deletingCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    var publishingCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    var movingCourseId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = placeTitle(uiState), onBack = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CourseListBody(
                uiState = uiState,
                draft = draft,
                draftActions = CourseDraftActions(
                    onChange = { draft = it },
                    onColorClick = { showColorPicker = true },
                    onConfirm = { confirmed ->
                        val name = confirmed.name.trim()
                        if (confirmed.courseId == null) {
                            onAddCourse(name, confirmed.color, confirmed.numberedChapters)
                        } else {
                            onUpdateCourse(confirmed.courseId, name, confirmed.color, confirmed.numberedChapters)
                        }
                        draft = null
                    },
                    onCancel = { draft = null }
                ),
                onCourseClick = onCourseClick,
                onEdit = { course ->
                    draft = CourseDraft(
                        courseId = course.id,
                        name = course.name,
                        color = course.color,
                        numberedChapters = course.numberedChapters
                    )
                },
                onDelete = { deletingCourseId = it },
                onMove = { movingCourseId = it },
                onToggleVisibility = { course ->
                    // Making a course public is confirmed, making it private is not
                    if (course.isPublic) {
                        onSetCourseVisibility(course.id, false)
                    } else {
                        publishingCourseId = course.id
                    }
                }
            )
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.COURSES,
                    onCoursesClick = {},
                    onCalendarClick = onCalendarClick,
                    onLibraryClick = onLibraryClick,
                    onSettingsClick = onSettingsClick
                ),
                addAction = if (draft != null || uiState.place.isUnplaced) {
                    null
                } else {
                    // Each new course starts with a different preset color
                    FloatingAddAction(label = stringResource(R.string.course_add)) {
                        draft = CourseDraft(color = presetColors[uiState.courses.size % presetColors.size])
                    }
                }
            )
        }
    }

    val currentDraft = draft
    if (currentDraft != null && showColorPicker) {
        ColorPickerDialog(
            initialColor = currentDraft.color,
            recentColors = uiState.recentColors,
            onConfirm = { color ->
                draft = currentDraft.copy(color = color)
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }

    uiState.courses.firstOrNull { it.course.id == publishingCourseId }?.course?.let { course ->
        AlertDialog(
            onDismissRequest = { publishingCourseId = null },
            title = { Text(text = stringResource(R.string.visibility_publish_title)) },
            text = { Text(text = stringResource(R.string.visibility_publish_message, course.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        publishingCourseId = null
                        onSetCourseVisibility(course.id, true)
                    }
                ) {
                    Text(text = stringResource(R.string.visibility_make_public))
                }
            },
            dismissButton = {
                TextButton(onClick = { publishingCourseId = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Shown once the new course is in the list, which is almost immediate
    uiState.courses.firstOrNull { it.course.id == newCourseId }?.course?.let { course ->
        ManageTeachersDialog(
            teachers = course.teachers,
            onAdd = { name -> newCourseTeachers.onAdd(course.id, name) },
            onRename = { id, name -> newCourseTeachers.onRename(course.id, id, name) },
            onRemove = { id -> newCourseTeachers.onRemove(course.id, id) },
            onDismiss = newCourseTeachers.onDone,
            info = stringResource(R.string.teachers_optional_info, course.name)
        )
    }

    uiState.courses.firstOrNull { it.course.id == movingCourseId }?.course?.let { course ->
        YearPlaceDialog(
            title = stringResource(R.string.course_move_title),
            confirmLabel = stringResource(R.string.course_move),
            years = uiState.years,
            initialPlace = YearPlace(course.yearId, course.period),
            recentColors = uiState.recentColors,
            onCreateYear = moveActions.onCreateYear,
            onConfirm = { target ->
                movingCourseId = null
                moveActions.onMove(course.id, target)
            },
            onDismiss = { movingCourseId = null },
            message = course.name
        )
    }

    uiState.courses.firstOrNull { it.course.id == deletingCourseId }?.course?.let { course ->
        ConfirmDeleteDialog(
            title = stringResource(R.string.course_delete_title),
            message = stringResource(R.string.course_delete_message, course.name),
            onConfirm = {
                deletingCourseId = null
                onDeleteCourse(course.id)
            },
            onDismiss = { deletingCourseId = null }
        )
    }
}

// A course being created (courseId null, shown at the end of the list) or edited (shown in place)
private data class CourseDraft(
    val courseId: String? = null,
    val name: String = "",
    val color: Int,
    val numberedChapters: Boolean = false
)

private class CourseDraftActions(
    val onChange: (CourseDraft) -> Unit,
    val onColorClick: () -> Unit,
    val onConfirm: (CourseDraft) -> Unit,
    val onCancel: () -> Unit
)

@Composable
private fun CourseListBody(
    uiState: CourseListUiState,
    draft: CourseDraft?,
    draftActions: CourseDraftActions,
    onCourseClick: (id: String) -> Unit,
    onEdit: (Course) -> Unit,
    onDelete: (id: String) -> Unit,
    onMove: (id: String) -> Unit,
    onToggleVisibility: (Course) -> Unit
) {
    val listState = rememberLazyListState()
    val isCreating = draft != null && draft.courseId == null
    LaunchedEffect(isCreating) {
        if (isCreating) listState.animateScrollToItem(uiState.courses.size)
    }
    when {
        uiState.isLoading -> Unit

        uiState.courses.isEmpty() && !isCreating -> EmptyState(
            message = stringResource(R.string.course_list_empty)
        )

        uiState.place.isUnplaced -> UnplacedCourseList(
            uiState = uiState,
            onCourseClick = onCourseClick,
            onEdit = onEdit,
            onDelete = onDelete,
            onMove = onMove,
            onToggleVisibility = onToggleVisibility
        )

        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = uiState.courses, key = { it.course.id }) { item ->
                val course = item.course
                if (draft != null && draft.courseId == course.id) {
                    CourseDraftCard(draft = draft, actions = draftActions)
                } else {
                    CourseCard(
                        course = course,
                        progress = item.progress,
                        stats = item.stats,
                        nextDeadline = item.nextDeadline,
                        today = uiState.today,
                        onClick = { onCourseClick(course.id) },
                        onEdit = { onEdit(course) },
                        onDelete = { onDelete(course.id) },
                        onMove = { onMove(course.id) },
                        onToggleVisibility = { onToggleVisibility(course) }
                    )
                }
            }
            if (draft != null && isCreating) {
                item(key = NEW_COURSE_KEY) {
                    CourseDraftCard(draft = draft, actions = draftActions)
                }
            }
        }
    }
}

// Courses created before years existed: no creation here, they are only moved away
@Composable
private fun UnplacedCourseList(
    uiState: CourseListUiState,
    onCourseClick: (id: String) -> Unit,
    onEdit: (Course) -> Unit,
    onDelete: (id: String) -> Unit,
    onMove: (id: String) -> Unit,
    onToggleVisibility: (Course) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = UNPLACED_INFO_KEY) {
            Text(
                text = stringResource(R.string.year_unplaced_info),
                modifier = Modifier.padding(bottom = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items = uiState.courses, key = { it.course.id }) { item ->
            val course = item.course
            CourseCard(
                course = course,
                progress = item.progress,
                stats = item.stats,
                nextDeadline = item.nextDeadline,
                today = uiState.today,
                onClick = { onCourseClick(course.id) },
                onEdit = { onEdit(course) },
                onDelete = { onDelete(course.id) },
                onMove = { onMove(course.id) },
                onToggleVisibility = { onToggleVisibility(course) }
            )
        }
    }
}

// "L1 · S1", or "Sans année" for the courses created before years existed
@Composable
private fun placeTitle(uiState: CourseListUiState): String {
    val year = uiState.year
    return when {
        uiState.place.isUnplaced -> stringResource(R.string.year_unplaced)
        year != null -> yearPlaceLabel(year, uiState.place.period)
        else -> stringResource(R.string.menu_courses)
    }
}

// Name, color and numbering of a course, typed straight in the list
@Composable
private fun CourseDraftCard(draft: CourseDraft, actions: CourseDraftActions) {
    InlineCreationCard(
        value = draft.name,
        onValueChange = { actions.onChange(draft.copy(name = it)) },
        placeholder = stringResource(R.string.course_name_label),
        onConfirm = { actions.onConfirm(draft) },
        onCancel = actions.onCancel,
        leading = { NewCourseColorStripe(color = draft.color, onClick = actions.onColorClick) },
        below = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.course_numbered_chapters),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = draft.numberedChapters,
                    onCheckedChange = { actions.onChange(draft.copy(numberedChapters = it)) }
                )
            }
        }
    )
}

// Wide stripe of the course being typed: a tap opens the color picker
@Composable
private fun NewCourseColorStripe(color: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(NewCourseStripeWidth)
            .fillMaxHeight()
            .background(Color(color))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_edit),
            contentDescription = stringResource(R.string.course_color_label),
            modifier = Modifier.size(20.dp),
            tint = Color.White
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseListPreview() {
    val today = LocalDate.of(2027, 1, 10)
    ParCoeurTheme {
        CourseListContent(
            uiState = CourseListUiState(
                courses = listOf(
                    CourseListItem(
                        course = Course(id = "1", name = "Biologie cellulaire", color = presetColors[8]),
                        progress = LearningProgress(learned = 3, total = 10),
                        stats = ReviewStats(flashcards = LearningProgress(learned = 2, total = 5), lastReviewedAt = 0L),
                        nextDeadline = Deadline(id = "d", courseId = "1", title = "Partiel", date = today.plusDays(5))
                    ),
                    CourseListItem(
                        course = Course(id = "2", name = "Droit civil", color = presetColors[4]),
                        progress = LearningProgress.EMPTY,
                        nextDeadline = null
                    )
                ),
                today = today,
                isLoading = false
            ),
            onBack = {},
            onCourseClick = {},
            onCalendarClick = {},
            onLibraryClick = {},
            onSettingsClick = {},
            floatingButtons = remember { FloatingButtonsState(emptyMap()) },
            onAddCourse = { _, _, _ -> },
            newCourseId = null,
            newCourseTeachers = NewCourseTeacherActions.NONE,
            onUpdateCourse = { _, _, _, _ -> },
            onDeleteCourse = {},
            onSetCourseVisibility = { _, _ -> },
            moveActions = MoveCourseActions.NONE
        )
    }
}
