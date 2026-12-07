package com.mpaitier.parcoeur.features.auth.data.mappers

import com.mpaitier.parcoeur.features.auth.data.models.UserModel
import com.mpaitier.parcoeur.features.auth.domain.entities.AuthProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserMapperTest {
    private fun model(vararg providerIds: String) =
        UserModel(id = "id", email = "me@example.com", isEmailVerified = true, providerIds = providerIds.toList())

    @Test
    fun `known providers are kept and the others ignored`() {
        val user = model("firebase", "google.com", "password", "github.com").toEntity()

        assertEquals(setOf(AuthProvider.GOOGLE, AuthProvider.PASSWORD), user.providers)
    }

    @Test
    fun `an account created with Google has no password`() {
        assertFalse(model("firebase", "google.com").toEntity().hasPassword)
        assertTrue(model("firebase", "password").toEntity().hasPassword)
    }
}
