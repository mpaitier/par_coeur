package com.mpaitier.parcoeur.features.image.data.sync

import android.util.Log
import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.flashcard.domain.entities.Flashcard
import com.mpaitier.parcoeur.features.image.domain.usecases.CleanUpImagesUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

private const val TAG = "ImageCleanup"

// Leaves time to the first changes made after the launch (a save that sends an image)
private const val START_DELAY_MS = 30_000L

// Listing the files counts like an upload in the free quota of Storage: once a
// week is enough
private const val INTERVAL_MS = 7L * 24 * 60 * 60 * 1000

// Once a week for each signed-in user, a moment after a launch, deletes the
// files in Storage that no definition or flashcard uses any more. Offline, it
// fails and waits for the next launch.
class ImageCleanup(
    private val userId: Flow<String?>,
    // true once the definitions and flashcards of the user are received:
    // before that, every file would look unused
    private val dataLoaded: Flow<Boolean>,
    private val definitions: Flow<List<Definition>>,
    private val flashcards: Flow<List<Flashcard>>,
    private val cleanUp: CleanUpImagesUseCase,
    private val dates: ImageCleanupDates,
    private val clock: () -> Long = System::currentTimeMillis
) {
    // Runs as long as the app process lives
    suspend fun run() {
        userId.collectLatest { id ->
            if (id == null || !isDue(id)) return@collectLatest
            delay(START_DELAY_MS)
            dataLoaded.first { it }
            val used = definitions.first().flatMap { it.images } + flashcards.first().flatMap { it.images }
            try {
                cleanUp(used)
                dates.set(id, clock())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cleaning up the images failed", e)
            }
        }
    }

    // A date in the future (the clock of the phone was set back) does not count
    private fun isDue(userId: String): Boolean = clock() - dates.get(userId) !in 0 until INTERVAL_MS
}
