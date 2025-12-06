# HTML Parser Usage Examples

This document provides practical examples of using the HTML parser in your Compose Multiplatform application.

## Table of Contents

1. [Basic Usage](#basic-usage)
2. [Text Styling](#text-styling)
3. [Colors and Backgrounds](#colors-and-backgrounds)
4. [Links and Click Handling](#links-and-click-handling)
5. [Custom Tags](#custom-tags)
6. [Advanced Configurations](#advanced-configurations)
7. [Real-World Examples](#real-world-examples)

## Basic Usage

### Simple HTML to AnnotatedString

```kotlin
import com.corneflex.parsinghtml.htmlparser.fromHtml
import androidx.compose.material3.Text

@Composable
fun SimpleExample() {
    val html = "This is <b>bold</b> and <i>italic</i> text"
    val annotatedString = html.fromHtml()

    Text(text = annotatedString)
}
```

### Multiple Styling Tags

```kotlin
@Composable
fun MultipleStylesExample() {
    val html = """
        <h1>Welcome!</h1>
        <p>This is a <b>bold</b> statement with <i>italic</i> emphasis.</p>
        <p>You can also use <u>underline</u> and <strike>strikethrough</strike>.</p>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

## Text Styling

### Font Weights

```kotlin
@Composable
fun FontWeightExample() {
    val html = """
        <span style="font-weight: 100;">Thin</span><br/>
        <span style="font-weight: 300;">Light</span><br/>
        <span style="font-weight: 400;">Normal</span><br/>
        <span style="font-weight: 700;">Bold</span><br/>
        <span style="font-weight: 900;">Black</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Font Sizes

```kotlin
@Composable
fun FontSizeExample() {
    val html = """
        <span style="font-size: 12px;">Small (12px)</span><br/>
        <span style="font-size: 16px;">Medium (16px)</span><br/>
        <span style="font-size: 24px;">Large (24px)</span><br/>
        <span style="font-size: 2em;">2em size</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Headings

```kotlin
@Composable
fun HeadingsExample() {
    val html = """
        <h1>Heading 1</h1>
        <h2>Heading 2</h2>
        <h3>Heading 3</h3>
        <h4>Heading 4</h4>
        <h5>Heading 5</h5>
        <h6>Heading 6</h6>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Superscript and Subscript

```kotlin
@Composable
fun SuperSubScriptExample() {
    Column {
        Text(text = "E = mc<sup>2</sup>".fromHtml())
        Text(text = "H<sub>2</sub>O".fromHtml())
        Text(text = "x<sup>n</sup> + y<sup>n</sup> = z<sup>n</sup>".fromHtml())
    }
}
```

## Colors and Backgrounds

### Named Colors

```kotlin
@Composable
fun NamedColorsExample() {
    val html = """
        <span style="color: red;">Red</span>,
        <span style="color: green;">Green</span>,
        <span style="color: blue;">Blue</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Hex Colors

```kotlin
@Composable
fun HexColorsExample() {
    val html = """
        <span style="color: #FF0000;">Red (#FF0000)</span><br/>
        <span style="color: #00FF00;">Green (#00FF00)</span><br/>
        <span style="color: #0000FF;">Blue (#0000FF)</span><br/>
        <span style="color: #F00;">Red Short (#F00)</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### RGB Colors

```kotlin
@Composable
fun RgbColorsExample() {
    val html = """
        <span style="color: rgb(255, 0, 0);">Red</span><br/>
        <span style="color: rgb(0, 255, 0);">Green</span><br/>
        <span style="color: rgb(0, 0, 255);">Blue</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Background Colors

```kotlin
@Composable
fun BackgroundColorExample() {
    val html = """
        <span style="background-color: yellow; color: black;">Highlighted</span>
        <span style="background-color: #FFE5E5; color: red;">Light red bg</span>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

## Links and Click Handling

### Basic Links (Default Behavior)

```kotlin
@Composable
fun BasicLinkExample() {
    val html = """
        Visit <a href="https://www.google.com">Google</a> or
        <a href="https://github.com">GitHub</a>
    """.trimIndent()

    Text(text = html.fromHtml())
}
```

### Links with Click Handler

```kotlin
@Composable
fun LinkClickExample() {
    var lastClickedUrl by remember { mutableStateOf<String?>(null) }

    val html = """
        Visit <a href="https://www.google.com">Google</a> or
        <a href="https://github.com">GitHub</a>
    """.trimIndent()

    Column {
        Text(
            text = html.fromHtml {
                onLinkClick { url ->
                    lastClickedUrl = url
                }
            }
        )

        lastClickedUrl?.let { url ->
            Text(
                text = "Last clicked: $url",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
```

### Links with Navigation

```kotlin
@Composable
fun LinkNavigationExample(navController: NavController) {
    val html = """
        <a href="/home">Home</a> |
        <a href="/profile">Profile</a> |
        <a href="/settings">Settings</a>
    """.trimIndent()

    Text(
        text = html.fromHtml {
            onLinkClick { url ->
                navController.navigate(url)
            }
        }
    )
}
```

### External URL Handler

```kotlin
@Composable
fun ExternalLinkExample(context: Context) {
    val html = """
        <a href="https://example.com">Website</a> |
        <a href="mailto:info@example.com">Email</a> |
        <a href="tel:+1234567890">Call</a>
    """.trimIndent()

    Text(
        text = html.fromHtml {
            onLinkClick { url ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
            }
        }
    )
}
```

## Custom Tags

### Simple Custom Tag

```kotlin
@Composable
fun SimpleCustomTagExample() {
    val html = "This is <highlight>important text</highlight>!"

    val annotatedString = html.fromHtml {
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

    Text(text = annotatedString)
}
```

### Custom Tag with Attributes

```kotlin
@Composable
fun AttributeBasedCustomTagExample() {
    val html = """
        <badge type="success">Success</badge>
        <badge type="error">Error</badge>
        <badge type="warning">Warning</badge>
        <badge type="info">Info</badge>
    """.trimIndent()

    val annotatedString = html.fromHtml {
        tag("badge") {
            style { element ->
                val badgeColor = when (element.attributes["type"]) {
                    "success" -> Color(0xFF4CAF50)
                    "error" -> Color(0xFFF44336)
                    "warning" -> Color(0xFFFFA500)
                    "info" -> Color(0xFF2196F3)
                    else -> Color.Gray
                }

                StyleProperties(
                    color = Color.White,
                    background = badgeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    Text(text = annotatedString)
}
```

### Multiple Custom Tags

```kotlin
@Composable
fun MultipleCustomTagsExample() {
    val html = """
        <highlight>Highlighted</highlight>
        <note>This is a note</note>
        <price>$99.99</price>
    """.trimIndent()

    val annotatedString = html.fromHtml {
        tag("highlight") {
            style {
                StyleProperties(
                    background = Color.Yellow,
                    color = Color.Black
                )
            }
        }

        tag("note") {
            style {
                StyleProperties(
                    fontStyle = FontStyle.Italic,
                    color = Color.Gray
                )
            }
        }

        tag("price") {
            style {
                StyleProperties(
                    color = Color(0xFFE91E63),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    Text(text = annotatedString)
}
```

## Advanced Configurations

### Reusable Configuration

```kotlin
object AppHtmlConfig {
    val config = htmlParserConfig {
        // Brand colors
        tag("brand-primary") {
            style { StyleProperties(color = Color(0xFF6200EE)) }
        }

        tag("brand-secondary") {
            style { StyleProperties(color = Color(0xFF03DAC6)) }
        }

        // Status badges
        tag("status") {
            style { element ->
                val status = element.attributes["type"] ?: "default"
                val color = when (status) {
                    "active" -> Color(0xFF4CAF50)
                    "pending" -> Color(0xFFFFA500)
                    "inactive" -> Color.Gray
                    else -> Color.Black
                }
                StyleProperties(
                    color = Color.White,
                    background = color,
                    fontSize = 12.sp
                )
            }
        }

        // Custom link handling
        onLinkClick { url ->
            println("Link clicked: $url")
        }
    }
}

@Composable
fun UseReusableConfig() {
    val html = """
        <brand-primary>Primary Text</brand-primary>
        <status type="active">Active</status>
    """.trimIndent()

    Text(text = html.fromHtml(AppHtmlConfig.config))
}
```

### Handle Unknown Tags

```kotlin
@Composable
fun UnknownTagHandlerExample() {
    val html = "<unknown>Some text</unknown>"

    val annotatedString = html.fromHtml {
        onUnknownTag { tagName, element ->
            println("Found unknown tag: $tagName")
            // Return a default style or log for debugging
            StyleProperties(color = Color.Red)
        }
    }

    Text(text = annotatedString)
}
```

### Clear Defaults and Add Only Needed Tags

```kotlin
@Composable
fun MinimalConfigExample() {
    val html = "<b>Bold only</b> and <i>italic only</i>"

    val annotatedString = html.fromHtml {
        clearDefaults()
        tag(BoldTagHandler())
        tag(ItalicTagHandler())
    }

    Text(text = annotatedString)
}
```

## Real-World Examples

### Product Card

```kotlin
@Composable
fun ProductCard() {
    val productHtml = """
        <h2 style="color: #333;">Premium Headphones</h2>
        <p>
            <b>Price:</b> <span style="color: #E91E63; font-size: 24px; font-weight: bold;">$149.99</span>
            <span style="text-decoration: line-through; color: gray;">$199.99</span>
        </p>
        <p>
            <b>Rating:</b> 4.5<sup>★★★★★</sup> (1,234 reviews)
        </p>
        <p style="color: green; font-weight: bold;">
            In Stock - Free Shipping
        </p>
        <p>
            <i>Premium noise-canceling headphones with 30-hour battery life.</i>
        </p>
    """.trimIndent()

    Card(modifier = Modifier.padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = productHtml.fromHtml())
        }
    }
}
```

### Chat Message

```kotlin
@Composable
fun ChatMessage(message: String, sender: String) {
    val chatHtml = """
        <b style="color: #6200EE;">$sender</b>
        <span style="color: gray; font-size: 12px;">2:30 PM</span><br/>
        $message
    """.trimIndent()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(
            text = chatHtml.fromHtml(),
            modifier = Modifier.padding(12.dp)
        )
    }
}
```

### Rich Text Editor Preview

```kotlin
@Composable
fun RichTextPreview(userInput: String) {
    var htmlContent by remember { mutableStateOf(userInput) }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = htmlContent,
            onValueChange = { htmlContent = it },
            label = { Text("HTML Input") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Preview:", fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Text(
                text = htmlContent.fromHtml(),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
```

### Email/Newsletter Template

```kotlin
@Composable
fun NewsletterEmail() {
    val emailHtml = """
        <h1 style="color: #6200EE;">Weekly Newsletter</h1>

        <h3>Featured Article</h3>
        <p>
            <b>10 Tips for Better Productivity</b><br/>
            <i>Learn how to maximize your workflow efficiency...</i>
        </p>
        <a href="https://example.com/article">Read More →</a>

        <br/><br/>

        <h3>Latest Updates</h3>
        <ul>
            <li><status type="new">New</status> Dark mode now available</li>
            <li><status type="update">Update</status> Performance improvements</li>
        </ul>

        <hr/>

        <p style="color: gray; font-size: 12px;">
            You're receiving this email because you subscribed to our newsletter.<br/>
            <a href="https://example.com/unsubscribe">Unsubscribe</a>
        </p>
    """.trimIndent()

    val annotatedString = emailHtml.fromHtml {
        tag("status") {
            style { element ->
                val type = element.attributes["type"]
                val color = when (type) {
                    "new" -> Color(0xFF4CAF50)
                    "update" -> Color(0xFF2196F3)
                    else -> Color.Gray
                }
                StyleProperties(
                    color = Color.White,
                    background = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        onLinkClick { url ->
            // Handle link clicks
            println("Opening: $url")
        }
    }

    Text(text = annotatedString)
}
```

### Help/Documentation Page

```kotlin
@Composable
fun HelpDocumentation() {
    val helpHtml = """
        <h1>Getting Started</h1>

        <h2>1. Installation</h2>
        <p>
            First, add the following to your <code>build.gradle</code> file:
        </p>
        <pre style="background-color: #f5f5f5; padding: 8px;">
            implementation("com.example:library:1.0.0")
        </pre>

        <h2>2. Basic Usage</h2>
        <p>
            Create a new instance of the <code>Parser</code> class:
        </p>

        <note>
            <b>Note:</b> Make sure to initialize the parser before use.
        </note>

        <h2>3. Advanced Features</h2>
        <p>
            For more information, visit our
            <a href="https://docs.example.com">documentation</a>.
        </p>
    """.trimIndent()

    val annotatedString = helpHtml.fromHtml {
        tag("note") {
            style {
                StyleProperties(
                    background = Color(0xFFFFF9C4),
                    color = Color.Black
                )
            }
        }

        tag("pre") {
            style {
                StyleProperties(
                    fontFamily = FontFamily.Monospace,
                    background = Color(0xFFF5F5F5)
                )
            }
        }
    }

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        item {
            Text(text = annotatedString)
        }
    }
}
```

## Tips and Best Practices

1. **Reuse Configurations**: Create reusable configs for consistent styling across your app
2. **Handle Errors Gracefully**: Use `onUnknownTag` to handle unexpected tags
3. **Test with Various Inputs**: Test your HTML with different nesting levels and edge cases
4. **Performance**: For large HTML documents, consider parsing in a background coroutine
5. **Accessibility**: Ensure your HTML content is accessible with proper semantic tags
6. **Link Security**: Validate URLs in your link click handler before opening them
7. **Custom Tags**: Use custom tags for app-specific styling needs (badges, highlights, etc.)

## Common Patterns

### Loading State with HTML

```kotlin
@Composable
fun LoadingContent(isLoading: Boolean, content: String) {
    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Text(text = content.fromHtml())
    }
}
```

### HTML from Remote Source

```kotlin
@Composable
fun RemoteHtmlContent(url: String) {
    var htmlContent by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(url) {
        isLoading = true
        htmlContent = fetchHtmlFromServer(url)
        isLoading = false
    }

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Text(text = htmlContent.fromHtml())
    }
}
```

### Conditional Styling Based on Theme

```kotlin
@Composable
fun ThemedHtmlContent(html: String) {
    val isDarkTheme = isSystemInDarkTheme()

    val annotatedString = html.fromHtml {
        tag("themed-text") {
            style {
                StyleProperties(
                    color = if (isDarkTheme) Color.White else Color.Black
                )
            }
        }
    }

    Text(text = annotatedString)
}
```
