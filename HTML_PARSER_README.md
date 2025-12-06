# HTML Parser for Compose Multiplatform

A robust, configurable, cross-platform HTML parser that converts HTML strings to Jetpack Compose `AnnotatedString` with full support for tags, attributes, CSS styles, colors, and clickable links.

## Features

- **Full HTML Support**: Parse standard HTML tags (b, i, u, a, span, div, p, h1-h6, etc.)
- **CSS Inline Styles**: Support for `style` attributes with CSS properties
- **Color Parsing**: Multiple color formats (hex, rgb, named colors)
- **Custom Tags**: Easy DSL for defining custom tag handlers
- **Link Handling**: Clickable links with custom click handlers
- **HTML Entities**: Decode common HTML entities (&nbsp;, &copy;, etc.)
- **Nested Styles**: Properly handle deeply nested tags with style merging
- **SOLID Architecture**: Clean, extensible, testable code
- **Cross-Platform**: Works on Android and iOS

## Architecture

The parser follows SOLID principles:

- **Single Responsibility**: Each component has one job (tokenizer, parser, handlers)
- **Open/Closed**: Extensible via custom tag handlers without modifying core code
- **Liskov Substitution**: All tag handlers implement the same interface
- **Interface Segregation**: Focused interfaces for specific tasks
- **Dependency Inversion**: Depends on abstractions (configs, handlers)

### Components

```
┌─────────────────────────────────────────────────┐
│              HtmlToAnnotatedString              │
│  (Main converter - converts HTML to           │
│   AnnotatedString using config)                 │
└────────────────┬────────────────────────────────┘
                 │
    ┌────────────┴───────────┐
    │                        │
┌───▼──────────┐    ┌───────▼────────┐
│  HtmlParser  │    │ HtmlParserConfig│
│ (Parses HTML │    │  (Tag handlers, │
│  into tree)  │    │   link handlers) │
└───┬──────────┘    └────────┬────────┘
    │                        │
┌───▼──────────┐    ┌───────▼────────┐
│HtmlTokenizer │    │  TagHandlers   │
│ (Tokenizes   │    │ (Built-in &    │
│  HTML string)│    │  custom tags)  │
└──────────────┘    └────────────────┘
```

## Installation

The parser is included in the `commonMain` source set, so it's available on all platforms.

## Basic Usage

### Simple HTML Parsing

```kotlin
import com.corneflex.parsinghtml.htmlparser.fromHtml

// Basic usage with default configuration
val html = "<b>Bold</b> and <i>italic</i> text"
val annotatedString = html.fromHtml()

// Use in Compose
Text(text = annotatedString)
```

### With Link Click Handling

```kotlin
val html = "Visit <a href='https://example.com'>our website</a>"
val annotatedString = html.fromHtml {
    onLinkClick { url ->
        println("Clicked: $url")
        // Open URL in browser, navigate, etc.
    }
}
```

## Supported HTML Tags

### Text Styling
- `<b>`, `<strong>` - Bold text
- `<i>`, `<em>` - Italic text
- `<u>` - Underlined text
- `<strike>`, `<s>`, `<del>` - Strikethrough text

### Superscript/Subscript
- `<sup>` - Superscript (e.g., E = mc<sup>2</sup>)
- `<sub>` - Subscript (e.g., H<sub>2</sub>O)

### Colors and Styles
- `<span>` - Generic container with style support
- `<font>` - Font styling (color, size)
- `<mark>` - Highlighted text (yellow background)
- `<code>` - Code text (gray background)
- `<small>` - Smaller text (0.8em)

### Headings
- `<h1>` to `<h6>` - Headings with appropriate sizes

### Block Elements
- `<p>` - Paragraph
- `<div>` - Division
- `<br/>` - Line break

### Links
- `<a href="...">` - Clickable links

## CSS Style Support

The parser supports inline CSS styles via the `style` attribute:

```kotlin
val html = """
    <span style="color: red; font-weight: bold; font-size: 20px;">
        Styled text
    </span>
"""
```

### Supported CSS Properties

| Property | Values | Example |
|----------|--------|---------|
| `color` | hex, rgb, named | `color: #FF0000;` `color: rgb(255,0,0);` `color: red;` |
| `background-color` | hex, rgb, named | `background-color: yellow;` |
| `font-weight` | 100-900, bold, normal | `font-weight: 700;` |
| `font-style` | italic, normal | `font-style: italic;` |
| `font-size` | px, sp, em, rem, pt | `font-size: 16px;` |
| `text-decoration` | underline, line-through | `text-decoration: underline;` |
| `letter-spacing` | px, sp, em | `letter-spacing: 2px;` |

### Color Formats

```kotlin
// Named colors
"<span style='color: red;'>Red text</span>"

// Hex colors
"<span style='color: #FF0000;'>Red text</span>"
"<span style='color: #F00;'>Red text</span>"  // Short form

// RGB colors
"<span style='color: rgb(255, 0, 0);'>Red text</span>"

// RGBA colors (with alpha)
"<span style='color: rgba(255, 0, 0, 0.5);'>Semi-transparent red</span>"
```

### Named Colors

Supported: `black`, `white`, `red`, `green`, `blue`, `yellow`, `cyan`, `magenta`, `gray`, `darkgray`, `lightgray`, `transparent`

## Custom Tags

Define custom tags using the DSL:

```kotlin
val html = "Normal <highlight>highlighted</highlight> text"

val annotatedString = html.fromHtml {
    // Define a custom tag
    tag("highlight") {
        style { element ->
            StyleProperties(
                color = Color.White,
                background = Color(0xFF6200EE),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
```

### Advanced Custom Tags

```kotlin
html.fromHtml {
    // Custom tag with attribute processing
    tag("badge") {
        style { element ->
            val badgeColor = when (element.attributes["type"]) {
                "success" -> Color.Green
                "error" -> Color.Red
                "warning" -> Color(0xFFFFA500)
                else -> Color.Gray
            }

            StyleProperties(
                color = Color.White,
                background = badgeColor,
                fontSize = 12.sp
            )
        }
    }

    // Link click handler
    onLinkClick { url ->
        when {
            url.startsWith("http") -> openBrowser(url)
            url.startsWith("mailto:") -> openEmailClient(url)
            else -> handleDeepLink(url)
        }
    }
}
```

Usage:
```kotlin
val html = """
    <badge type="success">Success</badge>
    <badge type="error">Error</badge>
    <badge type="warning">Warning</badge>
"""
```

## Configuration Options

### Start from Scratch (No Defaults)

```kotlin
html.fromHtml {
    clearDefaults()  // Remove all built-in handlers

    // Add only the tags you need
    tag(BoldTagHandler())
    tag(ItalicTagHandler())
}
```

### Handle Unknown Tags

```kotlin
html.fromHtml {
    onUnknownTag { tagName, element ->
        // Return default style for unknown tags
        println("Unknown tag: $tagName")
        StyleProperties.Empty
    }
}
```

## Complete Example

```kotlin
@Composable
fun HtmlDemo() {
    var lastClickedUrl by remember { mutableStateOf<String?>(null) }

    val html = """
        <h1 style="color: #333;">Product Details</h1>
        <p>
            <b>Name:</b> Awesome Product<br/>
            <b>Price:</b> <span style="color: red; font-size: 24px;">$99.99</span><br/>
            <b>Rating:</b> 4.5<sup>★★★★★</sup><br/>
            <i>Limited time offer!</i>
        </p>
        <p>
            <a href="https://example.com/buy">Buy Now</a> or
            <a href="https://example.com/details">Learn More</a>
        </p>
        <highlight>20% OFF</highlight> until midnight!
    """.trimIndent()

    val annotatedString = html.fromHtml {
        // Custom highlight tag
        tag("highlight") {
            style { element ->
                StyleProperties(
                    color = Color.White,
                    background = Color(0xFFFF6B00),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Handle link clicks
        onLinkClick { url ->
            lastClickedUrl = url
        }
    }

    Column {
        Text(text = annotatedString)

        lastClickedUrl?.let { url ->
            Text(
                text = "Last clicked: $url",
                modifier = Modifier.padding(top = 16.dp),
                color = Color.Blue
            )
        }
    }
}
```

## HTML Entities

Supported HTML entities:

- **Spaces**: `&nbsp;` (non-breaking space)
- **Symbols**: `&lt;` (<), `&gt;` (>), `&amp;` (&), `&quot;` ("), `&apos;` (')
- **Copyright**: `&copy;` (©), `&reg;` (®), `&trade;` (™)
- **Currency**: `&euro;` (€), `&pound;` (£), `&yen;` (¥), `&cent;` (¢)
- **Math**: `&plusmn;` (±), `&times;` (×), `&divide;` (÷)
- **Typography**: `&mdash;` (—), `&ndash;` (–), `&laquo;` («), `&raquo;` (»), `&hellip;` (…)
- **Other**: `&sect;` (§), `&deg;` (°)

## Testing

Run tests:

```bash
./gradlew :composeApp:testDebug
```

The test suite includes:
- Basic tag parsing
- Nested tags
- CSS style parsing
- Color parsing (hex, rgb, named)
- Link handling
- HTML entities
- Custom tags
- Complex HTML scenarios

## API Reference

### Extension Functions

```kotlin
// Simple parsing with defaults
fun String.fromHtml(): AnnotatedString

// Parsing with configuration
fun String.fromHtml(config: HtmlParserConfig): AnnotatedString

// Parsing with DSL
fun String.fromHtml(block: HtmlParserConfigBuilder.() -> Unit): AnnotatedString
```

### Configuration DSL

```kotlin
htmlParserConfig {
    useDefaults()                    // Use built-in handlers (default)
    clearDefaults()                  // Remove all handlers

    tag(handler: TagHandler)         // Register a handler
    tag(name: String) { ... }        // Define custom tag with DSL

    onLinkClick { url -> ... }       // Handle link clicks
    onUnknownTag { tag, element ->   // Handle unknown tags
        StyleProperties.Empty
    }
}
```

### Creating Custom Tag Handlers

```kotlin
class CustomTagHandler : TagHandler {
    override val tagName: String = "custom"

    override fun computeStyle(element: HtmlNode.Element): StyleProperties {
        return StyleProperties(
            fontWeight = FontWeight.Bold,
            color = Color.Red
        )
    }

    override fun processElement(element: HtmlNode.Element): ElementProcessResult {
        // Optional: return ElementProcessResult.Link("url") for links
        // or ElementProcessResult.Custom(mapOf("key" to "value"))
        return ElementProcessResult.None
    }
}
```

### StyleProperties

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

## Performance Considerations

- Parsing is done synchronously, so avoid parsing very large HTML strings on the main thread
- For large documents, consider using `LaunchedEffect` or coroutines
- Styles are computed on-demand and cached within the conversion process
- The parser handles malformed HTML gracefully by auto-closing unclosed tags

## Limitations

- Does not support external CSS stylesheets (only inline styles)
- Does not support CSS classes or IDs
- Does not render block-level layout (all text is inline)
- Does not support images or other media elements
- Does not support JavaScript or interactive elements beyond links

## License

Part of the parsinghtml project.
