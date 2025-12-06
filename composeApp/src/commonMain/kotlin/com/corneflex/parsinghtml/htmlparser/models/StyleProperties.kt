package com.corneflex.parsinghtml.htmlparser.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Represents computed styles for a text span
 */
data class StyleProperties(
    val fontWeight: FontWeight? = null,
    val fontStyle: FontStyle? = null,
    val textDecoration: TextDecoration? = null,
    val color: Color? = null,
    val fontSize: TextUnit? = null,
    val baselineShift: BaselineShift? = null,
    val letterSpacing: TextUnit? = null,
    val background: Color? = null
) {
    /**
     * Merge this style with another, with the other taking precedence
     */
    fun merge(other: StyleProperties): StyleProperties = StyleProperties(
        fontWeight = other.fontWeight ?: fontWeight,
        fontStyle = other.fontStyle ?: fontStyle,
        textDecoration = mergeTextDecoration(textDecoration, other.textDecoration),
        color = other.color ?: color,
        fontSize = other.fontSize ?: fontSize,
        baselineShift = other.baselineShift ?: baselineShift,
        letterSpacing = other.letterSpacing ?: letterSpacing,
        background = other.background ?: background
    )

    /**
     * Convert to Compose SpanStyle
     */
    fun toSpanStyle(): SpanStyle = SpanStyle(
        fontWeight = fontWeight,
        fontStyle = fontStyle,
        textDecoration = textDecoration,
        color = color ?: Color.Unspecified,
        fontSize = fontSize ?: TextUnit.Unspecified,
        baselineShift = baselineShift,
        letterSpacing = letterSpacing ?: TextUnit.Unspecified,
        background = background ?: Color.Unspecified
    )

    private fun mergeTextDecoration(
        current: TextDecoration?,
        new: TextDecoration?
    ): TextDecoration? = when {
        current == null -> new
        new == null -> current
        else -> TextDecoration.combine(listOf(current, new))
    }

    companion object {
        val Empty = StyleProperties()
    }
}

/**
 * Parses color from various formats: #RGB, #RRGGBB, rgb(r,g,b), named colors
 */
fun parseColor(colorString: String): Color? {
    val trimmed = colorString.trim().lowercase()

    // Named colors
    namedColors[trimmed]?.let { return it }

    // Hex colors
    if (trimmed.startsWith('#')) {
        return parseHexColor(trimmed.substring(1))
    }

    // rgb() or rgba()
    if (trimmed.startsWith("rgb")) {
        return parseRgbColor(trimmed)
    }

    return null
}

private fun parseHexColor(hex: String): Color? {
    return try {
        when (hex.length) {
            3 -> {
                // #RGB -> #RRGGBB
                val r = hex[0].toString().repeat(2).toInt(16)
                val g = hex[1].toString().repeat(2).toInt(16)
                val b = hex[2].toString().repeat(2).toInt(16)
                Color(r, g, b)
            }
            6 -> {
                val r = hex.substring(0, 2).toInt(16)
                val g = hex.substring(2, 4).toInt(16)
                val b = hex.substring(4, 6).toInt(16)
                Color(r, g, b)
            }
            8 -> {
                val a = hex.substring(0, 2).toInt(16)
                val r = hex.substring(2, 4).toInt(16)
                val g = hex.substring(4, 6).toInt(16)
                val b = hex.substring(6, 8).toInt(16)
                Color(r, g, b, a)
            }
            else -> null
        }
    } catch (e: NumberFormatException) {
        null
    }
}

private fun parseRgbColor(rgb: String): Color? {
    val values = rgb.substringAfter('(').substringBefore(')').split(',')
    return try {
        when (values.size) {
            3 -> Color(
                red = values[0].trim().toInt(),
                green = values[1].trim().toInt(),
                blue = values[2].trim().toInt()
            )
            4 -> Color(
                red = values[0].trim().toInt(),
                green = values[1].trim().toInt(),
                blue = values[2].trim().toInt(),
                alpha = (values[3].trim().toFloat() * 255).toInt()
            )
            else -> null
        }
    } catch (e: Exception) {
        null
    }
}

private val namedColors = mapOf(
    "black" to Color.Black,
    "white" to Color.White,
    "red" to Color.Red,
    "green" to Color.Green,
    "blue" to Color.Blue,
    "yellow" to Color.Yellow,
    "cyan" to Color.Cyan,
    "magenta" to Color.Magenta,
    "gray" to Color.Gray,
    "grey" to Color.Gray,
    "darkgray" to Color.DarkGray,
    "darkgrey" to Color.DarkGray,
    "lightgray" to Color.LightGray,
    "lightgrey" to Color.LightGray,
    "transparent" to Color.Transparent
)

/**
 * Parses font size from CSS values (px, em, rem, pt)
 */
fun parseFontSize(sizeString: String): TextUnit? {
    val trimmed = sizeString.trim().lowercase()
    return try {
        when {
            trimmed.endsWith("px") -> trimmed.removeSuffix("px").toFloat().sp
            trimmed.endsWith("sp") -> trimmed.removeSuffix("sp").toFloat().sp
            trimmed.endsWith("em") -> (trimmed.removeSuffix("em").toFloat() * 16).sp
            trimmed.endsWith("rem") -> (trimmed.removeSuffix("rem").toFloat() * 16).sp
            trimmed.endsWith("pt") -> (trimmed.removeSuffix("pt").toFloat() * 1.33f).sp
            else -> trimmed.toFloatOrNull()?.sp
        }
    } catch (e: NumberFormatException) {
        null
    }
}
