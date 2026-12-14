package com.mpaitier.parcoeur.features.backup.domain.usecases

import com.mpaitier.parcoeur.features.account.domain.repositories.ProfileRepository
import com.mpaitier.parcoeur.features.backup.domain.entities.AccountBackup
import com.mpaitier.parcoeur.features.chapter.domain.repositories.ChapterRepository
import com.mpaitier.parcoeur.features.course.domain.repositories.CourseRepository
import com.mpaitier.parcoeur.features.deadline.domain.repositories.DeadlineRepository
import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import com.mpaitier.parcoeur.features.flashcard.domain.repositories.FlashcardRepository
import com.mpaitier.parcoeur.features.year.domain.repositories.YearRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// Reads every piece of data of the user once. dataLoaded becomes true once
// the data was received from the cache or the server: an export started right
// after the sign in must not save empty lists.
class BuildBackupUseCase(
    private val dataLoaded: Flow<Boolean>,
    private val years: YearRepository,
    private val courses: CourseRepository,
    private val chapters: ChapterRepository,
    private val definitions: DefinitionRepository,
    private val flashcards: FlashcardRepository,
    private val deadlines: DeadlineRepository,
    private val profile: ProfileRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(): AccountBackup {
        dataLoaded.first { it }
        val userProfile = profile.profile.first()
        return AccountBackup(
            exportedAt = clock(),
            username = userProfile.username,
            school = userProfile.school,
            promo = userProfile.promo,
            years = years.getYears().first(),
            courses = courses.getCourses().first(),
            chapters = chapters.getAllChapters().first(),
            definitions = definitions.getAllDefinitions().first(),
            flashcards = flashcards.getAllFlashcards().first(),
            deadlines = deadlines.getAllDeadlines().first()
        )
    }
}
