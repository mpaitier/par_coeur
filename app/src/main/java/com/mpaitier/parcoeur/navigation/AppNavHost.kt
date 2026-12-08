package com.mpaitier.parcoeur.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.features.account.presentation.screens.ProfileSetupScreen
import com.mpaitier.parcoeur.features.auth.presentation.screens.SignInScreen
import com.mpaitier.parcoeur.features.auth.presentation.screens.SignUpScreen
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SessionState
import com.mpaitier.parcoeur.features.auth.presentation.viewmodels.SessionViewModel
import com.mpaitier.parcoeur.features.calendar.presentation.screens.CalendarScreen
import com.mpaitier.parcoeur.features.chapter.presentation.screens.ChapterListScreen
import com.mpaitier.parcoeur.features.course.presentation.screens.CourseListScreen
import com.mpaitier.parcoeur.features.course.presentation.theme.CourseColorSource
import com.mpaitier.parcoeur.features.course.presentation.theme.CourseThemed
import com.mpaitier.parcoeur.features.deadline.presentation.screens.DeadlineListScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionCreationScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionDetailScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionListScreen
import com.mpaitier.parcoeur.features.learning.presentation.screens.ExerciseScreen
import com.mpaitier.parcoeur.features.library.presentation.screens.LibraryScreen
import com.mpaitier.parcoeur.features.settings.presentation.screens.SettingsScreen
import com.mpaitier.parcoeur.shared.components.rememberFloatingButtonsState
import kotlinx.coroutines.delay

// The whole app needs a signed-in user: the sign in screens are shown
// whenever nobody is signed in, and leave on their own after a sign in
@Composable
fun AppNavHost(sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.Factory)) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val needsProfileSetup by sessionViewModel.needsProfileSetup.collectAsStateWithLifecycle()

    // Nothing to show during the few milliseconds it takes to restore the session
    if (session != SessionState.LOADING) {
        AppNavGraph(signedIn = session == SessionState.SIGNED_IN, needsProfileSetup = needsProfileSetup)
    }
}

// Right after a sign in, how long to wait for the server to tell whether
// the profile step comes first, before opening the courses anyway
private const val PROFILE_SETUP_WAIT_MILLIS = 3_000L

@Composable
private fun AppNavGraph(signedIn: Boolean, needsProfileSetup: Boolean?) {
    val navController = rememberNavController()
    // The menu and add buttons keep the place chosen by the user on every main screen
    val floatingButtons = rememberFloatingButtonsState(AppContainer.floatingButtonsStore)
    // Chosen once: later sign ins and sign outs navigate instead of rebuilding the graph
    val startDestination: Route = remember { if (signedIn) Route.CourseList else Route.SignIn }

    LaunchedEffect(signedIn, needsProfileSetup) {
        val destination = navController.currentDestination
        val onAuthScreen = destination != null &&
            (destination.hasRoute<Route.SignIn>() || destination.hasRoute<Route.SignUp>())
        val onProfileSetup = destination?.hasRoute<Route.ProfileSetup>() == true
        // Restarted as soon as the answer comes, which cancels the wait
        if (signedIn && onAuthScreen && needsProfileSetup == null) delay(PROFILE_SETUP_WAIT_MILLIS)
        val target = when {
            !signedIn -> Route.SignIn.takeIf { !onAuthScreen }
            needsProfileSetup == true -> Route.ProfileSetup.takeIf { !onProfileSetup }
            onAuthScreen || (onProfileSetup && needsProfileSetup == false) -> Route.CourseList
            else -> null
        }
        // The back stack is cleared: going back must not cross the sign in
        if (target != null) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable<Route.SignIn> {
            SignInScreen(onSignUpClick = { navController.navigate(Route.SignUp) })
        }

        composable<Route.SignUp> {
            SignUpScreen(onBack = { navController.navigateUp() })
        }

        composable<Route.ProfileSetup> {
            ProfileSetupScreen()
        }

        composable<Route.CourseList> {
            CourseListScreen(
                onCourseClick = { courseId -> navController.navigate(Route.ChapterList(courseId)) },
                onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                onLibraryClick = { navController.openMainScreen(Route.Library) },
                onSettingsClick = { navController.openMainScreen(Route.Settings) },
                floatingButtons = floatingButtons
            )
        }

        // Main screens reached from the menu: going back always leads to the courses
        composable<Route.Calendar> {
            CalendarScreen(
                onCoursesClick = { navController.popBackStack<Route.CourseList>(inclusive = false) },
                onLibraryClick = { navController.openMainScreen(Route.Library) },
                onSettingsClick = { navController.openMainScreen(Route.Settings) },
                floatingButtons = floatingButtons
            )
        }

        composable<Route.Library> {
            LibraryScreen(
                onCoursesClick = { navController.popBackStack<Route.CourseList>(inclusive = false) },
                onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                onSettingsClick = { navController.openMainScreen(Route.Settings) },
                onOpenCourse = { courseId ->
                    navController.popBackStack<Route.CourseList>(inclusive = false)
                    navController.navigate(Route.ChapterList(courseId))
                },
                floatingButtons = floatingButtons
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onCoursesClick = { navController.popBackStack<Route.CourseList>(inclusive = false) },
                onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                onLibraryClick = { navController.openMainScreen(Route.Library) },
                floatingButtons = floatingButtons
            )
        }

        composable<Route.ChapterList> { backStackEntry ->
            val courseId = backStackEntry.toRoute<Route.ChapterList>().courseId
            CourseThemed(CourseColorSource.Course(courseId)) {
                ChapterListScreen(
                    onBack = { navController.navigateUp() },
                    onChapterClick = { chapterId -> navController.navigate(Route.DefinitionList(chapterId)) },
                    onDeadlinesClick = { navController.navigate(Route.DeadlineList(courseId)) },
                    floatingButtons = floatingButtons,
                    onStartExercises = { definitionIds -> navController.navigate(Route.Exercise.series(definitionIds)) }
                )
            }
        }

        composable<Route.DeadlineList> { backStackEntry ->
            val courseId = backStackEntry.toRoute<Route.DeadlineList>().courseId
            CourseThemed(CourseColorSource.Course(courseId)) {
                DeadlineListScreen(onBack = { navController.navigateUp() }, floatingButtons = floatingButtons)
            }
        }

        composable<Route.DefinitionList> { backStackEntry ->
            val chapterId = backStackEntry.toRoute<Route.DefinitionList>().chapterId
            CourseThemed(CourseColorSource.Chapter(chapterId)) {
                DefinitionListScreen(
                    onBack = { navController.navigateUp() },
                    onAddDefinition = { navController.navigate(Route.DefinitionCreation(chapterId)) },
                    onShowDefinition = { definitionId -> navController.navigate(Route.DefinitionDetail(definitionId)) },
                    floatingButtons = floatingButtons,
                    onStartExercises = { definitionIds -> navController.navigate(Route.Exercise.series(definitionIds)) }
                )
            }
        }

        composable<Route.DefinitionCreation> { backStackEntry ->
            val chapterId = backStackEntry.toRoute<Route.DefinitionCreation>().chapterId
            CourseThemed(CourseColorSource.Chapter(chapterId)) {
                DefinitionCreationScreen(onBack = { navController.navigateUp() })
            }
        }

        composable<Route.DefinitionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.DefinitionDetail>()
            val definitionId = route.definitionId
            CourseThemed(CourseColorSource.Definition(definitionId)) {
                DefinitionDetailScreen(
                    startEditing = route.startEditing,
                    onBack = { navController.navigateUp() },
                    onExercise = { navController.navigate(Route.Exercise(definitionId)) }
                )
            }
        }

        composable<Route.Exercise> { backStackEntry ->
            val definitionId = backStackEntry.toRoute<Route.Exercise>().definitionId
            CourseThemed(CourseColorSource.Definition(definitionId)) {
                ExerciseScreen(onBack = { navController.navigateUp() })
            }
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
