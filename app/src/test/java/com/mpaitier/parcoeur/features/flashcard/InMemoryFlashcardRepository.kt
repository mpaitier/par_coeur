package com.mpaitier.parcoeur.features.flashcard

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.flashcard.data.datasources.FlashcardWithProgressDataSource
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardRepositoryImpl

// The real repository on lists kept in memory. clock gives the creation dates.
fun inMemoryFlashcardRepository(clock: () -> Long = { 0L }): FlashcardRepositoryImpl =
    FlashcardRepositoryImpl(FlashcardWithProgressDataSource(InMemoryListStore(), InMemoryListStore()), clock)
