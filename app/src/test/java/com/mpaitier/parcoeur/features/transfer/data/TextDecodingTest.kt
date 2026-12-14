package com.mpaitier.parcoeur.features.transfer.data

import com.mpaitier.parcoeur.features.transfer.data.repositories.decodeText
import org.junit.Assert.assertEquals
import org.junit.Test

class TextDecodingTest {
    @Test
    fun `utf-8 is read as is`() {
        assertEquals("Méiose;deux", decodeText("Méiose;deux".toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun `utf-16 is read when the file starts with its byte order mark`() {
        val bytes = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + "Méiose\tdeux".toByteArray(Charsets.UTF_16LE)

        assertEquals("Méiose\tdeux", decodeText(bytes))
    }

    @Test
    fun `an old csv of Excel falls back to windows-1252`() {
        val bytes = "Méiose;deux".toByteArray(charset("windows-1252"))

        assertEquals("Méiose;deux", decodeText(bytes))
    }
}
