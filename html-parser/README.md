# HTML Parser for Compose Multiplatform

A Kotlin Multiplatform library for parsing HTML strings and converting them to Compose `AnnotatedString` with proper styling support.

## Features

- 🎨 **Rich Text Styling**: Supports bold, italic, underline, strikethrough, colors, font sizes, and more
- 🔗 **Interactive Links**: Built-in link support with customizable click handlers
- 📐 **Nested Styles**: Proper merging of nested HTML tags
- 🌐 **HTML Entities**: Support for common HTML entities (&nbsp;, &copy;, &laquo;, etc.)
- ⚡ **DSL Configuration**: Flexible DSL for custom tag handlers and styling
- 📱 **Multiplatform**: Works on Android, iOS, and JVM
- 🧪 **Well Tested**: Comprehensive unit test coverage

## Installation

Add the library to your Kotlin Multiplatform project:

```kotlin
commonMain {
    dependencies {
        implementation("com.corneflex.htmlparser:html-parser:1.0.0")
    }
}
```

## Usage

### Basic Usage

```kotlin
import com.corneflex.htmlparser.fromHtml

val html = "<b>Bold</b> and <i>italic</i> text"
val annotatedString = html.fromHtml()

Text(text = annotatedString)
```

### Supported Tags

- **Text Styling**: `<b>`, `<strong>`, `<i>`, `<em>`, `<u>`, `<strike>`, `<s>`, `<del>`
- **Headings**: `<h1>`, `<h2>`, `<h3>`, `<h4>`, `<h5>`, `<h6>`
- **Subscript/Superscript**: `<sub>`, `<sup>`
- **Links**: `<a href="...">` (with optional click handlers)
- **Containers**: `<p>`, `<div>`, `<span>`, `<br/>`
- **Special**: `<mark>`, `<code>`, `<small>`, `<font>`

### Inline Styles

The parser supports CSS inline styles:

```kotlin
val html = """
    <span style="color: red; font-size: 20px; font-weight: bold;">
        Styled text
    </span>
"""
val result = html.fromHtml()
```

Supported CSS properties:
- `color` (named colors, hex, rgb)
- `font-size` (px, sp, em, rem, pt)
- `font-weight` (100-900, bold, normal)
- `font-style` (italic, normal)
- `text-decoration` (underline, line-through)
- `background-color`
- `letter-spacing`

### Custom Tag Handlers

Define custom handlers for specific tags:

```kotlin
import com.corneflex.htmlparser.config.htmlParserConfig
import com.corneflex.htmlparser.models.StyleProperties
import androidx.compose.ui.graphics.Color

val html = "<highlight>Important text</highlight>"
val result = html.fromHtml {
    "highlight" {
        StyleProperties(
            color = Color.White,
            background = Color.Blue
        )
    }
}
```

### Link Click Handling

```kotlin
val html = "<a href=\"https://example.com\">Click here</a>"
val result = html.fromHtml {
    onLinkClick { url ->
        println("Clicked: $url")
        // Handle link click
    }
}
```

### Advanced Configuration

```kotlin
import com.corneflex.htmlparser.config.htmlParserConfig
import com.corneflex.htmlparser.config.customTag

val config = htmlParserConfig {
    // Custom tag with attribute-based styling
    customTag("badge") {
        style { element ->
            val type = element.attributes["type"]
            val color = when (type) {
                "success" -> Color.Green
                "error" -> Color.Red
                else -> Color.Gray
            }
            StyleProperties(
                color = Color.White,
                background = color
            )
        }
    }

    // Handle unknown tags
    onUnknownTag { tagName, element ->
        StyleProperties(color = Color.Gray)
    }
}

val html = "<badge type=\"success\">Success!</badge>"
val result = html.fromHtml(config)
```

## Publishing to Maven Central

This library is configured to publish to **Sonatype Central Portal** (central.sonatype.com).

### Quick Start

1. **Get credentials**: Create account and generate user token at https://central.sonatype.com
2. **Configure**: Add credentials to `~/.gradle/gradle.properties`
3. **Publish**: Run `./gradlew :html-parser:publishAllPublicationsToCentralPortalRepository`

See [PUBLISHING.md](../PUBLISHING.md) in the root directory for the complete step-by-step guide.

## License

Copyright 2025 Corneflex

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
