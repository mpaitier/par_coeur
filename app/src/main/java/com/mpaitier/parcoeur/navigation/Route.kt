package com.mpaitier.parcoeur.navigation

import kotlinx.serialization.Serializable

// Type-safe routes (Navigation Compose 2.8+).
// A route only carries ids: each ViewModel loads its own data.
sealed interface Route {
    @Serializable
    data object SignIn : Route

    @Serializable
    data object SignUp : Route

    @Serializable
    data object CourseList : Route

    @Serializable
    data object Calendar : Route

    @Serializable
    data object Library : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data class ChapterList(val courseId: String) : Route

    @Serializable
    data class DeadlineList(val courseId: String) : Route

    @Serializable
    data class DefinitionList(val chapterId: String) : Route

    @Serializable
    data class DefinitionCreation(val chapterId: String) : Route

    // startEditing opens the definition directly in edit mode
    @Serializable
    data class DefinitionDetail(val definitionId: String, val startEditing: Boolean = false) : Route

    @Serializable
    data class Exercise(val definitionId: String) : Route
}
