package com.mpaitier.parcoeur.features.calendar.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.mpaitier.parcoeur.features.calendar.presentation.components.CalendarDeadlineDialog
import com.mpaitier.parcoeur.features.calendar.presentation.components.CalendarList
import com.mpaitier.parcoeur.features.calendar.presentation.components.DayDeadlinesSheet
import com.mpaitier.parcoeur.features.calendar.presentation.viewmodels.CalendarUiState
import com.mpaitier.parcoeur.features.calendar.presentation.viewmodels.CalendarViewModel
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.features.deadline.presentation.components.DeadlineDialog
import com.mpaitier.parcoeur.features.deadline.presentation.viewmodels.DeadlineForm
import com.mpaitier.parcoeur.shared.components.FloatingAddAction
import com.mpaitier.parcoeur.shared.components.FloatingButtonsState
import com.mpaitier.parcoeur.shared.components.MainDestination
import com.mpaitier.parcoeur.shared.components.MainFloatingButtons
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import com.mpaitier.parcoeur.shared.components.rememberFloatingButtonsState
import com.mpaitier.parcoeur.shared.components.rememberNotificationPermissionRequest
import java.time.LocalDate
import java.time.YearMonth

private const val DEFAULT_DAYS_AHEAD = 7L

// Deadlines of every course, month by month
@Composable
fun CalendarScreen(
    onCoursesClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarContent(
        uiState = uiState,
        onCoursesClick = onCoursesClick,
        onLibraryClick = onLibraryClick,
        onSettingsClick = onSettingsClick,
        floatingButtons = floatingButtons,
        onSelectDay = viewModel::selectDate,
        onDismissDay = viewModel::clearSelection,
        onAddDeadline = viewModel::addDeadline,
        onUpdateDeadline = viewModel::updateDeadline
    )
}

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onCoursesClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    floatingButtons: FloatingButtonsState,
    onSelectDay: (LocalDate) -> Unit,
    onDismissDay: () -> Unit,
    onAddDeadline: (courseId: String, form: DeadlineForm) -> Unit,
    onUpdateDeadline: (id: String, form: DeadlineForm) -> Unit
) {
    // Date of the deadline being created (epoch day), null when the dialog is closed
    var newDeadlineDay by rememberSaveable { mutableStateOf<Long?>(null) }
    // Deadline tapped in the sheet of a day, edited in the usual dialog
    var editingDeadlineId by rememberSaveable { mutableStateOf<String?>(null) }
    val requestNotificationPermission = rememberNotificationPermissionRequest()

    // A day with deadlines shows them; a free day to come opens the creation on that date
    val onDayClick: (LocalDate) -> Unit = { date ->
        when {
            uiState.deadlinesByDate.containsKey(date) -> onSelectDay(date)
            !date.isBefore(uiState.today) -> newDeadlineDay = date.toEpochDay()
        }
    }

    // No app bar: the name of the visible month stands at the top of the screen
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // The list opens on the current month, once the months are known
            if (!uiState.isLoading) {
                CalendarList(
                    months = uiState.months,
                    initialMonthIndex = uiState.currentMonthIndex,
                    today = uiState.today,
                    deadlinesByDate = uiState.deadlinesByDate,
                    onDayClick = onDayClick,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            MainFloatingButtons(
                state = floatingButtons,
                menuItems = mainMenuItems(
                    current = MainDestination.CALENDAR,
                    onCoursesClick = onCoursesClick,
                    onCalendarClick = {},
                    onLibraryClick = onLibraryClick,
                    onSettingsClick = onSettingsClick
                ),
                addAction = FloatingAddAction(label = stringResource(R.string.deadline_add)) {
                    newDeadlineDay = uiState.today.plusDays(DEFAULT_DAYS_AHEAD).toEpochDay()
                }
            )
        }
    }

    val selectedDate = uiState.selectedDate
    if (selectedDate != null && uiState.selectedDeadlines.isNotEmpty()) {
        DayDeadlinesSheet(
            date = selectedDate,
            today = uiState.today,
            deadlines = uiState.selectedDeadlines,
            onAddDeadline = {
                onDismissDay()
                newDeadlineDay = selectedDate.toEpochDay()
            },
            onEditDeadline = { details ->
                onDismissDay()
                editingDeadlineId = details.deadline.id
            },
            onDismiss = onDismissDay
        )
    }

    uiState.deadlinesByDate.values.flatten().firstOrNull { it.deadline.id == editingDeadlineId }?.let { details ->
        val deadline = details.deadline
        DeadlineDialog(
            title = stringResource(R.string.deadline_edit),
            confirmLabel = stringResource(R.string.action_save),
            chapters = uiState.chaptersByCourse[deadline.courseId].orEmpty(),
            initialTitle = deadline.title,
            initialDate = deadline.date,
            initialChapterIds = deadline.chapterIds,
            initialReminderDays = deadline.reminderDays,
            onConfirm = { form ->
                editingDeadlineId = null
                onUpdateDeadline(deadline.id, form)
                if (form.reminderDays.isNotEmpty()) requestNotificationPermission()
            },
            onDismiss = { editingDeadlineId = null }
        )
    }

    newDeadlineDay?.let { epochDay ->
        CalendarDeadlineDialog(
            courses = uiState.courses,
            chaptersByCourse = uiState.chaptersByCourse,
            initialDate = LocalDate.ofEpochDay(epochDay),
            onConfirm = { courseId, form ->
                newDeadlineDay = null
                onAddDeadline(courseId, form)
                if (form.reminderDays.isNotEmpty()) requestNotificationPermission()
            },
            onDismiss = { newDeadlineDay = null }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarPreview() {
    val today = LocalDate.of(2026, 12, 6)
    val biology = Course(id = "b", name = "Biologie", color = 0xFF4CAF50.toInt())
    val law = Course(id = "l", name = "Droit", color = 0xFF3F51B5.toInt())
    val exam = LocalDate.of(2026, 12, 18)
    ParCoeurTheme {
        CalendarContent(
            uiState = CalendarUiState(
                months = listOf(YearMonth.of(2026, 12), YearMonth.of(2027, 1)),
                today = today,
                deadlinesByDate = mapOf(
                    exam to listOf(
                        DeadlineDetails(Deadline("1", "b", "Partiel", exam), biology, emptyList()),
                        DeadlineDetails(Deadline("2", "l", "Oral", exam), law, emptyList())
                    )
                ),
                isLoading = false
            ),
            onCoursesClick = {},
            onLibraryClick = {},
            onSettingsClick = {},
            floatingButtons = rememberFloatingButtonsState(),
            onSelectDay = {},
            onDismissDay = {},
            onAddDeadline = { _, _ -> },
            onUpdateDeadline = { _, _ -> }
        )
    }
}
