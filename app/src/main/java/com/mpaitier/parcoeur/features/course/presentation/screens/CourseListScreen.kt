package com.mpaitier.parcoeur.features.course.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.mpaitier.parcoeur.shared.components.ConfirmDeleteDialog
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainMenuButton
import com.mpaitier.parcoeur.shared.components.ParCoeurLogoTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.presetColors
import java.time.LocalDate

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
        onAddCourse = { name, color, numbered ->
            viewModel.addCourse(name, color, numbered, onCreated = onCourseClick)
        },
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
    onAddCourse: (name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onUpdateCourse: (id: String, name: String, color: Int, numberedChapters: Boolean) -> Unit,
    onDeleteCourse: (id: String) -> Unit
) {
    // Only ids are saved: they survive a rotation, unlike Course objects
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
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
                onCourseClick = onCourseClick,
                onEdit = { editingCourseId = it },
                onDelete = { deletingCourseId = it }
            )
            // Add button on the left, main menu on the right
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.course_add)
                )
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

    if (showAddDialog) {
        CourseDialog(
            title = stringResource(R.string.course_add),
            confirmLabel = stringResource(R.string.action_create),
            // A different preset color for each new course, the user can change it
            initialColor = presetColors[uiState.courses.size % presetColors.size],
            recentColors = uiState.recentColors,
            onConfirm = { name, color, numbered ->
                showAddDialog = false
                onAddCourse(name, color, numbered)
            },
            onDismiss = { showAddDialog = false }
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

@Composable
private fun CourseListBody(
    uiState: CourseListUiState,
    onCourseClick: (id: String) -> Unit,
    onEdit: (id: String) -> Unit,
    onDelete: (id: String) -> Unit
) {
    when {
        uiState.isLoading -> Unit

        uiState.courses.isEmpty() -> EmptyState(message = stringResource(R.string.course_list_empty))

        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
        }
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
            onAddCourse = { _, _, _ -> },
            onUpdateCourse = { _, _, _, _ -> },
            onDeleteCourse = {}
        )
    }
}
