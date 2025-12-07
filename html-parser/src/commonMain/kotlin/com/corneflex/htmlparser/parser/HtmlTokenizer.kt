package com.corneflex.htmlparser.parser

/**
 * Token types produced by the HTML tokenizer
 */
sealed class Token {
    data class OpenTag(val name: String, val attributes: Map<String, String>) : Token()
    data class CloseTag(val name: String) : Token()
    data class SelfClosingTag(val name: String, val attributes: Map<String, String>) : Token()
    data class Text(val content: String) : Token()
    data class Comment(val content: String) : Token()
}

/**
 * Tokenizes HTML string into a sequence of tokens
 * Implements Single Responsibility Principle - only handles tokenization
 */
class HtmlTokenizer(private val html: String) {
    private var position = 0

    /**
     * Tokenize the entire HTML string
     */
    fun tokenize(): List<Token> {
        val tokens = mutableListOf<Token>()
        while (position < html.length) {
            when {
                peek() == '<' -> {
                    tokens.add(parseTag())
                }
                else -> {
                    val text = parseText()
                    if (text.isNotEmpty()) {
                        tokens.add(Token.Text(text))
                    }
                }
            }
        }
        return tokens
    }

    private fun parseTag(): Token {
        consume('<')

        // Check for comment
        if (peek(3) == "!--") {
            return parseComment()
        }

        // Check for closing tag
        val isClosing = peek() == '/'
        if (isClosing) {
            consume('/')
        }

        val tagName = parseTagName()

        skipWhitespace()

        // Parse attributes (only for opening tags)
        val attributes = if (!isClosing) parseAttributes() else emptyMap()

        skipWhitespace()

        // Check for self-closing tag
        val isSelfClosing = peek() == '/'
        if (isSelfClosing) {
            consume('/')
        }

        consume('>')

        return when {
            isClosing -> Token.CloseTag(tagName)
            isSelfClosing -> Token.SelfClosingTag(tagName, attributes)
            else -> Token.OpenTag(tagName, attributes)
        }
    }

    private fun parseComment(): Token {
        consume("!--")
        val content = StringBuilder()
        while (position < html.length && peek(3) != "-->") {
            content.append(html[position++])
        }
        consume("-->")
        return Token.Comment(content.toString())
    }

    private fun parseTagName(): String {
        val name = StringBuilder()
        while (position < html.length && html[position].isLetterOrDigit()) {
            name.append(html[position++])
        }
        return name.toString().lowercase()
    }

    private fun parseAttributes(): Map<String, String> {
        val attributes = mutableMapOf<String, String>()

        while (position < html.length && peek() != '>' && peek() != '/') {
            skipWhitespace()

            if (peek() == '>' || peek() == '/') break

            val name = parseAttributeName()
            skipWhitespace()

            if (peek() == '=') {
                consume('=')
                skipWhitespace()
                val value = parseAttributeValue()
                attributes[name.lowercase()] = value
            } else {
                // Boolean attribute
                attributes[name.lowercase()] = ""
            }

            skipWhitespace()
        }

        return attributes
    }

    private fun parseAttributeName(): String {
        val name = StringBuilder()
        while (position < html.length && html[position].let { it.isLetterOrDigit() || it == '-' || it == '_' }) {
            name.append(html[position++])
        }
        return name.toString()
    }

    private fun parseAttributeValue(): String {
        return when (peek()) {
            '"' -> parseQuotedValue('"')
            '\'' -> parseQuotedValue('\'')
            else -> parseUnquotedValue()
        }
    }

    private fun parseQuotedValue(quote: Char): String {
        consume(quote)
        val value = StringBuilder()
        while (position < html.length && peek() != quote) {
            value.append(html[position++])
        }
        if (position < html.length) {
            consume(quote)
        }
        return decodeHtmlEntities(value.toString())
    }

    private fun parseUnquotedValue(): String {
        val value = StringBuilder()
        while (position < html.length && !peek().isWhitespace() && peek() != '>') {
            value.append(html[position++])
        }
        return decodeHtmlEntities(value.toString())
    }

    private fun parseText(): String {
        val text = StringBuilder()
        while (position < html.length && peek() != '<') {
            text.append(html[position++])
        }
        return decodeHtmlEntities(text.toString())
    }

    private fun skipWhitespace() {
        while (position < html.length && html[position].isWhitespace()) {
            position++
        }
    }

    private fun peek(length: Int = 1): String {
        if (position >= html.length) return ""
        val end = minOf(position + length, html.length)
        return html.substring(position, end)
    }

    private fun peek(): Char {
        return if (position < html.length) html[position] else '\u0000'
    }

    private fun consume(char: Char) {
        if (position < html.length && html[position] == char) {
            position++
        }
    }

    private fun consume(str: String) {
        if (peek(str.length) == str) {
            position += str.length
        }
    }

    /**
     * Decode common HTML entities
     */
    private fun decodeHtmlEntities(text: String): String {
        var result = text
        htmlEntities.forEach { (entity, char) ->
            result = result.replace(entity, char)
        }
        return result
    }

    companion object {
        private val htmlEntities = mapOf(
            "&nbsp;" to "\u00A0",
            "&lt;" to "<",
            "&gt;" to ">",
            "&amp;" to "&",
            "&quot;" to "\"",
            "&apos;" to "'",
            "&copy;" to "©",
            "&reg;" to "®",
            "&trade;" to "™",
            "&euro;" to "€",
            "&pound;" to "£",
            "&yen;" to "¥",
            "&cent;" to "¢",
            "&sect;" to "§",
            "&deg;" to "°",
            "&plusmn;" to "±",
            "&times;" to "×",
            "&divide;" to "÷",
            "&mdash;" to "—",
            "&ndash;" to "–",
            "&laquo;" to "«",
            "&raquo;" to "»",
            "&hellip;" to "…",
            "&prime;" to "′",
            "&Prime;" to "″",
            "&lsaquo;" to "‹",
            "&rsaquo;" to "›",
            "&oline;" to "‾",
            "&frasl;" to "⁄",
            "&lsquo;" to "'",
            "&rsquo;" to "'",
            "&sbquo;" to "‚",
            "&ldquo;" to """,
            "&rdquo;" to """,
            "&bdquo;" to "„",
            "&dagger;" to "†",
            "&Dagger;" to "‡",
            "&bull;" to "•",
            "&ldquo;" to "“",
            "&rdquo;" to "”",
            "&lsaquo;" to "“",
            "&rsaquo;" to "”"
        )
    }
}
