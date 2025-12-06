package com.corneflex.parsinghtml.htmlparser.models

/**
 * Represents a node in the parsed HTML tree
 */
sealed class HtmlNode {
    /**
     * A text node containing plain text content
     */
    data class Text(val content: String) : HtmlNode()

    /**
     * An element node representing an HTML tag with attributes and children
     */
    data class Element(
        val tag: String,
        val attributes: Map<String, String> = emptyMap(),
        val children: List<HtmlNode> = emptyList()
    ) : HtmlNode() {
        val styles: Map<String, String> by lazy {
            attributes["style"]?.let { parseInlineStyles(it) } ?: emptyMap()
        }

        private fun parseInlineStyles(style: String): Map<String, String> {
            return style.split(';')
                .mapNotNull { declaration ->
                    val parts = declaration.split(':', limit = 2)
                    if (parts.size == 2) {
                        parts[0].trim() to parts[1].trim()
                    } else null
                }
                .toMap()
        }
    }
}
