package com.mpaitier.parcoeur.navigation

import kotlinx.serialization.Serializable

// Type-safe routes (Navigation Compose 2.8+).
// A route only carries ids: each ViewModel loads its own data.
sealed interface Route {
    @Serializable
    data object SignIn : Route

    @Serializable
    data object SignUp : Route

    // Terms of use to accept, before the profile step and the app
    @Serializable
    data object TermsAcceptance : Route

    // Optional school and class year, right after an account is created
    @Serializable
    data object ProfileSetup : Route

    // Home: the years of study
    @Serializable
    data object YearList : Route

    // Courses of one period of a year; an empty yearId lists the courses without a year
    @Serializable
    data class CourseList(val yearId: String, val period: Int) : Route

    @Serializable
    data object Calendar : Route

    @Serializable
    data object Library : Route

    // What one user shares, reached from the library
    @Serializable
    data class Author(val ownerId: String) : Route

    // openNews: straight on the "Nouveautés" tab
    @Serializable
    data class Settings(val openNews: Boolean = false) : Route

    // Terms of use already accepted, opened from the settings
    @Serializable
    data object Terms : Route

    @Serializable
    data class ChapterList(val courseId: String) : Route

    @Serializable
    data class DeadlineList(val courseId: String) : Route

    @Serializable
    data class DefinitionList(val chapterId: String) : Route

    @Serializable
    data class DefinitionCreation(val chapterId: String) : Route

    // A list of definitions or flashcards pasted or read from a file, added to the chapter
    @Serializable
    data class TermImport(val chapterId: String, val flashcards: Boolean = false) : Route

    // startEditing opens the definition directly in edit mode
    @Serializable
    data class DefinitionDetail(val definitionId: String, val startEditing: Boolean = false) : Route

    // An empty flashcardId creates a new flashcard in the chapter, otherwise edits it
    @Serializable
    data class FlashcardEditor(val chapterId: String, val flashcardId: String = "") : Route

    // A flashcard in full screen
    @Serializable
    data class FlashcardDetail(val flashcardId: String) : Route

    // A series of flashcards to answer: the first one, then the queued ones in order
    @Serializable
    data class FlashcardTraining(val flashcardId: String, val queue: String = "") : Route {
        val flashcardIds: List<String>
            get() = listOf(flashcardId) + queue.split(QUEUE_SEPARATOR).filter { it.isNotBlank() }

        companion object {
            private const val QUEUE_SEPARATOR = ","

            fun series(flashcardIds: List<String>): FlashcardTraining =
                FlashcardTraining(flashcardIds.first(), flashcardIds.drop(1).joinToString(QUEUE_SEPARATOR))
        }
    }

    @Serializable
    data class Exercise(val definitionId: String, val queue: String = "") : Route {
        // Definitions to practice after this one, in order
        val queuedIds: List<String> get() = queue.split(QUEUE_SEPARATOR).filter { it.isNotBlank() }

        companion object {
            private const val QUEUE_SEPARATOR = ","

            // A series of exercises: the first definition, then the others one after the other
            fun series(definitionIds: List<String>): Exercise =
                Exercise(definitionIds.first(), definitionIds.drop(1).joinToString(QUEUE_SEPARATOR))
        }
    }
}
