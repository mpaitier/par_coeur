package com.mpaitier.parcoeur.features.flashcard

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.flashcard.data.datasources.FlashcardWithProgressDataSource
import com.mpaitier.parcoeur.features.flashcard.data.repositories.FlashcardRepositoryImpl

// The real repository on lists kept in memory
fun inMemoryFlashcardRepository(): FlashcardRepositoryImpl =
    FlashcardRepositoryImpl(FlashcardWithProgressDataSource(InMemoryListStore(), InMemoryListStore()))
