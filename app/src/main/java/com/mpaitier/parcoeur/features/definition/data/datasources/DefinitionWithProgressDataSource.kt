package com.mpaitier.parcoeur.features.definition.data.datasources

import com.mpaitier.parcoeur.core.storage.ListStore
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionModel
import com.mpaitier.parcoeur.features.definition.data.models.DefinitionTextModel
import com.mpaitier.parcoeur.features.definition.data.models.ProgressModel
import com.mpaitier.parcoeur.features.image.data.models.ImageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

// Definitions stored in two lists: the text, which can be shared, and the
// progress of the user. Put back together here, so the repository and the
// domain still see one DefinitionModel with its level.
class DefinitionWithProgressDataSource(
    private val texts: ListStore<DefinitionTextModel>,
    private val progress: ListStore<ProgressModel>
) : DefinitionDataSource {

    override fun observeAllDefinitions(): Flow<List<DefinitionModel>> =
        combine(texts.items, progress.items) { textList, progressList ->
            val progressById = progressList.associateBy { it.definitionId }
            textList.map { it.withProgress(progressById[it.id]) }
        }

    override fun observeDefinitions(chapterId: String): Flow<List<DefinitionModel>> =
        observeAllDefinitions().map { list -> list.filter { it.chapterId == chapterId } }

    override fun observeDefinition(id: String): Flow<DefinitionModel?> =
        observeAllDefinitions().map { list -> list.firstOrNull { it.id == id } }

    override suspend fun insert(definition: DefinitionModel) {
        texts.update { it + definition.toText() }
        val initialProgress = ProgressModel(definition.id, definition.level, definition.practiceDates)
        if (initialProgress != ProgressModel(definition.id)) {
            progress.update { list -> list.filterNot { it.definitionId == definition.id } + initialProgress }
        }
    }

    override suspend fun updateText(id: String, term: String, content: String, images: List<ImageModel>?) {
        texts.update { list ->
            list.map {
                if (it.id == id) it.copy(term = term, content = content, images = images ?: it.images) else it
            }
        }
    }

    override suspend fun updateVisibility(id: String, isPublic: Boolean, visibility: String) {
        texts.update { list ->
            list.map { if (it.id == id) it.copy(isPublic = isPublic, visibility = visibility) else it }
        }
    }

    override suspend fun updateLevel(id: String, level: String) {
        updateProgress(id) { it.copy(level = level) }
    }

    override suspend fun recordExercise(id: String, level: String, practicedAt: Long) {
        updateProgress(id) { it.copy(level = level, practiceDates = it.practiceDates + practicedAt) }
    }

    // A definition without progress is not started: removing the progress is enough
    override suspend fun resetProgress(ids: Set<String>) {
        progress.update { list -> list.filterNot { it.definitionId in ids } }
    }

    override suspend fun delete(id: String) {
        texts.update { list -> list.filterNot { it.id == id } }
        progress.update { list -> list.filterNot { it.definitionId == id } }
    }

    // Creates the progress on its first change
    private fun updateProgress(id: String, transform: (ProgressModel) -> ProgressModel) {
        progress.update { list ->
            val current = list.firstOrNull { it.definitionId == id } ?: ProgressModel(id)
            list.filterNot { it.definitionId == id } + transform(current)
        }
    }
}

private fun DefinitionTextModel.withProgress(progress: ProgressModel?) = DefinitionModel(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    level = progress?.level ?: ProgressModel.NOT_STARTED,
    practiceDates = progress?.practiceDates.orEmpty(),
    isPublic = isPublic,
    visibility = visibility,
    sourceId = sourceId,
    images = images,
    createdAt = createdAt
)

private fun DefinitionModel.toText() = DefinitionTextModel(
    id = id,
    chapterId = chapterId,
    term = term,
    content = content,
    isPublic = isPublic,
    visibility = visibility,
    sourceId = sourceId,
    images = images,
    createdAt = createdAt
)
