package com.corneflex.parsinghtml.htmlparser.parser

import com.corneflex.parsinghtml.htmlparser.models.HtmlNode

/**
 * Parses HTML tokens into a tree structure
 * Implements Single Responsibility Principle - only handles parsing logic
 */
class HtmlParser {
    /**
     * Parse HTML string into a tree of HtmlNodes
     */
    fun parse(html: String): List<HtmlNode> {
        val tokens = HtmlTokenizer(html).tokenize()
        return parseTokens(tokens)
    }

    private fun parseTokens(tokens: List<Token>): List<HtmlNode> {
        val nodes = mutableListOf<HtmlNode>()
        val stack = mutableListOf<ElementContext>()
        var currentIndex = 0

        while (currentIndex < tokens.size) {
            when (val token = tokens[currentIndex]) {
                is Token.Text -> {
                    val textNode = HtmlNode.Text(token.content)
                    if (stack.isNotEmpty()) {
                        stack.last().children.add(textNode)
                    } else {
                        nodes.add(textNode)
                    }
                }

                is Token.OpenTag -> {
                    stack.add(ElementContext(token.name, token.attributes))
                }

                is Token.CloseTag -> {
                    if (stack.isNotEmpty() && stack.last().tag == token.name) {
                        val context = stack.removeAt(stack.lastIndex)
                        val element = HtmlNode.Element(
                            tag = context.tag,
                            attributes = context.attributes,
                            children = context.children
                        )
                        if (stack.isNotEmpty()) {
                            stack.last().children.add(element)
                        } else {
                            nodes.add(element)
                        }
                    }
                    // Ignore mismatched closing tags
                }

                is Token.SelfClosingTag -> {
                    val element = HtmlNode.Element(
                        tag = token.name,
                        attributes = token.attributes,
                        children = emptyList()
                    )
                    if (stack.isNotEmpty()) {
                        stack.last().children.add(element)
                    } else {
                        nodes.add(element)
                    }
                }

                is Token.Comment -> {
                    // Ignore comments
                }
            }
            currentIndex++
        }

        // Close any remaining open tags
        while (stack.isNotEmpty()) {
            val context = stack.removeAt(stack.lastIndex)
            val element = HtmlNode.Element(
                tag = context.tag,
                attributes = context.attributes,
                children = context.children
            )
            if (stack.isNotEmpty()) {
                stack.last().children.add(element)
            } else {
                nodes.add(element)
            }
        }

        return nodes
    }

    private data class ElementContext(
        val tag: String,
        val attributes: Map<String, String>,
        val children: MutableList<HtmlNode> = mutableListOf()
    )
}
