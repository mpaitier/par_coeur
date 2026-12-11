package com.mpaitier.parcoeur.core.markdown

// A small Markdown reader, close to what GitHub accepts in comments: headings, bold,
// italic, strikethrough, inline code and code blocks, links, quotes, bulleted,
// numbered and task lists, horizontal rules. Line breaks inside a paragraph are kept.
// Pure Kotlin: the domain uses it to get the plain text of a definition.

sealed interface MarkdownInline {
    data class Text(val value: String) : MarkdownInline

    data class Bold(val children: List<MarkdownInline>) : MarkdownInline

    data class Italic(val children: List<MarkdownInline>) : MarkdownInline

    data class Strikethrough(val children: List<MarkdownInline>) : MarkdownInline

    data class Code(val value: String) : MarkdownInline

    data class Link(val children: List<MarkdownInline>, val url: String) : MarkdownInline
}

enum class MarkdownListKind {
    BULLET,
    NUMBERED,
    TASK
}

sealed interface MarkdownBlock {
    data class Heading(val level: Int, val inlines: List<MarkdownInline>) : MarkdownBlock

    data class Paragraph(val inlines: List<MarkdownInline>) : MarkdownBlock

    data class Quote(val blocks: List<MarkdownBlock>) : MarkdownBlock

    // depth counts the indentation, two spaces per level. marker is the number
    // written for a numbered item ("3."), checked is only used by tasks.
    data class ListItem(
        val kind: MarkdownListKind,
        val inlines: List<MarkdownInline>,
        val depth: Int = 0,
        val marker: String = "",
        val checked: Boolean = false
    ) : MarkdownBlock

    data class CodeBlock(val code: String) : MarkdownBlock

    data object Rule : MarkdownBlock
}

private val headingRegex = Regex("""^ {0,3}(#{1,6})(?:\s+(.*?))?(?:\s+#+)?\s*$""")
private val ruleRegex = Regex("""^ {0,3}([-*_])(?:\s*\1){2,}\s*$""")
private val quoteRegex = Regex("""^ {0,3}> ?(.*)$""")
private val listRegex = Regex("""^( *)([-*+]|\d{1,9}[.)])(?:\s+(.*))?$""")
private val taskRegex = Regex("""^\[([ xX])](?:\s+(.*))?$""")
private val fenceRegex = Regex("""^ {0,3}```.*$""")

private const val SPACES_PER_DEPTH = 2
private const val MAX_DEPTH = 4
private const val ESCAPABLE = "\\`*_{}[]()#+-.!~>|"
private val linkSchemes = listOf("https://", "http://", "mailto:")

fun parseMarkdown(text: String): List<MarkdownBlock> = parseLines(text.replace("\r\n", "\n").split("\n"))

private fun parseLines(lines: List<String>): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    var index = 0
    while (index < lines.size) {
        val line = lines[index]
        when {
            line.isBlank() -> index++

            fenceRegex.matches(line) -> {
                val code = mutableListOf<String>()
                index++
                while (index < lines.size && !fenceRegex.matches(lines[index])) {
                    code += lines[index]
                    index++
                }
                // Skips the closing fence; an unclosed block runs to the end
                index++
                blocks += MarkdownBlock.CodeBlock(code.joinToString("\n"))
            }

            headingRegex.matches(line) -> {
                val match = headingRegex.find(line)!!
                val title = match.groupValues[2]
                blocks += MarkdownBlock.Heading(match.groupValues[1].length, parseInlines(title))
                index++
            }

            ruleRegex.matches(line) -> {
                blocks += MarkdownBlock.Rule
                index++
            }

            quoteRegex.matches(line) -> {
                val quoted = mutableListOf<String>()
                while (index < lines.size) {
                    val match = quoteRegex.find(lines[index]) ?: break
                    quoted += match.groupValues[1]
                    index++
                }
                blocks += MarkdownBlock.Quote(parseLines(quoted))
            }

            listRegex.matches(line) -> {
                val itemLines = mutableListOf(line)
                index++
                while (index < lines.size && isContinuation(lines[index])) {
                    itemLines += lines[index].trim()
                    index++
                }
                blocks += listItem(itemLines)
            }

            else -> {
                val paragraph = mutableListOf(line.trim())
                index++
                while (index < lines.size && isContinuation(lines[index])) {
                    paragraph += lines[index].trim()
                    index++
                }
                blocks += MarkdownBlock.Paragraph(parseInlines(paragraph.joinToString("\n")))
            }
        }
    }
    return blocks
}

// A line that goes on with the paragraph or the list item above it
private fun isContinuation(line: String): Boolean = line.isNotBlank() &&
    !fenceRegex.matches(line) &&
    !headingRegex.matches(line) &&
    !ruleRegex.matches(line) &&
    !quoteRegex.matches(line) &&
    !listRegex.matches(line)

private fun listItem(lines: List<String>): MarkdownBlock.ListItem {
    val match = listRegex.find(lines.first())!!
    val depth = (match.groupValues[1].length / SPACES_PER_DEPTH).coerceAtMost(MAX_DEPTH)
    val marker = match.groupValues[2]
    val first = match.groupValues[3]
    val rest = lines.drop(1)
    val task = if (marker.first().isDigit()) null else taskRegex.find(first)
    return when {
        task != null -> MarkdownBlock.ListItem(
            kind = MarkdownListKind.TASK,
            inlines = parseInlines((listOf(task.groupValues[2]) + rest).joinToString("\n")),
            depth = depth,
            checked = task.groupValues[1] != " "
        )

        marker.first().isDigit() -> MarkdownBlock.ListItem(
            kind = MarkdownListKind.NUMBERED,
            inlines = parseInlines((listOf(first) + rest).joinToString("\n")),
            depth = depth,
            marker = marker.dropLast(1) + "."
        )

        else -> MarkdownBlock.ListItem(
            kind = MarkdownListKind.BULLET,
            inlines = parseInlines((listOf(first) + rest).joinToString("\n")),
            depth = depth
        )
    }
}

// Markers tried in this order: the double ones first, so "**" is not read as two "*"
private val emphasisMarkers = listOf("**", "__", "~~", "*", "_")

fun parseInlines(text: String): List<MarkdownInline> {
    val result = mutableListOf<MarkdownInline>()
    val buffer = StringBuilder()
    fun flush() {
        if (buffer.isNotEmpty()) {
            result += MarkdownInline.Text(buffer.toString())
            buffer.clear()
        }
    }

    var index = 0
    while (index < text.length) {
        val char = text[index]
        if (char == '\\' && index + 1 < text.length && text[index + 1] in ESCAPABLE) {
            buffer.append(text[index + 1])
            index += 2
            continue
        }
        if (char == '`') {
            val end = text.indexOf('`', index + 1)
            if (end > index + 1) {
                flush()
                result += MarkdownInline.Code(text.substring(index + 1, end))
                index = end + 1
                continue
            }
        }
        if (char == '[') {
            val link = readLink(text, index)
            if (link != null) {
                flush()
                result += link.first
                index = link.second
                continue
            }
        }
        val emphasis = readEmphasis(text, index)
        if (emphasis != null) {
            flush()
            result += emphasis.first
            index = emphasis.second
            continue
        }
        buffer.append(char)
        index++
    }
    flush()
    return result
}

// [text](url): the link and the index right after it, or null if it is not one.
// An address without a known scheme gives its text only.
private fun readLink(text: String, start: Int): Pair<MarkdownInline, Int>? {
    val close = text.indexOf(']', start + 1)
    if (close == -1 || close + 1 >= text.length || text[close + 1] != '(') return null
    val end = text.indexOf(')', close + 2)
    if (end == -1) return null
    val url = text.substring(close + 2, end).trim()
    if (url.any { it.isWhitespace() }) return null
    val label = parseInlines(text.substring(start + 1, close))
    val inline = if (linkSchemes.any { url.startsWith(it, ignoreCase = true) }) {
        MarkdownInline.Link(label, url)
    } else {
        MarkdownInline.Text(text.substring(start + 1, close))
    }
    return inline to end + 1
}

private fun readEmphasis(text: String, start: Int): Pair<MarkdownInline, Int>? {
    for (marker in emphasisMarkers) {
        if (!text.startsWith(marker, start) || !canOpen(text, start, marker)) continue
        val close = findClosing(text, start + marker.length, marker) ?: continue
        val children = parseInlines(text.substring(start + marker.length, close))
        val inline = when (marker) {
            "**", "__" -> MarkdownInline.Bold(children)
            "~~" -> MarkdownInline.Strikethrough(children)
            else -> MarkdownInline.Italic(children)
        }
        return inline to close + marker.length
    }
    return null
}

// An opening marker is followed by text, not a space. "_" inside a word
// (snake_case) and a lone "*" next to another "*" are not markers.
private fun canOpen(text: String, start: Int, marker: String): Boolean {
    val next = text.getOrNull(start + marker.length) ?: return false
    if (next.isWhitespace()) return false
    if (marker.length == 1 && next == marker[0]) return false
    if (marker[0] == '_' && text.getOrNull(start - 1)?.isLetterOrDigit() == true) return false
    return true
}

private fun findClosing(text: String, from: Int, marker: String): Int? {
    var index = from + 1
    while (index <= text.length - marker.length) {
        val char = text[index]
        if (char == '\\') {
            index += 2
            continue
        }
        if (text.startsWith(marker, index) && isClosing(text, index, marker)) return index
        index++
    }
    return null
}

private fun isClosing(text: String, index: Int, marker: String): Boolean {
    if (text[index - 1].isWhitespace()) return false
    val after = text.getOrNull(index + marker.length)
    if (marker.length == 1 && (text[index - 1] == marker[0] || after == marker[0])) return false
    if (marker[0] == '_' && after?.isLetterOrDigit() == true) return false
    return true
}

// The text without its Markdown: what the exercises hide and correct. List markers,
// quote signs and heading signs go too; the lines and paragraphs stay.
fun markdownToPlainText(text: String): String {
    val builder = StringBuilder()
    var previous: MarkdownBlock? = null
    fun appendBlocks(blocks: List<MarkdownBlock>) {
        blocks.forEach { block ->
            if (block == MarkdownBlock.Rule) return@forEach
            if (block is MarkdownBlock.Quote) {
                appendBlocks(block.blocks)
                return@forEach
            }
            if (previous != null) {
                val bothItems = previous is MarkdownBlock.ListItem && block is MarkdownBlock.ListItem
                builder.append(if (bothItems) "\n" else "\n\n")
            }
            builder.append(
                when (block) {
                    is MarkdownBlock.Heading -> plainInlines(block.inlines)
                    is MarkdownBlock.Paragraph -> plainInlines(block.inlines)
                    is MarkdownBlock.ListItem -> plainInlines(block.inlines)
                    is MarkdownBlock.CodeBlock -> block.code
                }
            )
            previous = block
        }
    }
    appendBlocks(parseMarkdown(text))
    return builder.toString()
}

private fun plainInlines(inlines: List<MarkdownInline>): String = inlines.joinToString("") { inline ->
    when (inline) {
        is MarkdownInline.Text -> inline.value
        is MarkdownInline.Code -> inline.value
        is MarkdownInline.Bold -> plainInlines(inline.children)
        is MarkdownInline.Italic -> plainInlines(inline.children)
        is MarkdownInline.Strikethrough -> plainInlines(inline.children)
        is MarkdownInline.Link -> plainInlines(inline.children)
    }
}
