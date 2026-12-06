package com.mpaitier.parcoeur.features.calendar.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.theme.ParCoeurTheme
import com.mpaitier.parcoeur.features.calendar.presentation.components.CalendarMonth
import com.mpaitier.parcoeur.features.calendar.presentation.components.DayDeadlinesSheet
import com.mpaitier.parcoeur.features.calendar.presentation.viewmodels.CalendarUiState
import com.mpaitier.parcoeur.features.calendar.presentation.viewmodels.CalendarViewModel
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.deadline.domain.entities.Deadline
import com.mpaitier.parcoeur.features.deadline.domain.entities.DeadlineDetails
import com.mpaitier.parcoeur.shared.components.MainMenuButton
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.mainMenuItems
import java.time.LocalDate
import java.time.YearMonth

// Deadlines of every course, month by month
@Composable
fun CalendarScreen(
    onCoursesClick: () -> Unit,
    viewModel: CalendarViewModel = viewModel(factory = CalendarViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarContent(
        uiState = uiState,
        onCoursesClick = onCoursesClick,
        onPreviousMonth = viewModel::showPreviousMonth,
        onNextMonth = viewModel::showNextMonth,
        onDayClick = viewModel::selectDate,
        onDismissDay = viewModel::clearSelection
    )
}

@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onCoursesClick: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onDismissDay: () -> Unit
) {
    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.calendar_title)) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            CalendarMonth(
                month = uiState.month,
                today = uiState.today,
                deadlinesByDate = uiState.deadlinesByDate,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onDayClick = onDayClick,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp)
            )
            MainMenuButton(
                items = mainMenuItems(onCoursesClick = onCoursesClick, onCalendarClick = {}),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            )
        }
    }

    val selectedDate = uiState.selectedDate
    if (selectedDate != null && uiState.selectedDeadlines.isNotEmpty()) {
        DayDeadlinesSheet(
            date = selectedDate,
            today = uiState.today,
            deadlines = uiState.selectedDeadlines,
            onDismiss = onDismissDay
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
                month = YearMonth.of(2026, 12),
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
            onPreviousMonth = {},
            onNextMonth = {},
            onDayClick = {},
            onDismissDay = {}
        )
    }
}
