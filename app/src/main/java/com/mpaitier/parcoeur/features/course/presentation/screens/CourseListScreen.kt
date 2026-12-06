package com.mpaitier.parcoeur.features.course.presentation.screens

import androidx.compose.foundation.layout.Arrangement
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
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListUiState
import com.mpaitier.parcoeur.features.course.presentation.viewmodels.CourseListViewModel
import com.mpaitier.parcoeur.shared.components.EmptyState
import com.mpaitier.parcoeur.shared.components.ParCoeurTopAppBar
import com.mpaitier.parcoeur.shared.components.TextInputDialog

@Composable
fun CourseListScreen(
    onCourseClick: (courseId: String) -> Unit,
    viewModel: CourseListViewModel = viewModel(factory = CourseListViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CourseListContent(
        uiState = uiState,
        onCourseClick = onCourseClick,
        onAddCourse = { name -> viewModel.addCourse(name, onCreated = onCourseClick) }
    )
}

@Composable
private fun CourseListContent(
    uiState: CourseListUiState,
    onCourseClick: (String) -> Unit,
    onAddCourse: (name: String) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { ParCoeurTopAppBar(title = stringResource(R.string.app_name)) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.course_add)
                )
            }
        }
    ) { padding ->
        when {
            uiState.isLoading -> Unit

            uiState.courses.isEmpty() -> EmptyState(
                message = stringResource(R.string.course_list_empty),
                modifier = Modifier.padding(padding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = uiState.courses, key = { it.id }) { course ->
                    CourseCard(course = course, onClick = { onCourseClick(course.id) })
                }
            }
        }
    }

    if (showAddDialog) {
        TextInputDialog(
            title = stringResource(R.string.course_add),
            label = stringResource(R.string.course_name_label),
            confirmLabel = stringResource(R.string.action_create),
            onConfirm = { name ->
                showAddDialog = false
                onAddCourse(name)
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseListPreview() {
    ParCoeurTheme {
        CourseListContent(
            uiState = CourseListUiState(
                courses = listOf(
                    Course(id = "1", name = "Biologie cellulaire"),
                    Course(id = "2", name = "Droit civil")
                ),
                isLoading = false
            ),
            onCourseClick = {},
            onAddCourse = {}
        )
    }
}
