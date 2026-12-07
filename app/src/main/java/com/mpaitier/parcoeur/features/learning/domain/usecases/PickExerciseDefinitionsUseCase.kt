package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.definition.domain.entities.Definition
import com.mpaitier.parcoeur.features.learning.domain.entities.LearningLevel
import kotlin.random.Random

// Draws the definitions of a series of exercises among those whose level is
// between from and to: one at random, or all of them in a random order.
// Each one is then practiced at its own next step.
class PickExerciseDefinitionsUseCase(private val random: Random = Random.Default) {
    fun one(definitions: List<Definition>, from: LearningLevel, to: LearningLevel): List<String> =
        listOfNotNull(inRange(definitions, from, to).randomOrNull(random)?.id)

    fun all(definitions: List<Definition>, from: LearningLevel, to: LearningLevel): List<String> =
        inRange(definitions, from, to).shuffled(random).map { it.id }

    fun count(definitions: List<Definition>, from: LearningLevel, to: LearningLevel): Int =
        inRange(definitions, from, to).size

    private fun inRange(definitions: List<Definition>, from: LearningLevel, to: LearningLevel) =
        definitions.filter { it.level.ordinal in from.ordinal..to.ordinal }
}
