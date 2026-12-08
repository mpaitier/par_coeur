package com.mpaitier.parcoeur.features.library.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.usecases.AddDefinitionUseCase
import com.mpaitier.parcoeur.features.library.domain.repositories.LibraryRepository
import kotlin.coroutines.cancellation.CancellationException

// Copies a shared definition into one of the chapters of the user.
// Returns the id of the new definition.
class CopyDefinitionUseCase(
    private val libraryRepository: LibraryRepository,
    private val addDefinition: AddDefinitionUseCase
) {
    suspend operator fun invoke(definitionId: String, targetChapterId: String): Result<String> {
        val source = libraryRepository.getDefinition(definitionId).getOrElse { return Result.failure(it) }
        return try {
            Result.success(addDefinition(targetChapterId, source.term, source.content, sourceId = source.id))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
