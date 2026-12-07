package com.mpaitier.parcoeur.features.library.domain.usecases

import java.text.Normalizer
import java.util.Locale

// Firestore cannot search inside a text. Each entry stores its words and their
// beginnings instead ("mitose" gives "mi", "mit", "mito"...), so a search for
// the start of a word is an exact match on one keyword.
private const val MIN_WORD_LENGTH = 2
private const val MAX_PREFIX_LENGTH = 20
private const val MAX_KEYWORDS = 400

private val separators = Regex("[^\\p{L}\\p{Nd}]+")
private val accents = Regex("\\p{Mn}+")

// Lower case, without accents: "Écologie" and "ecologie" are the same word
private fun normalize(text: String): String =
    Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(accents, "")

// Words of a search, as they are compared to the keywords
fun searchTokens(text: String): List<String> = normalize(text)
    .split(separators)
    .filter { it.length >= MIN_WORD_LENGTH }
    .map { it.take(MAX_PREFIX_LENGTH) }
    .distinct()

fun libraryKeywords(texts: List<String>): List<String> = texts
    .flatMap { searchTokens(it) }
    .flatMap { word -> (MIN_WORD_LENGTH..word.length).map { word.take(it) } }
    .distinct()
    .sorted()
    .take(MAX_KEYWORDS)
