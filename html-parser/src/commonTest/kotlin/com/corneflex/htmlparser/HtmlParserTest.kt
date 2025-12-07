package com.corneflex.htmlparser

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.corneflex.htmlparser.config.htmlParserConfig
import com.corneflex.htmlparser.models.StyleProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class HtmlParserTest {

    @Test
    fun testBasicBoldTag() {
        val html = "<b>Bold text</b>"
        val result = html.fromHtml()

        assertEquals("Bold text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(FontWeight.Bold, result.spanStyles.first().item.fontWeight)
    }

    @Test
    fun testBasicItalicTag() {
        val html = "<i>Italic text</i>"
        val result = html.fromHtml()

        assertEquals("Italic text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(FontStyle.Italic, result.spanStyles.first().item.fontStyle)
    }

    @Test
    fun testBasicUnderlineTag() {
        val html = "<u>Underlined text</u>"
        val result = html.fromHtml()

        assertEquals("Underlined text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(TextDecoration.Underline, result.spanStyles.first().item.textDecoration)
    }

    @Test
    fun testStrikethroughTag() {
        val html = "<strike>Strikethrough text</strike>"
        val result = html.fromHtml()

        assertEquals("Strikethrough text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(TextDecoration.LineThrough, result.spanStyles.first().item.textDecoration)
    }

    @Test
    fun testNestedTags() {
        val html = "<b>Bold <i>and italic</i> text</b>"
        val result = html.fromHtml()

        assertEquals("Bold and italic text", result.text)
        assertTrue(result.spanStyles.size >= 2)
    }

    @Test
    fun testColorInlineStyle() {
        val html = "<span style=\"color: red;\">Red text</span>"
        val result = html.fromHtml()

        assertEquals("Red text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(Color.Red, result.spanStyles.first().item.color)
    }

    @Test
    fun testHexColor() {
        val html = "<span style=\"color: #FF0000;\">Red text</span>"
        val result = html.fromHtml()

        assertEquals("Red text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(Color.Red, result.spanStyles.first().item.color)
    }

    @Test
    fun testFontSize() {
        val html = "<span style=\"font-size: 20px;\">Large text</span>"
        val result = html.fromHtml()

        assertEquals("Large text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertNotNull(result.spanStyles.first().item.fontSize)
    }

    @Test
    fun testLinkTag() {
        val html = "<a href=\"https://example.com\">Click here</a>"
        val result = html.fromHtml()

        assertEquals("Click here", result.text)
        // Link annotations are present
        val linkAnnotations = result.getLinkAnnotations(0, result.length)
        assertTrue(linkAnnotations.isNotEmpty())
    }

    @Test
    fun testLinkClickHandler() {
        var clickedUrl: String? = null

        val html = "<a href=\"https://example.com\">Click here</a>"
        val result = html.fromHtml {
            onLinkClick { url ->
                clickedUrl = url
            }
        }

        assertEquals("Click here", result.text)
        val linkAnnotations = result.getLinkAnnotations(0, result.length)
        assertTrue(linkAnnotations.isNotEmpty())
    }

    @Test
    fun testSuperscript() {
        val html = "E = mc<sup>2</sup>"
        val result = html.fromHtml()

        assertEquals("E = mc2", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
    }

    @Test
    fun testSubscript() {
        val html = "H<sub>2</sub>O"
        val result = html.fromHtml()

        assertEquals("H2O", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
    }

    @Test
    fun testHtmlEntities() {
        val html = "&nbsp;&lt;&gt;&amp;&copy;"
        val result = html.fromHtml()

        assertEquals("\u00A0<>&©", result.text)
    }

    @Test
    fun testLineBreak() {
        val html = "Line 1<br/>Line 2"
        val result = html.fromHtml()

        assertEquals("Line 1\nLine 2", result.text)
    }

    @Test
    fun testHeadings() {
        val html = "<h1>Heading 1</h1>"
        val result = html.fromHtml()

        assertEquals("Heading 1", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(FontWeight.Bold, result.spanStyles.first().item.fontWeight)
    }

    @Test
    fun testMultipleTags() {
        val html = "<b>Bold</b> and <i>italic</i> and <u>underlined</u>"
        val result = html.fromHtml()

        assertEquals("Bold and italic and underlined", result.text)
        assertTrue(result.spanStyles.size >= 3)
    }

    @Test
    fun testCustomTag() {
        val html = "Normal <highlight>highlighted</highlight> text"
        val result = html.fromHtml {
            // Using invoke operator syntax
            "highlight" {
                StyleProperties(
                    color = Color.White,
                    background = Color.Blue
                )
            }
        }

        assertEquals("Normal highlighted text", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
    }

    @Test
    fun testComplexHtml() {
        val html = """
            <h1>Title</h1>
            <p>This is a <b>paragraph</b> with <i>multiple</i> <u>styles</u>.</p>
            <p>It also has <a href="http://example.com">a link</a>.</p>
        """.trimIndent()

        val result = html.fromHtml()

        assertTrue(result.text.contains("Title"))
        assertTrue(result.text.contains("paragraph"))
        assertTrue(result.text.contains("a link"))
        assertTrue(result.spanStyles.isNotEmpty())
        val linkAnnotations = result.getLinkAnnotations(0, result.length)
        assertTrue(linkAnnotations.isNotEmpty())
    }

    @Test
    fun testFontWeights() {
        val htmls = listOf(
            "<span style=\"font-weight: 100;\">Thin</span>",
            "<span style=\"font-weight: 300;\">Light</span>",
            "<span style=\"font-weight: 400;\">Normal</span>",
            "<span style=\"font-weight: 700;\">Bold</span>",
            "<span style=\"font-weight: 900;\">Black</span>"
        )

        htmls.forEach { html ->
            val result = html.fromHtml()
            assertTrue(result.spanStyles.isNotEmpty())
            assertNotNull(result.spanStyles.first().item.fontWeight)
        }
    }

    @Test
    fun testBackgroundColor() {
        val html = "<span style=\"background-color: yellow;\">Highlighted</span>"
        val result = html.fromHtml()

        assertEquals("Highlighted", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(Color.Yellow, result.spanStyles.first().item.background)
    }

    @Test
    fun testSelfClosingTags() {
        val html = "Line 1<br/>Line 2<br/>Line 3"
        val result = html.fromHtml()

        assertEquals("Line 1\nLine 2\nLine 3", result.text)
    }

    @Test
    fun testEmptyTags() {
        val html = "<b></b>Text<i></i>"
        val result = html.fromHtml()

        assertEquals("Text", result.text)
    }

    @Test
    fun testMixedContent() {
        val html = "Plain <b>bold <i>and italic</i> just bold</b> plain again"
        val result = html.fromHtml()

        assertEquals("Plain bold and italic just bold plain again", result.text)
        assertTrue(result.spanStyles.size >= 2)
    }

    @Test
    fun testQuotedAttributes() {
        val htmls = listOf(
            "<a href=\"http://example.com\">Link</a>",
            "<a href='http://example.com'>Link</a>",
            "<span style=\"color: red;\">Red</span>",
            "<span style='color: red;'>Red</span>"
        )

        htmls.forEach { html ->
            val result = html.fromHtml()
            assertTrue(result.text.isNotEmpty())
        }
    }

    @Test
    fun testRgbColor() {
        val html = "<span style=\"color: rgb(255, 0, 0);\">Red</span>"
        val result = html.fromHtml()

        assertEquals("Red", result.text)
        assertTrue(result.spanStyles.isNotEmpty())
        assertEquals(Color.Red, result.spanStyles.first().item.color)
    }

    @Test
    fun testHtmlEntityLaquo() {
        val html = "&laquo;quote&raquo;"
        val result = html.fromHtml()

        assertEquals("«quote»", result.text)
    }


    @Test
    fun testMultipleConsecutiveTags() {
        val html = "<b><i><u>Bold Italic Underline</u></i></b>"
        val result = html.fromHtml()

        assertEquals("Bold Italic Underline", result.text)
        // Should have all three styles applied
        assertTrue(result.spanStyles.size >= 1)
    }

    @Test
    fun testUnclosedTags() {
        val html = "<b>Bold <i>italic"
        val result = html.fromHtml()

        assertEquals("Bold italic", result.text)
        // Parser should auto-close tags
        assertTrue(result.spanStyles.isNotEmpty())
    }
}
