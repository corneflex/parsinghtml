package com.corneflex.htmlparser.handlers

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import com.corneflex.htmlparser.models.HtmlNode
import com.corneflex.htmlparser.models.StyleProperties
import com.corneflex.htmlparser.models.parseColor
import com.corneflex.htmlparser.models.parseFontSize

/**
 * Parse inline CSS styles from element
 */
fun HtmlNode.Element.parseInlineStyles(): StyleProperties {
    val styles = this.styles
    return StyleProperties(
        fontWeight = styles["font-weight"]?.toFontWeight(),
        fontStyle = styles["font-style"]?.toFontStyle(),
        textDecoration = styles["text-decoration"]?.toTextDecoration(),
        color = styles["color"]?.let { parseColor(it) },
        fontSize = styles["font-size"]?.let { parseFontSize(it) },
        background = styles["background-color"]?.let { parseColor(it) },
        letterSpacing = styles["letter-spacing"]?.let { parseFontSize(it) }
    )
}

// String extensions for CSS value parsing
private fun String.toFontWeight() = when (lowercase()) {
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

private fun String.toFontStyle() = when (lowercase()) {
    "italic" -> FontStyle.Italic
    "normal" -> FontStyle.Normal
    else -> null
}

private fun String.toTextDecoration() = when (lowercase()) {
    "underline" -> TextDecoration.Underline
    "line-through" -> TextDecoration.LineThrough
    "none" -> null
    else -> null
}

// Built-in tag handlers using concise syntax
object BuiltInHandlers {
    // Text styling
    val bold = tag { StyleProperties(fontWeight = FontWeight.Bold).merge(it.parseInlineStyles()) }
    val strong = bold
    val italic = tag { StyleProperties(fontStyle = FontStyle.Italic).merge(it.parseInlineStyles()) }
    val em = italic
    val underline = tag { StyleProperties(textDecoration = TextDecoration.Underline).merge(it.parseInlineStyles()) }
    val strike = tag { StyleProperties(textDecoration = TextDecoration.LineThrough).merge(it.parseInlineStyles()) }
    val s = strike
    val del = strike

    // Super/subscript
    val sup = tag { StyleProperties(baselineShift = BaselineShift.Superscript).merge(it.parseInlineStyles()) }
    val sub = tag { StyleProperties(baselineShift = BaselineShift.Subscript).merge(it.parseInlineStyles()) }

    // Span - uses inline styles and color attribute
    val span = tag { element ->
        element.parseInlineStyles().let { styles ->
            element.attributes["color"]?.let { parseColor(it) }?.let { color ->
                styles.copy(color = color)
            } ?: styles
        }
    }

    // Link - with click handling
    val a = processingTag(
        style = { element ->
            element.parseInlineStyles().let { styles ->
                styles.copy(
                    color = styles.color ?: Color.Blue,
                    textDecoration = styles.textDecoration ?: TextDecoration.Underline
                )
            }
        },
        process = { element ->
            element.attributes["href"]?.let { ElementProcessResult.Link(it) } ?: ElementProcessResult.None
        }
    )

    // Block elements
    val p = tag { it.parseInlineStyles() }
    val div = p
    val br = p

    // Headings
    fun heading(level: Int) = tag { element ->
        val fontSize = when (level) {
            1 -> 32f; 2 -> 24f; 3 -> 19f; 4 -> 16f; 5 -> 13f; 6 -> 11f
            else -> 16f
        }
        element.parseInlineStyles().copy(
            fontWeight = FontWeight.Bold,
            fontSize = parseFontSize("${fontSize}sp")
        )
    }

    val h1 = heading(1)
    val h2 = heading(2)
    val h3 = heading(3)
    val h4 = heading(4)
    val h5 = heading(5)
    val h6 = heading(6)

    // Font tag (deprecated but still used)
    val font = tag { element ->
        element.parseInlineStyles().let { styles ->
            styles.copy(
                color = element.attributes["color"]?.let { parseColor(it) } ?: styles.color,
                fontSize = element.attributes["size"]?.let { parseFontSize("${it}px") } ?: styles.fontSize
            )
        }
    }

    // Mark/highlight
    val mark = tag { element ->
        element.parseInlineStyles().copy(background = Color.Yellow)
    }

    // Code
    val code = tag { element ->
        element.parseInlineStyles().copy(background = Color.LightGray.copy(alpha = 0.3f))
    }

    // Small text
    val small = tag { element ->
        element.parseInlineStyles().copy(fontSize = parseFontSize("0.8em"))
    }

    /**
     * Get all default handlers as a map
     */
    fun allDefaults() = mapOf(
        "b" to bold, "strong" to strong,
        "i" to italic, "em" to em,
        "u" to underline,
        "strike" to strike, "s" to s, "del" to del,
        "sup" to sup, "sub" to sub,
        "span" to span,
        "a" to a,
        "p" to p, "div" to div, "br" to br,
        "h1" to h1, "h2" to h2, "h3" to h3,
        "h4" to h4, "h5" to h5, "h6" to h6,
        "font" to font,
        "mark" to mark, "code" to code, "small" to small
    )
}
