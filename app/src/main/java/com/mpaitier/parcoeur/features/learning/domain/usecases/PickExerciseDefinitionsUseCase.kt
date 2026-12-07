package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseFilter
import kotlin.random.Random

// Draws the definitions of a series of exercises among those the filter keeps:
// one at random, or all of them in a random order. Each one is then practiced
// at its own next step.
class PickExerciseDefinitionsUseCase(private val random: Random = Random.Default) {
    fun one(definitions: List<Definition>, filter: ExerciseFilter): List<String> =
        listOfNotNull(kept(definitions, filter).randomOrNull(random)?.id)

    fun all(definitions: List<Definition>, filter: ExerciseFilter): List<String> =
        kept(definitions, filter).shuffled(random).map { it.id }

    fun count(definitions: List<Definition>, filter: ExerciseFilter): Int = kept(definitions, filter).size

    private fun kept(definitions: List<Definition>, filter: ExerciseFilter): List<Definition> {
        val levels = filter.from.ordinal..filter.to.ordinal
        val chapterIds = filter.chapterIds
        return definitions.filter { it.level.ordinal in levels && (chapterIds == null || it.chapterId in chapterIds) }
    }
}
