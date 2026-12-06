package com.mpaitier.parcoeur.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mpaitier.parcoeur.features.chapter.presentation.screens.ChapterListScreen
import com.mpaitier.parcoeur.features.course.presentation.screens.CourseListScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionDetailScreen
import com.mpaitier.parcoeur.features.definition.presentation.screens.DefinitionListScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Route.CourseList) {
        composable<Route.CourseList> {
            CourseListScreen(
                onCourseClick = { courseId -> navController.navigate(Route.ChapterList(courseId)) }
            )
        }

        composable<Route.ChapterList> {
            ChapterListScreen(
                onBack = { navController.navigateUp() },
                onChapterClick = { chapterId -> navController.navigate(Route.DefinitionList(chapterId)) }
            )
        }

        composable<Route.DefinitionList> {
            DefinitionListScreen(
                onBack = { navController.navigateUp() },
                onDefinitionClick = { definitionId -> navController.navigate(Route.DefinitionDetail(definitionId)) }
            )
        }

        composable<Route.DefinitionDetail> {
            DefinitionDetailScreen(onBack = { navController.navigateUp() })
        }
    }
}
