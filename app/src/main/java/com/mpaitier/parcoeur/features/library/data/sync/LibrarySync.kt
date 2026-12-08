package com.mpaitier.parcoeur.features.library.data.sync

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.account.domain.entities.Profile
import com.mpaitier.parcoeur.features.chapter.domain.entities.Chapter
import com.mpaitier.parcoeur.features.course.domain.entities.Course
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.library.data.mappers.toModel
import com.mpaitier.parcoeur.features.library.data.models.LibraryEntryModel
import com.mpaitier.parcoeur.features.library.domain.usecases.BuildLibraryEntriesUseCase
import com.mpaitier.parcoeur.features.year.domain.entities.StudyYear
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged

// Waits a little after a change: renaming a course changes many entries at once
private const val SYNC_DELAY_MS = 1_500L

private data class UserData(
    val courses: List<Course>,
    val chapters: List<Chapter>,
    val definitions: List<Definition>,
    val years: List<StudyYear>,
    val flashcards: List<Flashcard>,
    val profile: Profile
)

// Keeps the library entries of the user in step with their data: every
// change of a course, chapter, definition, flashcard, year or of the profile rebuilds the
// entries, and the store writes only those that changed.
class LibrarySync(
    // true once every collection read below has been received from Firestore:
    // before that, a missing chapter would delete its entry by mistake
    private val dataLoaded: Flow<Boolean>,
    private val courses: Flow<List<Course>>,
    private val chapters: Flow<List<Chapter>>,
    private val definitions: Flow<List<Definition>>,
    private val years: Flow<List<StudyYear>>,
    private val flashcards: Flow<List<Flashcard>>,
    private val profile: Flow<Profile>,
    private val library: ListStore<LibraryEntryModel>,
    private val buildEntries: BuildLibraryEntriesUseCase = BuildLibraryEntriesUseCase()
) {
    // Runs as long as the app process lives
    @OptIn(FlowPreview::class)
    suspend fun run() {
        // combine takes at most 5 typed flows: the content is gathered first
        val content = combine(courses, chapters, definitions, years, flashcards) {
                courseList,
                chapterList,
                definitionList,
                yearList,
                flashcardList
            ->
            UserData(courseList, chapterList, definitionList, yearList, flashcardList, Profile())
        }
        combine(dataLoaded, content, profile) { loaded, data, userProfile ->
            data.copy(profile = userProfile).takeIf { loaded }
        }
            .debounce(SYNC_DELAY_MS)
            .distinctUntilChanged()
            .collect { data ->
                if (data != null) {
                    val entries = buildEntries(
                        courses = data.courses,
                        chapters = data.chapters,
                        definitions = data.definitions,
                        profile = data.profile,
                        years = data.years,
                        flashcards = data.flashcards
                    )
                    library.update { entries.map { it.toModel() } }
                }
            }
    }
}
