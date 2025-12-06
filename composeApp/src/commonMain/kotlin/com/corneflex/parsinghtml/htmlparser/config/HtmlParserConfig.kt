package com.corneflex.parsinghtml.htmlparser.config

import com.corneflex.parsinghtml.htmlparser.handlers.*
import com.corneflex.parsinghtml.htmlparser.models.HtmlNode
import com.corneflex.parsinghtml.htmlparser.models.StyleProperties

/**
 * Configuration for HTML parser with DSL support
 * Implements Open/Closed Principle - open for extension via custom handlers
 */
class HtmlParserConfig {
    private val tagHandlers = mutableMapOf<String, TagHandler>()
    private var linkClickHandler: ((String) -> Unit)? = null
    private var onUnknownTag: ((String, HtmlNode.Element) -> StyleProperties)? = null

    /**
     * Register a tag handler
     */
    fun registerHandler(handler: TagHandler) {
        tagHandlers[handler.tagName] = handler
    }

    /**
     * Get handler for a specific tag
     */
    fun getHandler(tagName: String): TagHandler? = tagHandlers[tagName.lowercase()]

    /**
     * Set link click handler
     */
    fun onLinkClick(handler: (String) -> Unit) {
        linkClickHandler = handler
    }

    /**
     * Get link click handler
     */
    fun getLinkClickHandler(): ((String) -> Unit)? = linkClickHandler

    /**
     * Set handler for unknown tags
     */
    fun onUnknownTag(handler: (String, HtmlNode.Element) -> StyleProperties) {
        onUnknownTag = handler
    }

    /**
     * Get handler for unknown tags
     */
    fun getUnknownTagHandler(): ((String, HtmlNode.Element) -> StyleProperties)? = onUnknownTag

    /**
     * Clear all handlers
     */
    fun clear() {
        tagHandlers.clear()
        linkClickHandler = null
        onUnknownTag = null
    }

    companion object {
        /**
         * Create a default configuration with all built-in handlers
         */
        fun createDefault(): HtmlParserConfig {
            return HtmlParserConfig().apply {
                // Text styling
                registerHandler(BoldTagHandler())
                registerHandler(StrongTagHandler())
                registerHandler(ItalicTagHandler())
                registerHandler(EmTagHandler())
                registerHandler(UnderlineTagHandler())
                registerHandler(StrikeTagHandler())
                registerHandler(STagHandler())
                registerHandler(DelTagHandler())

                // Superscript/subscript
                registerHandler(SuperscriptTagHandler())
                registerHandler(SubscriptTagHandler())

                // Span and color
                registerHandler(SpanTagHandler())
                registerHandler(FontTagHandler())

                // Links
                registerHandler(LinkTagHandler())

                // Block elements
                registerHandler(BlockTagHandler("p"))
                registerHandler(BlockTagHandler("div"))
                registerHandler(BlockTagHandler("br"))

                // Headings
                for (i in 1..6) {
                    registerHandler(HeadingTagHandler(i))
                }

                // Other
                registerHandler(MarkTagHandler())
                registerHandler(CodeTagHandler())
                registerHandler(SmallTagHandler())
            }
        }
    }
}

/**
 * DSL for configuring HTML parser
 */
@DslMarker
annotation class HtmlParserConfigDsl

/**
 * Builder for creating custom tag handlers with DSL
 */
@HtmlParserConfigDsl
class CustomTagHandlerBuilder(private val tagName: String) {
    private var styleComputer: ((HtmlNode.Element) -> StyleProperties)? = null
    private var elementProcessor: ((HtmlNode.Element) -> ElementProcessResult)? = null

    /**
     * Define how to compute style for this tag
     */
    fun style(computer: (HtmlNode.Element) -> StyleProperties) {
        styleComputer = computer
    }

    /**
     * Define how to process this element
     */
    fun process(processor: (HtmlNode.Element) -> ElementProcessResult) {
        elementProcessor = processor
    }

    internal fun build(): TagHandler {
        return object : TagHandler {
            override val tagName: String = this@CustomTagHandlerBuilder.tagName

            override fun computeStyle(element: HtmlNode.Element): StyleProperties {
                return styleComputer?.invoke(element) ?: StyleProperties.Empty
            }

            override fun processElement(element: HtmlNode.Element): ElementProcessResult {
                return elementProcessor?.invoke(element) ?: ElementProcessResult.None
            }
        }
    }
}

/**
 * DSL function to configure HTML parser
 */
fun htmlParserConfig(block: HtmlParserConfigBuilder.() -> Unit): HtmlParserConfig {
    return HtmlParserConfigBuilder().apply(block).build()
}

/**
 * Builder for HTML parser configuration
 */
@HtmlParserConfigDsl
class HtmlParserConfigBuilder {
    private val config = HtmlParserConfig.createDefault()

    /**
     * Use default handlers
     */
    fun useDefaults() {
        // Already applied in createDefault()
    }

    /**
     * Start from scratch without default handlers
     */
    fun clearDefaults() {
        config.clear()
    }

    /**
     * Register a tag handler
     */
    fun tag(handler: TagHandler) {
        config.registerHandler(handler)
    }

    /**
     * Register a custom tag with DSL
     */
    fun tag(name: String, block: CustomTagHandlerBuilder.() -> Unit) {
        val builder = CustomTagHandlerBuilder(name)
        builder.block()
        config.registerHandler(builder.build())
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

    internal fun build(): HtmlParserConfig = config
}
