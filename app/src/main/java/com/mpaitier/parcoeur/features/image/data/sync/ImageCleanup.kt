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

// Once per launch and per signed-in user, deletes the files in Storage that
// no definition or flashcard uses any more. Offline, it fails and waits for
// the next launch.
class ImageCleanup(
    private val userId: Flow<String?>,
    // true once the definitions and flashcards of the user are received:
    // before that, every file would look unused
    private val dataLoaded: Flow<Boolean>,
    private val definitions: Flow<List<Definition>>,
    private val flashcards: Flow<List<Flashcard>>,
    private val cleanUp: CleanUpImagesUseCase
) {
    // Runs as long as the app process lives
    suspend fun run() {
        userId.collectLatest { id ->
            if (id == null) return@collectLatest
            delay(START_DELAY_MS)
            dataLoaded.first { it }
            val used = definitions.first().flatMap { it.images } + flashcards.first().flatMap { it.images }
            try {
                cleanUp(used)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Cleaning up the images failed", e)
            }
        }
    }
}
