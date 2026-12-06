package com.mpaitier.parcoeur.features.learning.domain.usecases

import com.mpaitier.parcoeur.features.learning.domain.entities.DiffKind
import com.mpaitier.parcoeur.features.learning.domain.entities.DiffSegment

// Character by character comparison of the expected text and the written one,
// based on their longest common subsequence. Consecutive characters of the same kind
// are grouped in one segment.
fun diffCharacters(expected: String, written: String): List<DiffSegment> {
    val rows = expected.length
    val columns = written.length
    // common[i][j]: length of the longest common subsequence of expected[i:] and written[j:]
    val common = Array(rows + 1) { IntArray(columns + 1) }
    for (i in rows - 1 downTo 0) {
        for (j in columns - 1 downTo 0) {
            common[i][j] = if (expected[i] == written[j]) {
                common[i + 1][j + 1] + 1
            } else {
                maxOf(common[i + 1][j], common[i][j + 1])
            }
        }
    }

    val segments = mutableListOf<DiffSegment>()
    fun append(kind: DiffKind, char: Char) {
        val last = segments.lastOrNull()
        if (last != null && last.kind == kind) {
            segments[segments.lastIndex] = last.copy(text = last.text + char)
        } else {
            segments += DiffSegment(text = char.toString(), kind = kind)
        }
    }

    var i = 0
    var j = 0
    while (i < rows || j < columns) {
        when {
            i < rows && j < columns && expected[i] == written[j] -> {
                append(DiffKind.SAME, expected[i])
                i++
                j++
            }

            j < columns && (i == rows || common[i][j + 1] >= common[i + 1][j]) -> {
                append(DiffKind.EXTRA, written[j])
                j++
            }

            else -> {
                append(DiffKind.MISSING, expected[i])
                i++
            }
        }
    }
    return segments
}
