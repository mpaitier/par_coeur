package com.mpaitier.parcoeur.features.learning.domain.usecases

import java.text.Normalizer

// Words made of letters (and digits or hyphens inside), everything else is a separator.
// "l’énergie" gives "l", "’", "énergie": the elided article is a word of its own.
private val tokenRegex = Regex("""\p{L}[\p{L}\p{N}-]*|[^\p{L}]+""")
private val diacriticsRegex = Regex("""\p{Mn}+""")

private const val MIN_IMPORTANT_WORD_LENGTH = 3

// Common French words that are never hidden: hiding them teaches nothing
private val commonWords = setOf(
    "le", "la", "les", "un", "une", "des", "du", "de", "au", "aux", "et", "ou", "mais", "donc", "or", "ni",
    "car", "que", "qui", "quoi", "dont", "ce", "cet", "cette", "ces", "se", "sa", "son", "ses", "leur",
    "leurs", "mon", "ma", "mes", "ton", "ta", "tes", "notre", "nos", "votre", "vos", "il", "elle", "ils",
    "elles", "on", "je", "tu", "nous", "vous", "me", "te", "lui", "en", "ne", "pas", "plus", "par", "pour",
    "sur", "sous", "dans", "avec", "sans", "entre", "vers", "chez", "est", "sont", "etre", "ete", "avoir",
    "ont", "fait", "faire", "comme", "si", "tout", "tous", "toute", "toutes", "tres", "peu", "aussi",
    "meme", "autre", "autres", "afin", "ainsi", "alors", "cela", "ceci", "celui", "celle", "ceux",
    "celles", "lors", "des", "selon", "chaque", "plusieurs", "certains", "certaines", "quelque",
    "quelques", "ou", "a", "y"
)

// One piece of text: a word or the separator between two words
data class TextToken(val text: String, val isWord: Boolean)

fun tokenize(text: String): List<TextToken> = tokenRegex.findAll(text).map { match ->
    TextToken(text = match.value, isWord = match.value.first().isLetter())
}.toList()

// Lower case without accents, to compare answers leniently
fun normalizeWord(word: String): String =
    Normalizer.normalize(word.trim().lowercase(), Normalizer.Form.NFD).replace(diacriticsRegex, "")

// A word worth learning: long enough and not a common word
fun isImportantWord(word: String): Boolean =
    word.length >= MIN_IMPORTANT_WORD_LENGTH && normalizeWord(word) !in commonWords

// Case and accents are not checked: "Energie" is accepted for "énergie"
fun isCorrectAnswer(expected: String, given: String): Boolean = normalizeWord(expected) == normalizeWord(given)
