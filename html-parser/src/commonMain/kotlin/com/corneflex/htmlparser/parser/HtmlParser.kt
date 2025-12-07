package com.corneflex.htmlparser.parser

import com.corneflex.htmlparser.models.HtmlNode

/**
 * Parses HTML tokens into a tree structure
 */
class HtmlParser {
    fun parse(html: String): List<HtmlNode> {
        val tokens = HtmlTokenizer(html).tokenize()
        val stack = mutableListOf<ElementContext>()
        val nodes = mutableListOf<HtmlNode>()

        tokens.forEach { token ->
            when (token) {
                is Token.Text ->
                    stack.lastOrNull()?.children?.add(HtmlNode.Text(token.content))
                        ?: nodes.add(HtmlNode.Text(token.content))

                is Token.OpenTag ->
                    stack.add(ElementContext(token.name, token.attributes))

                is Token.CloseTag -> {
                    stack.lastOrNull()?.takeIf { it.tag == token.name }?.let { context ->
                        stack.removeAt(stack.lastIndex)
                        val element = context.toElement()
                        stack.lastOrNull()?.children?.add(element) ?: nodes.add(element)
                    }
                }

                is Token.SelfClosingTag -> {
                    val element = HtmlNode.Element(token.name, token.attributes, emptyList())
                    stack.lastOrNull()?.children?.add(element) ?: nodes.add(element)
                }

                is Token.Comment -> { /* Ignore */ }
            }
        }

        // Auto-close remaining tags
        while (stack.isNotEmpty()) {
            val context = stack.removeAt(stack.lastIndex)
            val element = context.toElement()
            stack.lastOrNull()?.children?.add(element) ?: nodes.add(element)
        }

        return nodes
    }

    private data class ElementContext(
        val tag: String,
        val attributes: Map<String, String>,
        val children: MutableList<HtmlNode> = mutableListOf()
    ) {
        fun toElement() = HtmlNode.Element(tag, attributes, children)
    }
}
