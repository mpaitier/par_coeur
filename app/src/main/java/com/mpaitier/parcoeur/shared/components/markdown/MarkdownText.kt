package com.mpaitier.parcoeur.shared.components.markdown

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.core.markdown.MarkdownBlock
import com.mpaitier.parcoeur.core.markdown.MarkdownInline
import com.mpaitier.parcoeur.core.markdown.MarkdownListKind
import com.mpaitier.parcoeur.core.markdown.parseMarkdown

private val BLOCK_SPACING = 8.dp
private val ITEM_SPACING = 2.dp
private val INDENT_PER_DEPTH = 16.dp
private val MARKER_WIDTH = 22.dp
private val QUOTE_BAR_WIDTH = 3.dp
private val CODE_CORNER = 6.dp
private val DEFAULT_FONT_SIZE = 16.sp
private const val H1_SCALE = 1.6f
private const val H2_SCALE = 1.35f
private const val H3_SCALE = 1.15f
private const val CODE_SCALE = 0.9f
private val MONOSPACE = FontFamily.Monospace

// Shows a text written in Markdown, styled like GitHub comments: bold headings
// (the first two underlined), quotes with a bar on the left, code on a grey
// background, read-only checkboxes for tasks. Links open in the browser, unless
// linksEnabled is off (a hidden text must not open a link when tapped to show it).
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = MaterialTheme.colorScheme.onSurface,
    linksEnabled: Boolean = true
) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    CompositionLocalProvider(LocalLinksEnabled provides linksEnabled) {
        Blocks(blocks = blocks, style = style.copy(color = color), modifier = modifier)
    }
}

private val LocalLinksEnabled = staticCompositionLocalOf { true }

@Composable
private fun Blocks(blocks: List<MarkdownBlock>, style: TextStyle, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BLOCK_SPACING)) {
        groupLists(blocks).forEach { group ->
            if (group.size > 1 || group.first() is MarkdownBlock.ListItem) {
                Column(verticalArrangement = Arrangement.spacedBy(ITEM_SPACING)) {
                    group.forEach { ListItem(item = it as MarkdownBlock.ListItem, style = style) }
                }
            } else {
                Block(block = group.first(), style = style)
            }
        }
    }
}

// Items following each other stay close together: one group per list, one per other block
private fun groupLists(blocks: List<MarkdownBlock>): List<List<MarkdownBlock>> {
    val groups = mutableListOf<MutableList<MarkdownBlock>>()
    blocks.forEach { block ->
        val last = groups.lastOrNull()
        if (block is MarkdownBlock.ListItem && last != null && last.last() is MarkdownBlock.ListItem) {
            last.add(block)
        } else {
            groups += mutableListOf(block)
        }
    }
    return groups
}

@Composable
private fun Block(block: MarkdownBlock, style: TextStyle) {
    when (block) {
        is MarkdownBlock.Heading -> Heading(block = block, style = style)

        is MarkdownBlock.Paragraph -> Text(text = inlineText(block.inlines), style = style)

        is MarkdownBlock.Quote -> Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(QUOTE_BAR_WIDTH)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Blocks(
                blocks = block.blocks,
                style = style.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        is MarkdownBlock.CodeBlock -> Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(CODE_CORNER),
            color = MaterialTheme.colorScheme.surfaceContainerHighest
        ) {
            Text(
                text = block.code,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                style = style.copy(fontFamily = MONOSPACE, fontSize = scaled(style.fontSize, CODE_SCALE)),
                softWrap = false
            )
        }

        is MarkdownBlock.ListItem -> ListItem(item = block, style = style)

        MarkdownBlock.Rule -> HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
    }
}

@Composable
private fun Heading(block: MarkdownBlock.Heading, style: TextStyle) {
    val scale = when (block.level) {
        1 -> H1_SCALE
        2 -> H2_SCALE
        3 -> H3_SCALE
        else -> 1f
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = inlineText(block.inlines),
            style = style.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = scaled(style.fontSize, scale),
                lineHeight = TextUnit.Unspecified
            )
        )
        if (block.level <= 2) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun ListItem(item: MarkdownBlock.ListItem, style: TextStyle) {
    Row(modifier = Modifier.padding(start = INDENT_PER_DEPTH * item.depth)) {
        Box(modifier = Modifier.widthIn(min = MARKER_WIDTH), contentAlignment = Alignment.TopStart) {
            when (item.kind) {
                MarkdownListKind.BULLET -> Text(text = if (item.depth % 2 == 0) "•" else "◦", style = style)

                MarkdownListKind.NUMBERED -> Text(
                    text = item.marker,
                    modifier = Modifier.padding(end = 4.dp),
                    style = style
                )

                MarkdownListKind.TASK -> Icon(
                    painter = painterResource(
                        if (item.checked) R.drawable.ic_check_box else R.drawable.ic_check_box_blank
                    ),
                    contentDescription = stringResource(
                        if (item.checked) R.string.markdown_task_done else R.string.markdown_task_todo
                    ),
                    modifier = Modifier
                        .padding(top = 2.dp, end = 4.dp)
                        .size(18.dp),
                    tint = if (item.checked) MaterialTheme.colorScheme.primary else style.color
                )
            }
        }
        Text(text = inlineText(item.inlines), style = style)
    }
}

private fun scaled(size: TextUnit, scale: Float): TextUnit = (if (size.isSpecified) size else DEFAULT_FONT_SIZE) * scale

@Composable
private fun inlineText(inlines: List<MarkdownInline>): AnnotatedString {
    val codeBackground = MaterialTheme.colorScheme.surfaceContainerHighest
    val linkStyles = TextLinkStyles(
        style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline)
    )
    val linksEnabled = LocalLinksEnabled.current
    return remember(inlines, codeBackground, linkStyles, linksEnabled) {
        buildAnnotatedString { appendInlines(inlines, codeBackground, linkStyles, linksEnabled) }
    }
}

private fun AnnotatedString.Builder.appendInlines(
    inlines: List<MarkdownInline>,
    codeBackground: Color,
    linkStyles: TextLinkStyles,
    linksEnabled: Boolean
) {
    inlines.forEach { inline ->
        when (inline) {
            is MarkdownInline.Text -> append(inline.value)

            is MarkdownInline.Code -> withStyle(SpanStyle(fontFamily = MONOSPACE, background = codeBackground)) {
                append(inline.value)
            }

            is MarkdownInline.Bold -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                appendInlines(inline.children, codeBackground, linkStyles, linksEnabled)
            }

            is MarkdownInline.Italic -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInlines(inline.children, codeBackground, linkStyles, linksEnabled)
            }

            is MarkdownInline.Strikethrough -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                appendInlines(inline.children, codeBackground, linkStyles, linksEnabled)
            }

            is MarkdownInline.Link -> if (linksEnabled) {
                withLink(LinkAnnotation.Url(url = inline.url, styles = linkStyles)) {
                    appendInlines(inline.children, codeBackground, linkStyles, linksEnabled)
                }
            } else {
                withStyle(linkStyles.style ?: SpanStyle()) {
                    appendInlines(inline.children, codeBackground, linkStyles, linksEnabled)
                }
            }
        }
    }
}
