package com.mpaitier.parcoeur.features.library.presentation.viewmodels

import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.utils.stateInViewModel
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.chapter.domain.usecases.AddChapterUseCase
import com.mpaitier.parcoeur.features.chapter.domain.usecases.GetAllChaptersUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.AddRecentColorUseCase
import com.mpaitier.parcoeur.features.color.domain.usecases.GetRecentColorsUseCase
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.course.domain.usecases.GetCoursesUseCase
import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.flashcard.domain.usecases.AddFlashcardUseCase
import com.mpaitier.parcoeur.features.image.domain.usecases.CopyImagesUseCase
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryEntry
import com.mpaitier.parcoeur.features.library.domain.entities.LibraryItemType
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyChapterUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyCourseUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyDefinitionUseCase
import com.mpaitier.parcoeur.features.library.domain.usecases.CopyFlashcardUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import com.mpaitier.parcoeur.features.year.domain.entities.YearPlace
import com.mpaitier.parcoeur.features.year.domain.usecases.AddYearUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.GetYearsUseCase
import com.mpaitier.parcoeur.features.year.domain.usecases.MatchYearPlaceUseCase
import com.mpaitier.parcoeur.features.year.presentation.components.YearDraft
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// A course of the user and its chapters, to choose where a copy goes
data class CopyTarget(val course: Course, val chapters: List<Chapter>)

// Where a copy goes: a year and a period for a course, a course for a
// chapter, a chapter for a definition or a flashcard
sealed interface CopyDestination {
    data class Place(val place: YearPlace) : CopyDestination

    data class IntoCourse(val course: Course) : CopyDestination

    data class IntoChapter(val chapter: Chapter) : CopyDestination
}

// Name of the course or chapter receiving the copy, empty for a whole course
val CopyDestination.targetName: String
    get() = when (this) {
        is CopyDestination.Place -> ""
        is CopyDestination.IntoCourse -> course.name
        is CopyDestination.IntoChapter -> chapter.title
    }

// What the library and the author pages need to copy a shared item: the
// courses, chapters and years where it can go, and the copy itself. Lives in
// the scope of the ViewModel that creates it.
class LibraryCopier(
    private val scope: CoroutineScope,
    getCoursesUseCase: GetCoursesUseCase,
    getAllChaptersUseCase: GetAllChaptersUseCase,
    getYearsUseCase: GetYearsUseCase,
    getRecentColorsUseCase: GetRecentColorsUseCase,
    private val matchYearPlaceUseCase: MatchYearPlaceUseCase,
    private val addYearUseCase: AddYearUseCase,
    private val addRecentColorUseCase: AddRecentColorUseCase,
    private val copyCourseUseCase: CopyCourseUseCase,
    private val copyChapterUseCase: CopyChapterUseCase,
    private val copyDefinitionUseCase: CopyDefinitionUseCase,
    private val copyFlashcardUseCase: CopyFlashcardUseCase
) {
    // Courses of the user, each with its chapters sorted by position
    val copyTargets: StateFlow<List<CopyTarget>> =
        combine(getCoursesUseCase(), getAllChaptersUseCase()) { courses, chapters ->
            val chaptersByCourse = chapters.groupBy { it.courseId }
            courses.map { course -> CopyTarget(course, chaptersByCourse[course.id].orEmpty().sortedBy { it.position }) }
        }.stateInViewModel(scope, emptyList())

    // Years of the user, where a copied course can go
    val years: StateFlow<List<StudyYear>> = getYearsUseCase().stateInViewModel(scope, emptyList())

    val recentColors: StateFlow<List<Int>> = getRecentColorsUseCase().stateInViewModel(scope, emptyList())

    // The year and period offered first for a copied course: those of the author, among the user's years
    fun suggestedPlace(entry: LibraryEntry): YearPlace =
        matchYearPlaceUseCase(years.value, entry.level, entry.naming, entry.periodType, entry.period)

    // A year created from the copy dialog, selected there once saved
    fun addYear(draft: YearDraft, onCreated: (StudyYear) -> Unit) {
        scope.launch {
            onCreated(addYearUseCase(draft.level, draft.naming, draft.color, draft.periodType))
            addRecentColorUseCase(draft.color)
        }
    }

    // Copies the item under name (its original name when blank). Returns the id of the copy.
    suspend fun copy(entry: LibraryEntry, destination: CopyDestination, name: String): Result<String> =
        when (destination) {
            is CopyDestination.Place -> copyCourseUseCase(entry.itemId, destination.place, name)

            is CopyDestination.IntoCourse -> copyChapterUseCase(entry.itemId, destination.course.id, name)

            is CopyDestination.IntoChapter -> when (entry.type) {
                LibraryItemType.DEFINITION -> copyDefinitionUseCase(entry.itemId, destination.chapter.id, name)

                LibraryItemType.FLASHCARD -> copyFlashcardUseCase(entry.itemId, destination.chapter.id, name)

                LibraryItemType.COURSE, LibraryItemType.CHAPTER ->
                    Result.failure(IllegalArgumentException("A ${entry.type} does not go into a chapter"))
            }
        }

    companion object {
        fun create(scope: CoroutineScope): LibraryCopier {
            val library = AppContainer.libraryRepository
            val addChapter = AddChapterUseCase(AppContainer.chapterRepository, AppContainer.courseRepository)
            val addDefinition = AddDefinitionUseCase(AppContainer.definitionRepository, AppContainer.chapterRepository)
            val addFlashcard = AddFlashcardUseCase(AppContainer.flashcardRepository, AppContainer.chapterRepository)
            val copyImages = CopyImagesUseCase(AppContainer.imageRepository, AppContainer.observeImageQuotaUseCase())
            return LibraryCopier(
                scope = scope,
                getCoursesUseCase = GetCoursesUseCase(AppContainer.courseRepository),
                getAllChaptersUseCase = GetAllChaptersUseCase(AppContainer.chapterRepository),
                getYearsUseCase = GetYearsUseCase(AppContainer.yearRepository),
                getRecentColorsUseCase = GetRecentColorsUseCase(AppContainer.recentColorRepository),
                matchYearPlaceUseCase = MatchYearPlaceUseCase(),
                addYearUseCase = AddYearUseCase(AppContainer.yearRepository),
                addRecentColorUseCase = AddRecentColorUseCase(AppContainer.recentColorRepository),
                copyCourseUseCase = CopyCourseUseCase(
                    library,
                    AppContainer.courseRepository,
                    AppContainer.chapterRepository,
                    AppContainer.definitionRepository,
                    AppContainer.flashcardRepository,
                    copyImages
                ),
                copyChapterUseCase = CopyChapterUseCase(library, addChapter, addDefinition, addFlashcard, copyImages),
                copyDefinitionUseCase = CopyDefinitionUseCase(library, addDefinition, copyImages),
                copyFlashcardUseCase = CopyFlashcardUseCase(library, addFlashcard, copyImages)
            )
        }
    }
}
