package com.mpaitier.parcoeur.features.feedback.domain.usecases

import com.mpaitier.parcoeur.core.storage.InMemoryListStore
import com.mpaitier.parcoeur.features.feedback.data.models.FeedbackModel
import com.mpaitier.parcoeur.features.feedback.data.repositories.FeedbackRepositoryImpl
import com.mpaitier.parcoeur.features.feedback.domain.entities.DeviceInfo
import com.mpaitier.parcoeur.features.feedback.domain.entities.FeedbackType
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_LENGTH
import com.mpaitier.parcoeur.features.feedback.domain.entities.MAX_FEEDBACK_SUBJECT_LENGTH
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
        val message = "  L'app plante en ouvrant un chapitre  "
        val sent = send(FeedbackType.BUG, "  Plantage  ", message, " moi@example.com ")

        assertTrue(sent)

        val saved = store.items.first().single()
        assertEquals("BUG", saved.type)
        assertEquals("Plantage", saved.subject)
        assertEquals("L'app plante en ouvrant un chapitre", saved.message)
        assertEquals("moi@example.com", saved.contactEmail)
        assertEquals("0.3.0-beta.1", saved.appVersion)
        assertEquals("16 (API 36)", saved.androidVersion)
        assertEquals("Google Pixel 9", saved.device)
        assertEquals(42L, saved.createdAt)
    }

    @Test
    fun `without consent the address is not kept`() = runTest {
        send(FeedbackType.IDEA, "Thème", "Un mode sombre plus contrasté", null)

        assertEquals("", store.items.first().single().contactEmail)
    }

    @Test
    fun `an empty subject or message is refused and long ones are cut`() = runTest {
        assertFalse(send(FeedbackType.BUG, "Plantage", "   ", null))
        assertFalse(send(FeedbackType.BUG, "   ", "L'app plante", null))
        assertTrue(store.items.first().isEmpty())

        send(FeedbackType.BUG, "s".repeat(MAX_FEEDBACK_SUBJECT_LENGTH + 10), "a".repeat(MAX_FEEDBACK_LENGTH + 10), null)
        val saved = store.items.first().single()
        assertEquals(MAX_FEEDBACK_SUBJECT_LENGTH, saved.subject.length)
        assertEquals(MAX_FEEDBACK_LENGTH, saved.message.length)
    }
}
