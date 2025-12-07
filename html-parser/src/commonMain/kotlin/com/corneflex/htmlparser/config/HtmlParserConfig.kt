package com.corneflex.htmlparser.config

import com.corneflex.htmlparser.handlers.*
import com.corneflex.htmlparser.models.HtmlNode
import com.corneflex.htmlparser.models.StyleProperties

/**
 * Configuration for HTML parser with DSL and operator support
 */
class HtmlParserConfig {
    private val tagHandlers = mutableMapOf<String, TagHandler>()
    private var linkClickHandler: ((String) -> Unit)? = null
    private var unknownTagHandler: ((String, HtmlNode.Element) -> StyleProperties)? = null

    /**
     * Operator: Add tag handler with + operator
     * Usage: config + ("b" to boldHandler)
     */
    operator fun plusAssign(pair: Pair<String, TagHandler>) {
        tagHandlers[pair.first.lowercase()] = pair.second
    }

    /**
     * Operator: Add tag handler and return new config
     * Usage: config + ("b" to boldHandler)
     */
    operator fun plus(pair: Pair<String, TagHandler>) = apply {
        tagHandlers[pair.first.lowercase()] = pair.second
    }

    /**
     * Operator: Add multiple tag handlers
     * Usage: config + mapOf("b" to bold, "i" to italic)
     */
    operator fun plusAssign(handlers: Map<String, TagHandler>) {
        handlers.forEach { (tag, handler) ->
            tagHandlers[tag.lowercase()] = handler
        }
    }

    /**
     * Operator: Get handler for tag
     * Usage: config["b"]
     */
    operator fun get(tagName: String): TagHandler? = tagHandlers[tagName.lowercase()]

    /**
     * Operator: Set handler for tag
     * Usage: config["b"] = boldHandler
     */
    operator fun set(tagName: String, handler: TagHandler) {
        tagHandlers[tagName.lowercase()] = handler
    }

    fun onLinkClick(handler: (String) -> Unit) {
        linkClickHandler = handler
    }

    fun getLinkClickHandler() = linkClickHandler

    fun onUnknownTag(handler: (String, HtmlNode.Element) -> StyleProperties) {
        unknownTagHandler = handler
    }

    fun getUnknownTagHandler() = unknownTagHandler

    fun clear() {
        tagHandlers.clear()
        linkClickHandler = null
        unknownTagHandler = null
    }

    companion object {
        /**
         * Create default configuration with all built-in handlers
         */
        fun createDefault() = HtmlParserConfig().apply {
            this += BuiltInHandlers.allDefaults()
        }
    }
}

/**
 * DSL marker for parser configuration
 */
@DslMarker
annotation class HtmlParserConfigDsl

/**
 * DSL function to configure HTML parser
 */
fun htmlParserConfig(block: HtmlParserConfigBuilder.() -> Unit = {}) =
    HtmlParserConfigBuilder().apply(block).build()

/**
 * Builder for HTML parser configuration with concise DSL
 */
@HtmlParserConfigDsl
class HtmlParserConfigBuilder {
    private val config = HtmlParserConfig.createDefault()

    /**
     * Clear default handlers
     */
    fun clearDefaults() = apply { config.clear() }

    /**
     * Register tag with name and handler
     * Usage: "b" tag boldHandler
     */
    infix fun String.tag(handler: TagHandler) {
        config[this] = handler
    }

    /**
     * Register tag with pair
     * Usage: "b" to boldHandler
     */
    operator fun Pair<String, TagHandler>.unaryPlus() {
        config += this
    }

    /**
     * Register tag with inline style lambda
     * Usage: "custom" { StyleProperties(...) }
     */
    operator fun String.invoke(style: (HtmlNode.Element) -> StyleProperties) {
        config[this] = com.corneflex.htmlparser.handlers.tag(style)
    }

    /**
     * Register tag with name and processing handler
     */
    fun tag(
        name: String,
        style: (HtmlNode.Element) -> StyleProperties,
        process: (HtmlNode.Element) -> ElementProcessResult = { ElementProcessResult.None }
    ) {
        config[name] = processingTag(style, process)
    }

    /**
     * Configure link click handling
     */
    fun onLinkClick(handler: (String) -> Unit) {
        config.onLinkClick(handler)
    }

    /**
     * Configure unknown tag handling
     */
    fun onUnknownTag(handler: (String, HtmlNode.Element) -> StyleProperties) {
        config.onUnknownTag(handler)
    }

    internal fun build() = config
}

/**
 * Extension for creating custom tags with builder
 */
fun HtmlParserConfigBuilder.customTag(
    name: String,
    block: CustomTagBuilder.() -> Unit
) {
    val builder = CustomTagBuilder().apply(block)
    tag(name, builder.styleComputer, builder.elementProcessor)
}

/**
 * Builder for custom tags
 */
@HtmlParserConfigDsl
class CustomTagBuilder {
    var styleComputer: (HtmlNode.Element) -> StyleProperties = { StyleProperties.Empty }
    var elementProcessor: (HtmlNode.Element) -> ElementProcessResult = { ElementProcessResult.None }

    fun style(computer: (HtmlNode.Element) -> StyleProperties) {
        styleComputer = computer
    }

    fun process(processor: (HtmlNode.Element) -> ElementProcessResult) {
        elementProcessor = processor
    }
}
