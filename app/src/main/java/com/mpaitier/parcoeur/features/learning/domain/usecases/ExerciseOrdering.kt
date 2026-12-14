package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.learning.domain.entities.ExerciseOrder
import java.text.Collator
import java.util.Locale
import kotlin.random.Random

// Puts the items of a series in the chosen order. label is what the
// alphabetical order reads (term of a definition, question of a flashcard),
// compared the French way (accents and case do not matter). Ties are broken by
// the other key, so the creation order of the items created before the time
// was recorded (all at 0) is alphabetical.
fun <T> List<T>.inExerciseOrder(
    order: ExerciseOrder,
    random: Random,
    createdAt: (T) -> Long,
    label: (T) -> String
): List<T> {
    val byLabel: Comparator<T> = compareBy(Collator.getInstance(Locale.FRENCH)) { label(it) }
    val byCreation: Comparator<T> = compareBy { createdAt(it) }
    return when (order) {
        ExerciseOrder.RANDOM -> shuffled(random)
        ExerciseOrder.CREATION -> sortedWith(byCreation.then(byLabel))
        ExerciseOrder.ALPHABETICAL -> sortedWith(byLabel.then(byCreation))
    }
}
