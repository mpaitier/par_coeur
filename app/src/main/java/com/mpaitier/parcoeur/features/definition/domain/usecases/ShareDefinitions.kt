package com.mpaitier.parcoeur.features.definition.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.repositories.DefinitionRepository
import kotlinx.coroutines.flow.first

// After a change of a chapter, updates whether each of its definitions is
// really in the library: the chapter is shared and the definition is public
suspend fun DefinitionRepository.shareDefinitions(chapterId: String, chapterShared: Boolean) {
    getDefinitions(chapterId).first().forEach { definition ->
        val shared = chapterShared && definition.isPublic
        if (shared != definition.isShared) setVisibility(definition.id, definition.isPublic, shared)
    }
}
