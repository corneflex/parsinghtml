package com.corneflex.htmlparser.handlers

import com.corneflex.htmlparser.models.HtmlNode
import com.corneflex.htmlparser.models.StyleProperties

/**
 * Interface for handling specific HTML tags
 */
fun interface TagHandler {
    /**
     * Compute styles for this tag based on element
     */
    fun computeStyle(element: HtmlNode.Element): StyleProperties
}

/**
 * Result of processing an element
 */
sealed class ElementProcessResult {
    object None : ElementProcessResult()
    data class Link(val url: String) : ElementProcessResult()
    data class Custom(val data: Map<String, Any>) : ElementProcessResult()
}

/**
 * Extended tag handler that can process elements
 */
interface ProcessingTagHandler : TagHandler {
    fun processElement(element: HtmlNode.Element): ElementProcessResult = ElementProcessResult.None
}

/**
 * Simple tag handler creation with lambda
 */
inline fun tag(crossinline style: (HtmlNode.Element) -> StyleProperties): TagHandler =
    TagHandler { style(it) }

/**
 * Processing tag handler with both style and processing logic
 */
inline fun processingTag(
    crossinline style: (HtmlNode.Element) -> StyleProperties,
    crossinline process: (HtmlNode.Element) -> ElementProcessResult = { ElementProcessResult.None }
): ProcessingTagHandler = object : ProcessingTagHandler {
    override fun computeStyle(element: HtmlNode.Element) = style(element)
    override fun processElement(element: HtmlNode.Element) = process(element)
}

/**
 * Create a simple style-only handler
 */
operator fun StyleProperties.invoke() = tag { this }
