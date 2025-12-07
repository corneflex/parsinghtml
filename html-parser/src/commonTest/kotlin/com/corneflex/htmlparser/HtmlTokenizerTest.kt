package com.corneflex.htmlparser

import com.corneflex.htmlparser.parser.HtmlTokenizer
import com.corneflex.htmlparser.parser.Token
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HtmlTokenizerTest {

    @Test
    fun testSimpleText() {
        val html = "Hello World"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(1, tokens.size)
        assertTrue(tokens[0] is Token.Text)
        assertEquals("Hello World", (tokens[0] as Token.Text).content)
    }

    @Test
    fun testSingleOpenTag() {
        val html = "<b>Bold</b>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(3, tokens.size)
        assertTrue(tokens[0] is Token.OpenTag)
        assertTrue(tokens[1] is Token.Text)
        assertTrue(tokens[2] is Token.CloseTag)
    }

    @Test
    fun testSelfClosingTag() {
        val html = "<br/>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(1, tokens.size)
        assertTrue(tokens[0] is Token.SelfClosingTag)
        assertEquals("br", (tokens[0] as Token.SelfClosingTag).name)
    }

    @Test
    fun testTagWithAttributes() {
        val html = "<a href=\"http://example.com\">Link</a>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("a", openTag.name)
        assertEquals("http://example.com", openTag.attributes["href"])
    }

    @Test
    fun testTagWithMultipleAttributes() {
        val html = "<span class=\"highlight\" id=\"main\" data-value=\"123\">Text</span>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("span", openTag.name)
        assertEquals("highlight", openTag.attributes["class"])
        assertEquals("main", openTag.attributes["id"])
        assertEquals("123", openTag.attributes["data-value"])
    }

    @Test
    fun testSingleQuoteAttributes() {
        val html = "<a href='http://example.com'>Link</a>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("http://example.com", openTag.attributes["href"])
    }

    @Test
    fun testUnquotedAttributes() {
        val html = "<input type=text>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("text", openTag.attributes["type"])
    }

    @Test
    fun testComment() {
        val html = "<!-- This is a comment --><p>Text</p>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.Comment)
        assertEquals(" This is a comment ", (tokens[0] as Token.Comment).content)
    }

    @Test
    fun testHtmlEntitiesInText() {
        val html = "&nbsp;&lt;&gt;&amp;"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(1, tokens.size)
        assertTrue(tokens[0] is Token.Text)
        assertEquals("\u00A0<>&", (tokens[0] as Token.Text).content)
    }

    @Test
    fun testHtmlEntitiesInAttributes() {
        val html = "<a title=\"A &amp; B\">Link</a>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("A & B", openTag.attributes["title"])
    }

    @Test
    fun testNestedTags() {
        val html = "<b><i>Text</i></b>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(5, tokens.size)
        assertTrue(tokens[0] is Token.OpenTag && (tokens[0] as Token.OpenTag).name == "b")
        assertTrue(tokens[1] is Token.OpenTag && (tokens[1] as Token.OpenTag).name == "i")
        assertTrue(tokens[2] is Token.Text)
        assertTrue(tokens[3] is Token.CloseTag && (tokens[3] as Token.CloseTag).name == "i")
        assertTrue(tokens[4] is Token.CloseTag && (tokens[4] as Token.CloseTag).name == "b")
    }

    @Test
    fun testEmptyTag() {
        val html = "<b></b>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(2, tokens.size)
        assertTrue(tokens[0] is Token.OpenTag)
        assertTrue(tokens[1] is Token.CloseTag)
    }

    @Test
    fun testTagCaseInsensitivity() {
        val html = "<B>Bold</B>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        assertEquals("b", (tokens[0] as Token.OpenTag).name)
    }

    @Test
    fun testAttributeNameCaseInsensitivity() {
        val html = "<a HREF=\"http://example.com\">Link</a>"
        val tokens = HtmlTokenizer(html).tokenize()

        assertTrue(tokens[0] is Token.OpenTag)
        val openTag = tokens[0] as Token.OpenTag
        assertEquals("http://example.com", openTag.attributes["href"])
    }


    @Test
    fun testQuotedHtmlEntities() {
        val html = "&laquo;quote&raquo;"
        val tokens = HtmlTokenizer(html).tokenize()

        assertEquals(1, tokens.size)
        assertTrue(tokens[0] is Token.Text)
        assertEquals("«quote»", (tokens[0] as Token.Text).content)
    }
}
