package com.mpaitier.parcoeur.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.mpaitier.parcoeur.features.changelog.presentation.components.NewsAnnouncementDialog
import com.mpaitier.parcoeur.features.chapter.presentation.screens.ChapterListScreen
import com.mpaitier.parcoeur.features.course.presentation.screens.CourseListScreen
import com.mpaitier.parcoeur.features.course.presentation.theme.CourseColorSource
import com.mpaitier.parcoeur.features.course.presentation.theme.CourseThemed
import com.mpaitier.parcoeur.features.deadline.presentation.screens.DeadlineListScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionCreationScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionDetailScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionListScreen
import com.mpaitier.parcoeur.features.flashcard.presentation.screens.FlashcardDetailScreen
import com.mpaitier.parcoeur.features.flashcard.presentation.screens.FlashcardEditorScreen
import com.mpaitier.parcoeur.features.flashcard.presentation.screens.FlashcardTrainingScreen
import com.mpaitier.parcoeur.features.learning.presentation.screens.ExerciseScreen
import com.mpaitier.parcoeur.features.library.presentation.screens.AuthorScreen
import com.mpaitier.parcoeur.features.library.presentation.screens.LibraryScreen
import com.mpaitier.parcoeur.features.moderation.presentation.screens.TermsAcceptanceScreen
import com.mpaitier.parcoeur.features.moderation.presentation.screens.TermsScreen
import com.mpaitier.parcoeur.features.settings.presentation.screens.SettingsScreen
import com.mpaitier.parcoeur.features.transfer.presentation.screens.TermImportScreen
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.usecases.GetLastPlaceUseCase
import com.mpaitier.parcoeur.features.year.presentation.screens.YearListScreen
import com.mpaitier.parcoeur.shared.components.LocalMainMenu
import com.mpaitier.parcoeur.shared.components.MainMenuActions
import com.mpaitier.parcoeur.shared.components.rememberFloatingButtonsState
import kotlinx.coroutines.delay

// The whole app needs a signed-in user: the sign in screens are shown
// whenever nobody is signed in, and leave on their own after a sign in
@Composable
fun AppNavHost(sessionViewModel: SessionViewModel = viewModel(factory = SessionViewModel.Factory)) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val needsProfileSetup by sessionViewModel.needsProfileSetup.collectAsStateWithLifecycle()
    val needsTermsAcceptance by sessionViewModel.needsTermsAcceptance.collectAsStateWithLifecycle()

    // Nothing to show during the few milliseconds it takes to restore the session
    if (session != SessionState.LOADING) {
        AppNavGraph(
            signedIn = session == SessionState.SIGNED_IN,
            needsTermsAcceptance = needsTermsAcceptance,
            needsProfileSetup = needsProfileSetup
        )
    }
}

// Right after a sign in, how long to wait for the server to tell whether
// the terms or the profile step come first, before opening the courses anyway
private const val PROFILE_SETUP_WAIT_MILLIS = 3_000L

@Composable
private fun AppNavGraph(signedIn: Boolean, needsTermsAcceptance: Boolean?, needsProfileSetup: Boolean?) {
    val navController = rememberNavController()
    // The menu and add buttons keep the place chosen by the user on every main screen
    val floatingButtons = rememberFloatingButtonsState(AppContainer.floatingButtonsStore)
    // Chosen once: later sign ins and sign outs navigate instead of rebuilding the graph
    val startDestination: Route = remember { if (signedIn) Route.YearList else Route.SignIn }
    // The period left open last time, reopened above the years at launch
    val lastPlace = remember { if (signedIn) GetLastPlaceUseCase(AppContainer.lastPlaceRepository)() else null }

    LaunchedEffect(Unit) {
        lastPlace?.let { navController.navigate(Route.CourseList(it.yearId, it.period)) }
    }

    LaunchedEffect(signedIn, needsTermsAcceptance, needsProfileSetup) {
        val destination = navController.currentDestination
        val onAuthScreen = destination != null &&
            (destination.hasRoute<Route.SignIn>() || destination.hasRoute<Route.SignUp>())
        val onTermsAcceptance = destination?.hasRoute<Route.TermsAcceptance>() == true
        val onProfileSetup = destination?.hasRoute<Route.ProfileSetup>() == true
        val stepsUnknown = needsTermsAcceptance == null || needsProfileSetup == null
        // Restarted as soon as an answer comes, which cancels the wait
        if (signedIn && onAuthScreen && stepsUnknown) delay(PROFILE_SETUP_WAIT_MILLIS)
        val stepDone = (onTermsAcceptance && needsTermsAcceptance == false) ||
            (onProfileSetup && needsProfileSetup == false)
        // The terms come first, then the profile step, then the app
        val target = when {
            !signedIn -> Route.SignIn.takeIf { !onAuthScreen }
            needsTermsAcceptance == true -> Route.TermsAcceptance.takeIf { !onTermsAcceptance }
            needsProfileSetup == true -> Route.ProfileSetup.takeIf { !onProfileSetup }
            onAuthScreen || stepDone -> Route.YearList
            else -> null
        }
        // The back stack is cleared: going back must not cross the sign in
        if (target != null) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // The main menu on the screens that are none of its destinations
    val mainMenu = remember(navController, floatingButtons) {
        MainMenuActions(
            floatingButtons = floatingButtons,
            onCoursesClick = { navController.openCourses() },
            onCalendarClick = { navController.openMainScreen(Route.Calendar) },
            onLibraryClick = { navController.openMainScreen(Route.Library) },
            onSettingsClick = { navController.openMainScreen(Route.Settings()) }
        )
    }

    CompositionLocalProvider(LocalMainMenu provides mainMenu) {
        NavHost(navController = navController, startDestination = startDestination) {
            composable<Route.SignIn> {
                SignInScreen(onSignUpClick = { navController.navigate(Route.SignUp) })
            }

            composable<Route.SignUp> {
                SignUpScreen(onBack = { navController.navigateUp() })
            }

            composable<Route.TermsAcceptance> {
                TermsAcceptanceScreen()
            }

            composable<Route.ProfileSetup> {
                ProfileSetupScreen()
            }

            composable<Route.YearList> {
                YearListScreen(
                    onOpenPlace = { place -> navController.navigate(Route.CourseList(place.yearId, place.period)) },
                    onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                    onLibraryClick = { navController.openMainScreen(Route.Library) },
                    onSettingsClick = { navController.openMainScreen(Route.Settings()) },
                    floatingButtons = floatingButtons
                )
            }

            composable<Route.CourseList> {
                CourseListScreen(
                    onBack = { navController.popBackStack() },
                    onCourseClick = { courseId -> navController.navigate(Route.ChapterList(courseId)) },
                    onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                    onLibraryClick = { navController.openMainScreen(Route.Library) },
                    onSettingsClick = { navController.openMainScreen(Route.Settings()) },
                    floatingButtons = floatingButtons
                )
            }

            // Main screens reached from the menu: going back always leads to the courses (or the years)
            composable<Route.Calendar> {
                CalendarScreen(
                    onCoursesClick = { navController.openCourses() },
                    onLibraryClick = { navController.openMainScreen(Route.Library) },
                    onSettingsClick = { navController.openMainScreen(Route.Settings()) },
                    floatingButtons = floatingButtons
                )
            }

            composable<Route.Library> {
                LibraryScreen(
                    onCoursesClick = { navController.openCourses() },
                    onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                    onSettingsClick = { navController.openMainScreen(Route.Settings()) },
                    onOpenCourse = { courseId, place -> navController.openCopiedCourse(courseId, place) },
                    onOpenAuthor = { ownerId -> navController.navigate(Route.Author(ownerId)) },
                    floatingButtons = floatingButtons
                )
            }

            composable<Route.Author> {
                AuthorScreen(
                    onBack = { navController.navigateUp() },
                    onOpenCourse = { courseId, place -> navController.openCopiedCourse(courseId, place) }
                )
            }

            composable<Route.Settings> { backStackEntry ->
                SettingsScreen(
                    openNews = backStackEntry.toRoute<Route.Settings>().openNews,
                    onCoursesClick = { navController.openCourses() },
                    onCalendarClick = { navController.openMainScreen(Route.Calendar) },
                    onLibraryClick = { navController.openMainScreen(Route.Library) },
                    onTermsClick = { navController.navigate(Route.Terms) },
                    floatingButtons = floatingButtons
                )
            }

            composable<Route.Terms> {
                TermsScreen(onBack = { navController.navigateUp() })
            }

            composable<Route.ChapterList> { backStackEntry ->
                val courseId = backStackEntry.toRoute<Route.ChapterList>().courseId
                CourseThemed(CourseColorSource.Course(courseId)) {
                    ChapterListScreen(
                        onBack = { navController.navigateUp() },
                        onChapterClick = { chapterId -> navController.navigate(Route.DefinitionList(chapterId)) },
                        onDeadlinesClick = { navController.navigate(Route.DeadlineList(courseId)) },
                        floatingButtons = floatingButtons,
                        onStartExercises = { definitionIds ->
                            navController.navigate(Route.Exercise.series(definitionIds))
                        },
                        onStartFlashcards = { flashcardIds ->
                            navController.navigate(Route.FlashcardTraining.series(flashcardIds))
                        }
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
                        onShowDefinition = { definitionId ->
                            navController.navigate(Route.DefinitionDetail(definitionId))
                        },
                        onAddFlashcard = { navController.navigate(Route.FlashcardEditor(chapterId)) },
                        onShowFlashcard = { flashcardId -> navController.navigate(Route.FlashcardDetail(flashcardId)) },
                        onImport = { flashcards -> navController.navigate(Route.TermImport(chapterId, flashcards)) },
                        floatingButtons = floatingButtons,
                        onStartExercises = { definitionIds ->
                            navController.navigate(Route.Exercise.series(definitionIds))
                        },
                        onStartFlashcards = { flashcardIds ->
                            navController.navigate(Route.FlashcardTraining.series(flashcardIds))
                        }
                    )
                }
            }

            composable<Route.TermImport> { backStackEntry ->
                val chapterId = backStackEntry.toRoute<Route.TermImport>().chapterId
                CourseThemed(CourseColorSource.Chapter(chapterId)) {
                    TermImportScreen(onBack = { navController.navigateUp() })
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

            composable<Route.FlashcardEditor> { backStackEntry ->
                val chapterId = backStackEntry.toRoute<Route.FlashcardEditor>().chapterId
                CourseThemed(CourseColorSource.Chapter(chapterId)) {
                    FlashcardEditorScreen(onBack = { navController.navigateUp() })
                }
            }

            composable<Route.FlashcardDetail> { backStackEntry ->
                val flashcardId = backStackEntry.toRoute<Route.FlashcardDetail>().flashcardId
                CourseThemed(CourseColorSource.Flashcard(flashcardId)) {
                    FlashcardDetailScreen(
                        onBack = { navController.navigateUp() },
                        // The flashcard shown, which the arrows may have changed
                        onEdit = { chapterId, shownId ->
                            navController.navigate(Route.FlashcardEditor(chapterId = chapterId, flashcardId = shownId))
                        },
                        onTrain = { shownId -> navController.navigate(Route.FlashcardTraining(shownId)) }
                    )
                }
            }

            composable<Route.FlashcardTraining> { backStackEntry ->
                val flashcardId = backStackEntry.toRoute<Route.FlashcardTraining>().flashcardId
                CourseThemed(CourseColorSource.Flashcard(flashcardId)) {
                    FlashcardTrainingScreen(
                        onBack = { navController.navigateUp() },
                        // Back from the editor, the round goes on from the same card
                        onEdit = { chapterId, editedId ->
                            navController.navigate(Route.FlashcardEditor(chapterId = chapterId, flashcardId = editedId))
                        }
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

        // Once the user is in the app, past the terms and the profile step
        if (signedIn && needsTermsAcceptance == false && needsProfileSetup == false) {
            NewsAnnouncementDialog(onOpenNews = { navController.openMainScreen(Route.Settings(openNews = true)) })
        }
    }
}

// Calendar, library and settings sit right above the courses (or the years
// when no period is open): switching between them replaces the current one,
// so going back always leads to the courses
private fun NavController.openMainScreen(route: Route) {
    val coursesOpen = hasCourseList()
    navigate(route) {
        if (coursesOpen) popUpTo<Route.CourseList>() else popUpTo<Route.YearList>()
        launchSingleTop = true
    }
}

// "Courses" in the menu: the open period, or the last one, or the years
private fun NavController.openCourses() {
    if (hasCourseList()) {
        popBackStack<Route.CourseList>(inclusive = false)
        return
    }
    val place = GetLastPlaceUseCase(AppContainer.lastPlaceRepository)()
    if (place == null) {
        popBackStack<Route.YearList>(inclusive = false)
    } else {
        navigate(Route.CourseList(place.yearId, place.period)) {
            popUpTo<Route.YearList>()
            launchSingleTop = true
        }
    }
}

// A course copied from the library opens in its period, so going back shows it among its neighbours
private fun NavController.openCopiedCourse(courseId: String, place: YearPlace) {
    popBackStack<Route.YearList>(inclusive = false)
    navigate(Route.CourseList(place.yearId, place.period))
    navigate(Route.ChapterList(courseId))
}

private fun NavController.hasCourseList(): Boolean = runCatching { getBackStackEntry<Route.CourseList>() }.isSuccess
