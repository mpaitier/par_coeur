package com.mpaitier.parcoeur.features.transfer.domain.usecases

import com.mpaitier.parcoeur.features.transfer.domain.entities.CustomSeparators
import com.mpaitier.parcoeur.features.transfer.domain.entities.ExportFormat
import com.mpaitier.parcoeur.features.transfer.domain.entities.ParsedTerm
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkipReason
import com.mpaitier.parcoeur.features.transfer.domain.entities.SkippedLine
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermEntry
import com.mpaitier.parcoeur.features.transfer.domain.entities.TermSeparator
import org.junit.Assert.assertEquals
import org.junit.Test

class ParseTermListUseCaseTest {
    private val parse = ParseTermListUseCase()

    private fun entries(
        text: String,
        separator: TermSeparator? = null,
        join: Boolean = false,
        custom: CustomSeparators? = null
    ): List<TermEntry> = parse(text, separator, join, custom).terms.map { it.entry }

    @Test
    fun `one term per line, cut at the first separator only`() {
        val result = parse("Mitose : division cellulaire\nMéiose : deux divisions : les gamètes\n")

        assertEquals(TermSeparator.COLON, result.separator)
        assertEquals(
            listOf(
                ParsedTerm(1, TermEntry("Mitose", "division cellulaire")),
                ParsedTerm(2, TermEntry("Méiose", "deux divisions : les gamètes"))
            ),
            result.terms
        )
    }

    @Test
    fun `the separator found on most lines wins, tab first`() {
        assertEquals(TermSeparator.TAB, parse("a\tb : c\nd\te").separator)
        assertEquals(TermSeparator.SEMICOLON, parse("a;b, c\nd;e\nf;g").separator)
        assertEquals(TermSeparator.COMMA, parse("a,b\nc,d\ne : f").separator)
    }

    @Test
    fun `the separator asked for is used even if another one is more frequent`() {
        assertEquals(listOf(TermEntry("a;b", "c")), entries("a;b:c", TermSeparator.COLON))
    }

    @Test
    fun `quoted fields hold separators, line breaks and doubled quotes`() {
        val result = parse("a;\"un; deux\ntrois\"\n\"\"\"Cogito\"\" ; dit-il\";ok\nb;c")

        assertEquals(
            listOf(
                ParsedTerm(1, TermEntry("a", "un; deux\ntrois")),
                ParsedTerm(3, TermEntry("\"Cogito\" ; dit-il", "ok")),
                ParsedTerm(4, TermEntry("b", "c"))
            ),
            result.terms
        )
    }

    @Test
    fun `quotes that do not surround a whole field are kept`() {
        assertEquals(listOf(TermEntry("Terme", "\"Citation\" et suite")), entries("Terme : \"Citation\" et suite"))
        assertEquals(
            listOf(TermEntry("a", "\"pas fermé"), TermEntry("b", "c")),
            entries("a;\"pas fermé\nb;c")
        )
    }

    @Test
    fun `lines without term, definition or separator are skipped with their number`() {
        val result = parse("a;b\n\nseule\n;sans terme\nsans définition;\nc;d")

        assertEquals(listOf(TermEntry("a", "b"), TermEntry("c", "d")), result.terms.map { it.entry })
        assertEquals(
            listOf(
                SkippedLine(3, "seule", SkipReason.NO_SEPARATOR),
                SkippedLine(4, ";sans terme", SkipReason.EMPTY_TERM),
                SkippedLine(5, "sans définition;", SkipReason.EMPTY_CONTENT)
            ),
            result.skipped
        )
    }

    @Test
    fun `loose lines can continue the definition above them`() {
        val text = "terme\tdébut\nsuite\n\nautre paragraphe\nx\ty"

        assertEquals(
            listOf(TermEntry("terme", "début\nsuite\n\nautre paragraphe"), TermEntry("x", "y")),
            entries(text, join = true)
        )
        assertEquals(listOf(TermEntry("terme", "début"), TermEntry("x", "y")), entries(text))
    }

    @Test
    fun `a loose line at the top is still skipped`() {
        val result = parse("Titre\na;b", joinLooseLines = true)

        assertEquals(listOf(SkippedLine(1, "Titre", SkipReason.NO_SEPARATOR)), result.skipped)
    }

    @Test
    fun `windows line ends and the byte order mark are ignored`() {
        assertEquals(listOf(TermEntry("a", "b"), TermEntry("c", "d")), entries("\uFEFFa;b\r\nc;d\r\n"))
    }

    @Test
    fun `the header of an Anki export is read`() {
        val text = "#separator:tab\n#html:true\n#tags column:3\n" +
            "chat\t<b>cat</b><br>le félin&nbsp;&amp; co\ttag1\n" +
            "chien\t<i>dog</i>\n"
        val result = parse(text)

        assertEquals(TermSeparator.TAB, result.separator)
        assertEquals(
            listOf(
                ParsedTerm(4, TermEntry("chat", "**cat**\nle félin & co")),
                ParsedTerm(5, TermEntry("chien", "_dog_"))
            ),
            result.terms
        )
    }

    @Test
    fun `the columns named by Anki are left out`() {
        val text = "#separator:semicolon\n#notetype column:1\n#deck column:2\nBasique;Bio;ADN;molécule"

        assertEquals(listOf(TermEntry("ADN", "molécule")), entries(text))
    }

    @Test
    fun `a term starting with a hash is not a header`() {
        assertEquals(listOf(TermEntry("#Mitose", "division")), entries("#Mitose: division"))
    }

    @Test
    fun `custom separators cut the elements first, then at the first term separator`() {
        val text = "Os coxal ?---Ilion\nIschion\nPubis;Fémur ?---Os long --- et solide;" +
            "\nTibia ?---Os de la jambe;Sans séparateur;"
        val result = parse(text, custom = CustomSeparators(term = "---", row = ";"))

        assertEquals(null, result.separator)
        assertEquals(
            listOf(
                ParsedTerm(1, TermEntry("Os coxal ?", "Ilion\nIschion\nPubis")),
                ParsedTerm(3, TermEntry("Fémur ?", "Os long --- et solide")),
                ParsedTerm(4, TermEntry("Tibia ?", "Os de la jambe"))
            ),
            result.terms
        )
        assertEquals(listOf(SkippedLine(4, "Sans séparateur", SkipReason.NO_SEPARATOR)), result.skipped)
    }

    @Test
    fun `without a row separator, custom separators cut at line breaks`() {
        val custom = CustomSeparators(term = " = ")

        assertEquals(
            listOf(TermEntry("ADN", "molécule"), TermEntry("ARN", "copie\nsuite")),
            entries("ADN = molécule\nARN = copie\nsuite", custom = custom, join = true)
        )
    }

    @Test
    fun `an exported list is read back as it was`() {
        val list = listOf(
            TermEntry("Mitose", "Division en **deux** cellules"),
            TermEntry("Citation", "\"Je pense\" ; donc\n- je suis\n- moi\tseul"),
            TermEntry("Clé : valeur", "a, b")
        )
        val format = FormatTermListUseCase()

        ExportFormat.entries.forEach { exportFormat ->
            assertEquals(list, entries(format(list, exportFormat)))
        }
    }
}
