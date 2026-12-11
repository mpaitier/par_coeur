package com.mpaitier.parcoeur.core.markdown

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownTest {
    @Test
    fun `reads bold, italic, strikethrough and code`() {
        val inlines = parseInlines("a **b** _c_ ~~d~~ `e`")

        assertEquals(
            listOf(
                MarkdownInline.Text("a "),
                MarkdownInline.Bold(listOf(MarkdownInline.Text("b"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Italic(listOf(MarkdownInline.Text("c"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Strikethrough(listOf(MarkdownInline.Text("d"))),
                MarkdownInline.Text(" "),
                MarkdownInline.Code("e")
            ),
            inlines
        )
    }

    @Test
    fun `keeps lone stars, spaced stars and underscores inside words`() {
        assertEquals(listOf(MarkdownInline.Text("2 * 3 * 4")), parseInlines("2 * 3 * 4"))
        assertEquals(listOf(MarkdownInline.Text("snake_case_name")), parseInlines("snake_case_name"))
        assertEquals(listOf(MarkdownInline.Text("**")), parseInlines("**"))
    }

    @Test
    fun `reads italic around bold`() {
        val inlines = parseInlines("*a **b** c*")

        assertEquals(
            listOf(
                MarkdownInline.Italic(
                    listOf(
                        MarkdownInline.Text("a "),
                        MarkdownInline.Bold(listOf(MarkdownInline.Text("b"))),
                        MarkdownInline.Text(" c")
                    )
                )
            ),
            inlines
        )
    }

    @Test
    fun `reads links with a known scheme only`() {
        assertEquals(
            listOf(MarkdownInline.Link(listOf(MarkdownInline.Text("site")), "https://example.com")),
            parseInlines("[site](https://example.com)")
        )
        assertEquals(listOf(MarkdownInline.Text("site")), parseInlines("[site](page)"))
    }

    @Test
    fun `escaped markers stay as text`() {
        assertEquals(listOf(MarkdownInline.Text("*a*")), parseInlines("""\*a\*"""))
    }

    @Test
    fun `reads the blocks`() {
        val blocks = parseMarkdown(
            """
            ### Title
            First line
            second line

            > quoted
            - one
            - [x] done
            2. two
            ---
            ```
            code *raw*
            ```
            """.trimIndent()
        )

        assertEquals(
            listOf(
                MarkdownBlock.Heading(3, listOf(MarkdownInline.Text("Title"))),
                MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("First line\nsecond line"))),
                MarkdownBlock.Quote(listOf(MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("quoted"))))),
                MarkdownBlock.ListItem(MarkdownListKind.BULLET, listOf(MarkdownInline.Text("one"))),
                MarkdownBlock.ListItem(MarkdownListKind.TASK, listOf(MarkdownInline.Text("done")), checked = true),
                MarkdownBlock.ListItem(MarkdownListKind.NUMBERED, listOf(MarkdownInline.Text("two")), marker = "2."),
                MarkdownBlock.Rule,
                MarkdownBlock.CodeBlock("code *raw*")
            ),
            blocks
        )
    }

    @Test
    fun `a hash inside a word is not a heading`() {
        assertEquals(
            listOf(MarkdownBlock.Paragraph(listOf(MarkdownInline.Text("#hashtag")))),
            parseMarkdown("#hashtag")
        )
        assertEquals(listOf(MarkdownBlock.Heading(1, listOf(MarkdownInline.Text("C#")))), parseMarkdown("# C#"))
    }

    @Test
    fun `nested list items get a depth`() {
        val blocks = parseMarkdown("- a\n  - b")

        assertEquals(1, (blocks[1] as MarkdownBlock.ListItem).depth)
    }

    @Test
    fun `plain text drops the markdown and keeps the lines`() {
        val plain = markdownToPlainText(
            """
            ## Mitochondrie
            Organite qui produit **l’énergie** de la _cellule_.

            - [ ] respiration
            - [lien](https://example.com)
            > note
            """.trimIndent()
        )

        assertEquals(
            "Mitochondrie\n\nOrganite qui produit l’énergie de la cellule.\n\nrespiration\nlien\n\nnote",
            plain
        )
    }

    @Test
    fun `plain text of a text without markdown is the text itself`() {
        val text = "Organite qui produit l’essentiel de l’énergie de la cellule."

        assertEquals(text, markdownToPlainText(text))
    }
}
