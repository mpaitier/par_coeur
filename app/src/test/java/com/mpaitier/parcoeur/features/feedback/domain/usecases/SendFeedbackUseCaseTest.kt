package com.mpaitier.parcoeur.features.feedback.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.feedback.data.models.FeedbackModel
import com.mpaitier.parcoeur.features.feedback.data.repositories.FeedbackRepositoryImpl
import com.mpaitier.parcoeur.features.feedback.domain.entities.DeviceInfo
import com.mpaitier.parcoeur.features.feedback.domain.entities.FeedbackType
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_LENGTH
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SendFeedbackUseCaseTest {
    private val store = InMemoryListStore<FeedbackModel>()
    private val send = SendFeedbackUseCase(
        FeedbackRepositoryImpl(store),
        DeviceInfo(appVersion = "0.3.0-beta.1", androidVersion = "16 (API 36)", device = "Google Pixel 9"),
        clock = { 42L }
    )

    @Test
    fun `a feedback carries the versions and the contact address when given`() = runTest {
        assertTrue(send(FeedbackType.BUG, "  L'app plante en ouvrant un chapitre  ", " moi@example.com "))

        val saved = store.items.first().single()
        assertEquals("BUG", saved.type)
        assertEquals("L'app plante en ouvrant un chapitre", saved.message)
        assertEquals("moi@example.com", saved.contactEmail)
        assertEquals("0.3.0-beta.1", saved.appVersion)
        assertEquals("16 (API 36)", saved.androidVersion)
        assertEquals("Google Pixel 9", saved.device)
        assertEquals(42L, saved.createdAt)
    }

    @Test
    fun `without consent the address is not kept`() = runTest {
        send(FeedbackType.IDEA, "Un mode sombre plus contrasté", null)

        assertEquals("", store.items.first().single().contactEmail)
    }

    @Test
    fun `an empty message is refused and a long one is cut`() = runTest {
        assertFalse(send(FeedbackType.BUG, "   ", null))
        assertTrue(store.items.first().isEmpty())

        send(FeedbackType.BUG, "a".repeat(MAX_FEEDBACK_LENGTH + 10), null)
        assertEquals(MAX_FEEDBACK_LENGTH, store.items.first().single().message.length)
    }
}
