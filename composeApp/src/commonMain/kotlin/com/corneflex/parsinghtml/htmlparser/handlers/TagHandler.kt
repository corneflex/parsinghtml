package com.corneflex.parsinghtml.htmlparser.handlers

import com.corneflex.parsinghtml.htmlparser.models.HtmlNode
import com.corneflex.parsinghtml.htmlparser.models.StyleProperties

/**
 * Interface for handling specific HTML tags
 * Implements Single Responsibility Principle - each handler handles one tag type
 */
interface TagHandler {
    /**
     * The tag name this handler processes (e.g., "b", "a", "span")
     */
    val tagName: String

    /**
     * Compute styles for this tag based on element attributes and styles
     */
    fun computeStyle(element: HtmlNode.Element): StyleProperties

    /**
     * Process the element and return any special handling result
     * For example, links might return click handler information
     */
    fun processElement(element: HtmlNode.Element): ElementProcessResult = ElementProcessResult.None
}

/**
 * Result of processing an element
 */
sealed class ElementProcessResult {
    object None : ElementProcessResult()
    data class Link(val url: String) : ElementProcessResult()
    data class Custom(val data: Map<String, Any>) : ElementProcessResult()
}
