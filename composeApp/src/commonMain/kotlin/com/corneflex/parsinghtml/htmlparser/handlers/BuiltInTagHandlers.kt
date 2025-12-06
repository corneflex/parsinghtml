package com.corneflex.parsinghtml.htmlparser.handlers

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import com.corneflex.parsinghtml.htmlparser.models.HtmlNode
import com.corneflex.parsinghtml.htmlparser.models.StyleProperties
import com.corneflex.parsinghtml.htmlparser.models.parseColor
import com.corneflex.parsinghtml.htmlparser.models.parseFontSize

/**
 * Base class for simple tag handlers that apply a single style
 */
abstract class SimpleTagHandler(override val tagName: String) : TagHandler {
    abstract fun getStyle(element: HtmlNode.Element): StyleProperties

    override fun computeStyle(element: HtmlNode.Element): StyleProperties {
        return getStyle(element).merge(parseInlineStyles(element))
    }

    protected fun parseInlineStyles(element: HtmlNode.Element): StyleProperties {
        val styles = element.styles
        return StyleProperties(
            fontWeight = parseFontWeight(styles["font-weight"]),
            fontStyle = parseFontStyle(styles["font-style"]),
            textDecoration = parseTextDecoration(styles["text-decoration"]),
            color = styles["color"]?.let { parseColor(it) },
            fontSize = styles["font-size"]?.let { parseFontSize(it) },
            background = styles["background-color"]?.let { parseColor(it) },
            letterSpacing = styles["letter-spacing"]?.let { parseFontSize(it) }
        )
    }

    private fun parseFontWeight(value: String?): FontWeight? = when (value?.lowercase()) {
        "bold", "700" -> FontWeight.Bold
        "normal", "400" -> FontWeight.Normal
        "100" -> FontWeight.Thin
        "200" -> FontWeight.ExtraLight
        "300" -> FontWeight.Light
        "500" -> FontWeight.Medium
        "600" -> FontWeight.SemiBold
        "800" -> FontWeight.ExtraBold
        "900" -> FontWeight.Black
        else -> null
    }

    private fun parseFontStyle(value: String?): FontStyle? = when (value?.lowercase()) {
        "italic" -> FontStyle.Italic
        "normal" -> FontStyle.Normal
        else -> null
    }

    private fun parseTextDecoration(value: String?): TextDecoration? = when (value?.lowercase()) {
        "underline" -> TextDecoration.Underline
        "line-through" -> TextDecoration.LineThrough
        "none" -> null
        else -> null
    }
}

// Bold tag handler
class BoldTagHandler : SimpleTagHandler("b") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        fontWeight = FontWeight.Bold
    )
}

class StrongTagHandler : SimpleTagHandler("strong") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        fontWeight = FontWeight.Bold
    )
}

// Italic tag handler
class ItalicTagHandler : SimpleTagHandler("i") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        fontStyle = FontStyle.Italic
    )
}

class EmTagHandler : SimpleTagHandler("em") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        fontStyle = FontStyle.Italic
    )
}

// Underline tag handler
class UnderlineTagHandler : SimpleTagHandler("u") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        textDecoration = TextDecoration.Underline
    )
}

// Strike-through tag handler
class StrikeTagHandler : SimpleTagHandler("strike") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        textDecoration = TextDecoration.LineThrough
    )
}

class STagHandler : SimpleTagHandler("s") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        textDecoration = TextDecoration.LineThrough
    )
}

class DelTagHandler : SimpleTagHandler("del") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        textDecoration = TextDecoration.LineThrough
    )
}

// Superscript tag handler
class SuperscriptTagHandler : SimpleTagHandler("sup") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        baselineShift = BaselineShift.Superscript
    )
}

// Subscript tag handler
class SubscriptTagHandler : SimpleTagHandler("sub") {
    override fun getStyle(element: HtmlNode.Element) = StyleProperties(
        baselineShift = BaselineShift.Subscript
    )
}

// Span tag handler - uses inline styles and color attribute
class SpanTagHandler : SimpleTagHandler("span") {
    override fun getStyle(element: HtmlNode.Element): StyleProperties {
        val inlineStyles = parseInlineStyles(element)
        val colorAttr = element.attributes["color"]?.let { parseColor(it) }
        return if (colorAttr != null) {
            inlineStyles.copy(color = colorAttr)
        } else {
            inlineStyles
        }
    }
}

// Link tag handler
class LinkTagHandler : SimpleTagHandler("a") {
    override fun getStyle(element: HtmlNode.Element): StyleProperties {
        val inlineStyles = parseInlineStyles(element)
        return inlineStyles.copy(
            color = inlineStyles.color ?: Color.Blue,
            textDecoration = inlineStyles.textDecoration ?: TextDecoration.Underline
        )
    }

    override fun processElement(element: HtmlNode.Element): ElementProcessResult {
        val href = element.attributes["href"] ?: return ElementProcessResult.None
        return ElementProcessResult.Link(href)
    }
}

// Paragraph, div, and other block-level elements (no special styling by default)
class BlockTagHandler(tagName: String) : SimpleTagHandler(tagName) {
    override fun getStyle(element: HtmlNode.Element) = parseInlineStyles(element)
}

// Heading handlers
class HeadingTagHandler(level: Int) : SimpleTagHandler("h$level") {
    private val fontSize = when (level) {
        1 -> 32f
        2 -> 24f
        3 -> 19f
        4 -> 16f
        5 -> 13f
        6 -> 11f
        else -> 16f
    }

    override fun getStyle(element: HtmlNode.Element) = parseInlineStyles(element).copy(
        fontWeight = FontWeight.Bold,
        fontSize = parseFontSize("${fontSize}sp")
    )
}

// Font tag handler (deprecated but still used)
class FontTagHandler : SimpleTagHandler("font") {
    override fun getStyle(element: HtmlNode.Element): StyleProperties {
        val inlineStyles = parseInlineStyles(element)
        val color = element.attributes["color"]?.let { parseColor(it) }
        val size = element.attributes["size"]?.let { parseFontSize("${it}px") }
        return inlineStyles.copy(
            color = color ?: inlineStyles.color,
            fontSize = size ?: inlineStyles.fontSize
        )
    }
}

// Mark/highlight tag handler
class MarkTagHandler : SimpleTagHandler("mark") {
    override fun getStyle(element: HtmlNode.Element) = parseInlineStyles(element).copy(
        background = Color.Yellow
    )
}

// Code tag handler
class CodeTagHandler : SimpleTagHandler("code") {
    override fun getStyle(element: HtmlNode.Element) = parseInlineStyles(element).copy(
        background = Color.LightGray.copy(alpha = 0.3f)
    )
}

// Small tag handler
class SmallTagHandler : SimpleTagHandler("small") {
    override fun getStyle(element: HtmlNode.Element) = parseInlineStyles(element).copy(
        fontSize = parseFontSize("0.8em")
    )
}
