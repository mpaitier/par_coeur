package com.mpaitier.parcoeur.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.features.calendar.presentation.screens.CalendarScreen
import com.mpaitier.parcoeur.features.chapter.presentation.screens.ChapterListScreen
import com.mpaitier.parcoeur.features.course.presentation.screens.CourseListScreen
import com.mpaitier.parcoeur.features.deadline.presentation.screens.DeadlineListScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionCreationScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionDetailScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionListScreen
import com.mpaitier.parcoeur.features.learning.presentation.screens.ExerciseScreen
import com.mpaitier.parcoeur.features.settings.presentation.screens.SettingsScreen
import com.mpaitier.parcoeur.shared.components.rememberFloatingButtonsState

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    // The menu and add buttons keep the place chosen by the user on every main screen
    val floatingButtons = rememberFloatingButtonsState()

    NavHost(navController = navController, startDestination = Route.CourseList) {
        composable<Route.CourseList> {
            CourseListScreen(
                onCourseClick = { courseId -> navController.navigate(Route.ChapterList(courseId)) },
                onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                onSettingsClick = { navController.openMainScreen(Route.Settings) },
                floatingButtons = floatingButtons
            )
        }

        // Main screens reached from the menu: going back always leads to the courses
        composable<Route.Calendar> {
            CalendarScreen(
                onCoursesClick = { navController.popBackStack<Route.CourseList>(inclusive = false) },
                onSettingsClick = { navController.openMainScreen(Route.Settings) },
                floatingButtons = floatingButtons
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onCoursesClick = { navController.popBackStack<Route.CourseList>(inclusive = false) },
                onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                floatingButtons = floatingButtons
            )
        }

        composable<Route.ChapterList> { backStackEntry ->
            val courseId = backStackEntry.toRoute<Route.ChapterList>().courseId
            ChapterListScreen(
                onBack = { navController.navigateUp() },
                onChapterClick = { chapterId -> navController.navigate(Route.DefinitionList(chapterId)) },
                onDeadlinesClick = { navController.navigate(Route.DeadlineList(courseId)) }
            )
        }

        composable<Route.DeadlineList> {
            DeadlineListScreen(onBack = { navController.navigateUp() })
        }

        composable<Route.DefinitionList> { backStackEntry ->
            val chapterId = backStackEntry.toRoute<Route.DefinitionList>().chapterId
            DefinitionListScreen(
                onBack = { navController.navigateUp() },
                onAddDefinition = { navController.navigate(Route.DefinitionCreation(chapterId)) },
                onShowDefinition = { definitionId -> navController.navigate(Route.DefinitionDetail(definitionId)) },
                onEditDefinition = { definitionId ->
                    navController.navigate(Route.DefinitionDetail(definitionId, startEditing = true))
                },
                onExercise = { definitionId -> navController.navigate(Route.Exercise(definitionId)) }
            )
        }

        composable<Route.DefinitionCreation> {
            DefinitionCreationScreen(onBack = { navController.navigateUp() })
        }

        composable<Route.DefinitionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.DefinitionDetail>()
            val definitionId = route.definitionId
            DefinitionDetailScreen(
                startEditing = route.startEditing,
                onBack = { navController.navigateUp() },
                onExercise = { navController.navigate(Route.Exercise(definitionId)) }
            )
        }

        composable<Route.Exercise> {
            ExerciseScreen(onBack = { navController.navigateUp() })
        }
    }
}

// Calendar and settings sit right above the courses: switching between them
// replaces the current one, so going back always leads to the courses
private fun NavController.openMainScreen(route: Route) {
    navigate(route) {
        popUpTo<Route.CourseList>()
        launchSingleTop = true
    }
}
