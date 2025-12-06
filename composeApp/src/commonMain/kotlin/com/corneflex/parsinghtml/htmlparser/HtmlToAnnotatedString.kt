package com.corneflex.parsinghtml.htmlparser

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.corneflex.parsinghtml.htmlparser.config.HtmlParserConfig
import com.corneflex.parsinghtml.htmlparser.handlers.ElementProcessResult
import com.corneflex.parsinghtml.htmlparser.models.HtmlNode
import com.corneflex.parsinghtml.htmlparser.models.StyleProperties
import com.corneflex.parsinghtml.htmlparser.parser.HtmlParser

/**
 * Converts HTML to AnnotatedString
 * Implements Dependency Inversion Principle - depends on abstractions (HtmlParserConfig)
 */
class HtmlToAnnotatedString(
    private val config: HtmlParserConfig = HtmlParserConfig.createDefault()
) {
    private val parser = HtmlParser()

    /**
     * Convert HTML string to AnnotatedString
     */
    fun convert(html: String): AnnotatedString {
        val nodes = parser.parse(html)
        return buildAnnotatedString {
            processNodes(nodes, StyleProperties.Empty)
        }
    }

    private fun AnnotatedString.Builder.processNodes(
        nodes: List<HtmlNode>,
        parentStyle: StyleProperties
    ) {
        nodes.forEach { node ->
            processNode(node, parentStyle)
        }
    }

    private fun AnnotatedString.Builder.processNode(
        node: HtmlNode,
        parentStyle: StyleProperties
    ) {
        when (node) {
            is HtmlNode.Text -> {
                append(node.content)
            }

            is HtmlNode.Element -> {
                processElement(node, parentStyle)
            }
        }
    }

    private fun AnnotatedString.Builder.processElement(
        element: HtmlNode.Element,
        parentStyle: StyleProperties
    ) {
        // Handle line breaks specially
        if (element.tag == "br") {
            append("\n")
            return
        }

        // Get handler for this tag
        val handler = config.getHandler(element.tag)

        // Compute style
        val elementStyle = if (handler != null) {
            handler.computeStyle(element)
        } else {
            config.getUnknownTagHandler()?.invoke(element.tag, element) ?: StyleProperties.Empty
        }

        // Merge with parent style
        val mergedStyle = parentStyle.merge(elementStyle)

        // Process element result (e.g., links)
        val processResult = handler?.processElement(element) ?: ElementProcessResult.None

        // Apply style and process children
        val startIndex = length

        processNodes(element.children, mergedStyle)

        val endIndex = length

        // Only apply style if we added text
        if (endIndex > startIndex) {
            // Apply span style
            if (elementStyle != StyleProperties.Empty) {
                addStyle(
                    style = mergedStyle.toSpanStyle(),
                    start = startIndex,
                    end = endIndex
                )
            }

            // Handle links
            if (processResult is ElementProcessResult.Link) {
                val linkClickHandler = config.getLinkClickHandler()
                if (linkClickHandler != null) {
                    addLink(
                        clickable = LinkAnnotation.Clickable(
                            tag = "URL",
                            linkInteractionListener = {
                                linkClickHandler(processResult.url)
                            }
                        ),
                        start = startIndex,
                        end = endIndex
                    )
                } else {
                    // Default behavior: add URL annotation without click handler
                    addLink(
                        url = LinkAnnotation.Url(processResult.url),
                        start = startIndex,
                        end = endIndex
                    )
                }
            }
        }
    }
}

/**
 * Extension function to convert HTML string to AnnotatedString
 */
fun String.fromHtml(config: HtmlParserConfig = HtmlParserConfig.createDefault()): AnnotatedString {
    return HtmlToAnnotatedString(config).convert(this)
}

/**
 * Extension function with configuration block
 */
fun String.fromHtml(block: com.corneflex.parsinghtml.htmlparser.config.HtmlParserConfigBuilder.() -> Unit): AnnotatedString {
    val config = com.corneflex.parsinghtml.htmlparser.config.htmlParserConfig(block)
    return HtmlToAnnotatedString(config).convert(this)
}
