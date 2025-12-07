package com.corneflex.htmlparser

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.corneflex.htmlparser.models.StyleProperties
import com.corneflex.htmlparser.models.parseColor
import com.corneflex.htmlparser.models.parseFontSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class StylePropertiesTest {

    @Test
    fun testMergeStyles() {
        val base = StyleProperties(fontWeight = FontWeight.Bold)
        val override = StyleProperties(fontStyle = FontStyle.Italic)
        val merged = base.merge(override)

        assertEquals(FontWeight.Bold, merged.fontWeight)
        assertEquals(FontStyle.Italic, merged.fontStyle)
    }

    @Test
    fun testMergeStylesWithOverride() {
        val base = StyleProperties(fontWeight = FontWeight.Bold, color = Color.Red)
        val override = StyleProperties(fontWeight = FontWeight.Light, fontSize = 16f.sp)
        val merged = base.merge(override)

        assertEquals(FontWeight.Light, merged.fontWeight)
        assertEquals(Color.Red, merged.color)
        assertNotNull(merged.fontSize)
    }

    @Test
    fun testParseNamedColors() {
        assertEquals(Color.Red, parseColor("red"))
        assertEquals(Color.Blue, parseColor("blue"))
        assertEquals(Color.Green, parseColor("green"))
        assertEquals(Color.Black, parseColor("black"))
        assertEquals(Color.White, parseColor("white"))
        assertEquals(Color.Gray, parseColor("gray"))
        assertEquals(Color.Gray, parseColor("grey"))
    }

    @Test
    fun testParseHexColors() {
        assertEquals(Color(255, 0, 0), parseColor("#FF0000"))
        assertEquals(Color(0, 255, 0), parseColor("#00FF00"))
        assertEquals(Color(0, 0, 255), parseColor("#0000FF"))
        assertEquals(Color(255, 255, 255), parseColor("#FFFFFF"))
        assertEquals(Color(0, 0, 0), parseColor("#000000"))
    }

    @Test
    fun testParseShortHexColors() {
        assertEquals(Color(255, 0, 0), parseColor("#F00"))
        assertEquals(Color(0, 255, 0), parseColor("#0F0"))
        assertEquals(Color(0, 0, 255), parseColor("#00F"))
        assertEquals(Color(255, 255, 255), parseColor("#FFF"))
    }

    @Test
    fun testParseRgbColors() {
        assertEquals(Color(255, 0, 0), parseColor("rgb(255, 0, 0)"))
        assertEquals(Color(0, 255, 0), parseColor("rgb(0, 255, 0)"))
        assertEquals(Color(0, 0, 255), parseColor("rgb(0, 0, 255)"))
    }

    @Test
    fun testParseInvalidColors() {
        assertNull(parseColor("invalid"))
        assertNull(parseColor("#GGGGGG"))
    }

    @Test
    fun testParseFontSizePx() {
        val size = parseFontSize("16px")
        assertNotNull(size)
    }

    @Test
    fun testParseFontSizeSp() {
        val size = parseFontSize("20sp")
        assertNotNull(size)
    }

    @Test
    fun testParseFontSizeEm() {
        val size = parseFontSize("1.5em")
        assertNotNull(size)
    }


    @Test
    fun testParseFontSizePt() {
        val size = parseFontSize("12pt")
        assertNotNull(size)
    }

    @Test
    fun testMergeTextDecorations() {
        val base = StyleProperties(textDecoration = TextDecoration.Underline)
        val override = StyleProperties(textDecoration = TextDecoration.LineThrough)
        val merged = base.merge(override)

        // Should combine decorations
        assertNotNull(merged.textDecoration)
    }

    @Test
    fun testToSpanStyle() {
        val props = StyleProperties(
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            textDecoration = TextDecoration.Underline,
            color = Color.Red
        )

        val spanStyle = props.toSpanStyle()

        assertEquals(FontWeight.Bold, spanStyle.fontWeight)
        assertEquals(FontStyle.Italic, spanStyle.fontStyle)
        assertEquals(TextDecoration.Underline, spanStyle.textDecoration)
        assertEquals(Color.Red, spanStyle.color)
    }

    @Test
    fun testEmptyStyleProperties() {
        val empty = StyleProperties.Empty

        assertNull(empty.fontWeight)
        assertNull(empty.fontStyle)
        assertNull(empty.textDecoration)
        assertNull(empty.color)
        assertNull(empty.fontSize)
    }
}

private val Float.sp: androidx.compose.ui.unit.TextUnit
    get() = androidx.compose.ui.unit.TextUnit(this, androidx.compose.ui.unit.TextUnitType.Sp)
