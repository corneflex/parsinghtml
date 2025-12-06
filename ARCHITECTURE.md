# HTML Parser Architecture

This document explains the architecture, design patterns, and design decisions of the HTML parser.

## Overview

The HTML parser is built using SOLID principles and modern Kotlin patterns to provide a robust, extensible, and testable HTML-to-AnnotatedString conversion system for Compose Multiplatform applications.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     User Code / App Layer                    │
│  (Uses extension functions: String.fromHtml())               │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│              HtmlToAnnotatedString (Converter)               │
│  • Main conversion orchestrator                              │
│  • Builds AnnotatedString from parsed HTML                   │
│  • Applies styles and annotations                            │
│  • Manages link click handlers                               │
└───────┬─────────────────────────────────┬──────────────────┘
        │                                 │
        ▼                                 ▼
┌──────────────────┐           ┌─────────────────────────────┐
│   HtmlParser     │           │    HtmlParserConfig         │
│  • Parses tokens │           │  • Tag handler registry     │
│  • Builds tree   │           │  • Link click handler       │
│                  │           │  • Unknown tag handler      │
└────┬─────────────┘           └────────┬────────────────────┘
     │                                  │
     ▼                                  ▼
┌──────────────────┐           ┌─────────────────────────────┐
│  HtmlTokenizer   │           │      TagHandlers            │
│  • Lexical       │           │  ┌─────────────────────┐    │
│    analysis      │           │  │ Built-in Handlers   │    │
│  • Tokenization  │           │  │  • BoldTagHandler   │    │
│  • HTML entities │           │  │  • ItalicTagHandler │    │
│                  │           │  │  • LinkTagHandler   │    │
└──────────────────┘           │  │  • SpanTagHandler   │    │
                               │  │  • ...etc           │    │
                               │  └─────────────────────┘    │
                               │  ┌─────────────────────┐    │
                               │  │ Custom Handlers     │    │
                               │  │  (via DSL)          │    │
                               │  └─────────────────────┘    │
                               └─────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                        Data Models                           │
│  • HtmlNode (sealed class)                                   │
│  • StyleProperties (data class)                              │
│  • Token (sealed class)                                      │
└─────────────────────────────────────────────────────────────┘
```

## SOLID Principles Application

### Single Responsibility Principle (SRP)

Each class has one clear responsibility:

- **HtmlTokenizer**: Only tokenizes HTML strings into tokens
- **HtmlParser**: Only parses tokens into a tree structure
- **HtmlToAnnotatedString**: Only converts parsed HTML to AnnotatedString
- **TagHandler**: Only handles styling for specific tags
- **HtmlParserConfig**: Only manages configuration

### Open/Closed Principle (OCP)

The system is:
- **Open for extension**: New tag handlers can be added via DSL without modifying core code
- **Closed for modification**: Core parsing logic doesn't need to change when adding tags

Example:
```kotlin
// Adding new functionality without modifying existing code
html.fromHtml {
    tag("custom") { /* custom logic */ }
}
```

### Liskov Substitution Principle (LSP)

All `TagHandler` implementations are interchangeable:
```kotlin
interface TagHandler {
    val tagName: String
    fun computeStyle(element: HtmlNode.Element): StyleProperties
    fun processElement(element: HtmlNode.Element): ElementProcessResult
}
```

Any class implementing `TagHandler` can be used anywhere a `TagHandler` is expected.

### Interface Segregation Principle (ISP)

Interfaces are focused and minimal:
- `TagHandler` interface contains only what's needed for tag handling
- Clients don't depend on methods they don't use
- Optional functionality (like link processing) returns a result object rather than requiring all handlers to implement it

### Dependency Inversion Principle (DIP)

High-level modules depend on abstractions:
```kotlin
class HtmlToAnnotatedString(
    private val config: HtmlParserConfig  // Depends on abstraction
) {
    // Uses config.getHandler() - doesn't know about specific handlers
}
```

## Design Patterns

### 1. **Builder Pattern**

Used in configuration DSL:
```kotlin
val config = htmlParserConfig {
    tag("custom") { ... }
    onLinkClick { ... }
}
```

### 2. **Strategy Pattern**

Each `TagHandler` is a strategy for handling a specific tag:
```kotlin
interface TagHandler {
    fun computeStyle(element: HtmlNode.Element): StyleProperties
}
```

### 3. **Factory Pattern**

`HtmlParserConfig.createDefault()` creates pre-configured instances:
```kotlin
companion object {
    fun createDefault(): HtmlParserConfig {
        return HtmlParserConfig().apply {
            registerHandler(BoldTagHandler())
            // ... register other handlers
        }
    }
}
```

### 4. **Composite Pattern**

HTML tree structure uses composite pattern:
```kotlin
sealed class HtmlNode {
    data class Text(val content: String) : HtmlNode()
    data class Element(
        val tag: String,
        val children: List<HtmlNode>  // Composite
    ) : HtmlNode()
}
```

### 5. **Template Method Pattern**

`SimpleTagHandler` provides a template for common tag handling:
```kotlin
abstract class SimpleTagHandler : TagHandler {
    abstract fun getStyle(element: HtmlNode.Element): StyleProperties

    final override fun computeStyle(element: HtmlNode.Element): StyleProperties {
        return getStyle(element).merge(parseInlineStyles(element))
    }
}
```

## Component Details

### 1. HtmlTokenizer

**Responsibility**: Convert HTML string to tokens

**Key Features**:
- Handles quoted and unquoted attributes
- Decodes HTML entities
- Handles self-closing tags
- Handles comments

**Token Types**:
```kotlin
sealed class Token {
    data class OpenTag(val name: String, val attributes: Map<String, String>)
    data class CloseTag(val name: String)
    data class SelfClosingTag(val name: String, val attributes: Map<String, String>)
    data class Text(val content: String)
    data class Comment(val content: String)
}
```

### 2. HtmlParser

**Responsibility**: Build HTML tree from tokens

**Key Features**:
- Stack-based parsing
- Auto-closes unclosed tags
- Ignores mismatched closing tags
- Handles nested elements

**Data Structure**:
```kotlin
sealed class HtmlNode {
    data class Text(val content: String)
    data class Element(
        val tag: String,
        val attributes: Map<String, String>,
        val children: List<HtmlNode>
    )
}
```

### 3. TagHandler System

**Base Interface**:
```kotlin
interface TagHandler {
    val tagName: String
    fun computeStyle(element: HtmlNode.Element): StyleProperties
    fun processElement(element: HtmlNode.Element): ElementProcessResult
}
```

**Built-in Handlers**:
- Text styling: Bold, Italic, Underline, Strikethrough
- Headings: H1-H6
- Links: Anchor tags with click handling
- Formatting: Superscript, Subscript, Code, Small, Mark
- Containers: Span, Div, Paragraph

**Custom Handlers** (via DSL):
```kotlin
tag("custom") {
    style { element ->
        StyleProperties(
            color = element.attributes["color"]?.let { parseColor(it) }
        )
    }
    process { element ->
        ElementProcessResult.Custom(mapOf("data" to "value"))
    }
}
```

### 4. Style System

**StyleProperties**: Immutable style representation
```kotlin
data class StyleProperties(
    val fontWeight: FontWeight? = null,
    val fontStyle: FontStyle? = null,
    val textDecoration: TextDecoration? = null,
    val color: Color? = null,
    val fontSize: TextUnit? = null,
    val baselineShift: BaselineShift? = null,
    val letterSpacing: TextUnit? = null,
    val background: Color? = null
)
```

**Style Merging**: Child styles override parent styles
```kotlin
fun merge(other: StyleProperties): StyleProperties
```

**CSS Parsing**:
- Inline style parsing: `style="color: red; font-weight: bold;"`
- Color parsing: hex, rgb, named colors
- Font size parsing: px, sp, em, rem, pt

### 5. Configuration DSL

**Features**:
- Type-safe builder DSL
- Custom tag registration
- Link click handling
- Unknown tag handling

**Example**:
```kotlin
htmlParserConfig {
    useDefaults()           // Include built-in handlers
    // or
    clearDefaults()         // Start from scratch

    tag("custom") { ... }   // Add custom tag
    onLinkClick { url -> } // Handle links
    onUnknownTag { ... }    // Handle unknown tags
}
```

## Extension Functions

**Primary API**:
```kotlin
// Simple usage with defaults
fun String.fromHtml(): AnnotatedString

// With configuration object
fun String.fromHtml(config: HtmlParserConfig): AnnotatedString

// With DSL
fun String.fromHtml(block: HtmlParserConfigBuilder.() -> Unit): AnnotatedString
```

## Link Handling

**Two modes**:

1. **Default (no handler)**: Creates `LinkAnnotation.Url`
2. **Custom handler**: Creates `LinkAnnotation.Clickable` with callback

```kotlin
html.fromHtml {
    onLinkClick { url ->
        // Custom link handling
        openBrowser(url)
    }
}
```

## Error Handling

**Graceful Degradation**:
- Malformed HTML → Auto-closes tags, continues parsing
- Unknown tags → Uses `onUnknownTag` handler or ignores
- Invalid CSS → Skips invalid values, applies valid ones
- Invalid colors → Returns null, uses default color
- Missing attributes → Uses defaults

**No Exceptions**: Parser never throws exceptions; it handles errors gracefully.

## Performance Considerations

**Optimizations**:
- Single-pass tokenization
- Lazy style evaluation (computed on-demand)
- Efficient string building with `StringBuilder`
- Minimal object allocation
- No reflection

**Complexity**:
- Tokenization: O(n) where n = HTML length
- Parsing: O(n) where n = number of tokens
- Style computation: O(d) where d = nesting depth
- Overall: O(n) linear time complexity

## Thread Safety

**Current State**: Not thread-safe
- Designed for single-threaded use
- Each conversion creates new instances
- No shared mutable state

**Recommendations**:
- Parse HTML on background thread for large documents
- Use `LaunchedEffect` or coroutines for async parsing
- Cache parsed results if reusing same HTML

## Testing Strategy

**Test Coverage**:
- Unit tests for tokenizer
- Unit tests for parser
- Unit tests for tag handlers
- Integration tests for full conversion
- Edge case tests (malformed HTML, nested tags, etc.)

**Test Categories**:
1. Basic tags (b, i, u, etc.)
2. Nested tags
3. CSS styles (colors, fonts, etc.)
4. Links and click handlers
5. HTML entities
6. Custom tags
7. Complex HTML scenarios

## Extensibility Points

**Where to extend**:

1. **New Tags**: Create `TagHandler` implementation
2. **New CSS Properties**: Extend `StyleProperties` and parsers
3. **New Color Formats**: Add to `parseColor()` function
4. **Custom Processing**: Use `ElementProcessResult.Custom`
5. **Configuration**: Create reusable config objects

**Example Extension**:
```kotlin
// Custom tag handler
class MyCustomHandler : TagHandler {
    override val tagName = "mycustom"
    override fun computeStyle(element: HtmlNode.Element) = ...
}

// Register it
htmlParserConfig {
    tag(MyCustomHandler())
}
```

## Future Enhancements

**Potential improvements**:
1. CSS class support (limited inline classes)
2. More CSS properties (margin, padding conceptually)
3. Image support via painter resources
4. Table support (complex layout)
5. List support (ul, ol, li)
6. Async parsing API
7. Streaming parser for very large documents
8. HTML validation mode
9. Accessibility features (semantic roles)
10. RTL text support

## Migration Guide

**From basic String to AnnotatedString**:

Before:
```kotlin
Text(text = "Bold text")
```

After:
```kotlin
Text(text = "<b>Bold text</b>".fromHtml())
```

**From custom styling to HTML**:

Before:
```kotlin
buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
        append("Bold")
    }
    append(" and ")
    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
        append("italic")
    }
}
```

After:
```kotlin
"<b>Bold</b> and <i>italic</i>".fromHtml()
```

## Best Practices

1. **Reuse configurations** for consistent styling
2. **Validate user input** before parsing
3. **Use custom tags** for app-specific needs
4. **Test edge cases** thoroughly
5. **Profile performance** for large documents
6. **Document custom tags** for your team
7. **Version your HTML** if storing in database
8. **Sanitize HTML** from untrusted sources
9. **Cache parsed results** when appropriate
10. **Use semantic tags** for accessibility

## Conclusion

This architecture provides a robust, extensible, and maintainable HTML parsing solution for Compose Multiplatform. The use of SOLID principles and design patterns ensures the code is:

- **Easy to understand**: Clear separation of concerns
- **Easy to extend**: Add new tags without modifying core
- **Easy to test**: Each component is independently testable
- **Easy to use**: Simple DSL and extension functions
- **Performant**: Linear time complexity, minimal overhead
- **Reliable**: Graceful error handling, no exceptions

The parser can handle real-world HTML while remaining simple enough for basic use cases.
