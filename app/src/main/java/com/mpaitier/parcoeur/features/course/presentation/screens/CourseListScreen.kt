package com.mpaitier.parcoeur.features.course.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.presentation.components.CourseCard
import com.mpaitier.parcoeur.features.course.presentation.components.CourseDialog
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListItem
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListUiState
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListViewModel
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningProgress
import com.mpaitier.parcoeur.shared.components.ColorPickerDialog
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.InlineCreationCard
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainMenuButton
import com.mpaitier.parcoeur.shared.components.ParCoeurLogoTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.presetColors
import java.time.LocalDate

private const val NEW_COURSE_KEY = "new-course"
private val NewCourseStripeWidth = 48.dp

@Composable
fun CourseListScreen(
    onCourseClick: (courseId: String) -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: CourseListViewModel = viewModel(factory = CourseListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CourseListContent(
        uiState = uiState,
        onCourseClick = onCourseClick,
        onCalendarClick = onCalendarClick,
        onSettingsClick = onSettingsClick,
        onAddCourse = viewModel::addCourse,
        onUpdateCourse = viewModel::updateCourse,
        onDeleteCourse = viewModel::deleteCourse
    )
}

@Composable
private fun CourseListContent(
    uiState: CourseListUiState,
    onCourseClick: (id: String) -> Unit,
    onCalendarClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddCourse: (name: String, color: Int) -> Unit,
    onUpdateCourse: (id: String, name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onDeleteCourse: (id: String) -> Unit
) {
    // Only ids are saved: they survive a rotation, unlike Course objects
    // Inline creation: plain remember, so leaving the screen drops the course being created.
    // Each new course starts with a different preset color, the stripe opens the color picker.
    var isCreating by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newColor by remember { mutableIntStateOf(presetColors.first()) }
    var showColorPicker by remember { mutableStateOf(false) }
    var editingCourseId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingCourseId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { ParCoeurLogoTopAppBar() }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CourseListBody(
                uiState = uiState,
                creation = if (isCreating) {
                    CourseCreation(
                        name = newName,
                        color = newColor,
                        onNameChange = { newName = it },
                        onColorClick = { showColorPicker = true },
                        onConfirm = {
                            onAddCourse(newName.trim(), newColor)
                            isCreating = false
                        },
                        onCancel = { isCreating = false }
                    )
                } else {
                    null
                },
                onCourseClick = onCourseClick,
                onEdit = { editingCourseId = it },
                onDelete = { deletingCourseId = it }
            )
            // Add button on the left, main menu on the right
            if (!isCreating) {
                FloatingActionButton(
                    onClick = {
                        newName = ""
                        newColor = presetColors[uiState.courses.size % presetColors.size]
                        isCreating = true
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.course_add)
                    )
                }
            }
            MainMenuButton(
                items = mainMenuItems(
                    current = MainDestination.COURSES,
                    onCoursesClick = {},
                    onCalendarClick = onCalendarClick,
                    onSettingsClick = onSettingsClick
                ),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }

    if (isCreating && showColorPicker) {
        ColorPickerDialog(
            initialColor = newColor,
            recentColors = uiState.recentColors,
            onConfirm = { color ->
                newColor = color
                showColorPicker = false
            },
            onDismiss = { showColorPicker = false }
        )
    }

    uiState.courses.firstOrNull { it.course.id == editingCourseId }?.course?.let { course ->
        CourseDialog(
            title = stringResource(R.string.course_edit),
            confirmLabel = stringResource(R.string.action_save),
            initialName = course.name,
            initialColor = course.color,
            initialNumberedChapters = course.numberedChapters,
            recentColors = uiState.recentColors,
            onConfirm = { name, color, numbered ->
                editingCourseId = null
                onUpdateCourse(course.id, name, color, numbered)
            },
            onDismiss = { editingCourseId = null }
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

// The course being created, shown as the last card of the list
private class CourseCreation(
    val name: String,
    val color: Int,
    val onNameChange: (String) -> Unit,
    val onColorClick: () -> Unit,
    val onConfirm: () -> Unit,
    val onCancel: () -> Unit
)

@Composable
private fun CourseListBody(
    uiState: CourseListUiState,
    creation: CourseCreation?,
    onCourseClick: (id: String) -> Unit,
    onEdit: (id: String) -> Unit,
    onDelete: (id: String) -> Unit
) {
    val listState = rememberLazyListState()
    val isCreating = creation != null
    LaunchedEffect(isCreating) {
        if (isCreating) listState.animateScrollToItem(uiState.courses.size)
    }
    when {
        uiState.isLoading -> Unit

        uiState.courses.isEmpty() && creation == null -> EmptyState(
            message = stringResource(R.string.course_list_empty)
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
                CourseCard(
                    course = course,
                    progress = item.progress,
                    nextDeadline = item.nextDeadline,
                    today = uiState.today,
                    onClick = { onCourseClick(course.id) },
                    onEdit = { onEdit(course.id) },
                    onDelete = { onDelete(course.id) }
                )
            }
            if (creation != null) {
                item(key = NEW_COURSE_KEY) {
                    InlineCreationCard(
                        value = creation.name,
                        onValueChange = creation.onNameChange,
                        placeholder = stringResource(R.string.course_name_label),
                        onConfirm = creation.onConfirm,
                        onCancel = creation.onCancel,
                        leading = { NewCourseColorStripe(color = creation.color, onClick = creation.onColorClick) }
                    )
                }
            }
        }
    }
}

// Wide stripe of the new course: a tap opens the color picker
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
            onCourseClick = {},
            onCalendarClick = {},
            onSettingsClick = {},
            onAddCourse = { _, _ -> },
            onUpdateCourse = { _, _, _, _ -> },
            onDeleteCourse = {}
        )
    }
}
