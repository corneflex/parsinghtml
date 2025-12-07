package com.corneflex.htmlparser

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import com.corneflex.htmlparser.config.HtmlParserConfig
import com.corneflex.htmlparser.config.HtmlParserConfigBuilder
import com.corneflex.htmlparser.config.htmlParserConfig
import com.corneflex.htmlparser.handlers.ElementProcessResult
import com.corneflex.htmlparser.handlers.ProcessingTagHandler
import com.corneflex.htmlparser.models.HtmlNode
import com.corneflex.htmlparser.models.StyleProperties
import com.corneflex.htmlparser.parser.HtmlParser

/**
 * Converts HTML to AnnotatedString
 */
class HtmlToAnnotatedString(private val config: HtmlParserConfig = HtmlParserConfig.createDefault()) {
    private val parser = HtmlParser()

    fun convert(html: String): AnnotatedString = buildAnnotatedString {
        parser.parse(html).forEach { processNode(it, StyleProperties.Empty) }
    }

    private fun AnnotatedString.Builder.processNode(node: HtmlNode, parentStyle: StyleProperties) {
        when (node) {
            is HtmlNode.Text -> append(node.content)
            is HtmlNode.Element -> processElement(node, parentStyle)
        }
    }

    private fun AnnotatedString.Builder.processElement(element: HtmlNode.Element, parentStyle: StyleProperties) {
        if (element.tag == "br") return append("\n")

        val handler = config[element.tag]
        val elementStyle = handler?.computeStyle(element)
            ?: config.getUnknownTagHandler()?.invoke(element.tag, element)
            ?: StyleProperties.Empty

        val mergedStyle = parentStyle.merge(elementStyle)
        val processResult = (handler as? ProcessingTagHandler)?.processElement(element) ?: ElementProcessResult.None

        val startIndex = length
        element.children.forEach { processNode(it, mergedStyle) }
        val endIndex = length

        if (endIndex > startIndex) {
            if (elementStyle != StyleProperties.Empty) {
                addStyle(mergedStyle.toSpanStyle(), startIndex, endIndex)
            }

            if (processResult is ElementProcessResult.Link) {
                addLinkAnnotation(processResult.url, startIndex, endIndex)
            }
        }
    }

    private fun AnnotatedString.Builder.addLinkAnnotation(url: String, start: Int, end: Int) {
        config.getLinkClickHandler()?.let { handler ->
            addLink(
                clickable = LinkAnnotation.Clickable("URL") { handler(url) },
                start = start,
                end = end
            )
        } ?: addLink(
            url = LinkAnnotation.Url(url),
            start = start,
            end = end
        )
    }
}

/**
 * Extension: Convert HTML string to AnnotatedString with default config
 */
fun String.fromHtml(config: HtmlParserConfig = HtmlParserConfig.createDefault()): AnnotatedString =
    HtmlToAnnotatedString(config).convert(this)

/**
 * Extension: Convert HTML string with configuration block
 */
fun String.fromHtml(block: HtmlParserConfigBuilder.() -> Unit): AnnotatedString =
    fromHtml(htmlParserConfig(block))
