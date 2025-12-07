package com.corneflex.parsinghtml

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corneflex.htmlparser.fromHtml
import com.corneflex.htmlparser.config.htmlParserConfig
import com.corneflex.htmlparser.config.customTag
import com.corneflex.htmlparser.handlers.tag
import com.corneflex.htmlparser.models.StyleProperties
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        var clickedUrl by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .safeContentPadding()
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "HTML Parser Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Example 1: Basic text styling
            HtmlCard(
                title = "1. Basic Text Styling",
                html = """
                    This is <b>bold text</b>, <i>italic text</i>, and <u>underlined text</u>.
                    You can also have <strike>strikethrough</strike> and <code>inline code</code>.
                """.trimIndent()
            )

            // Example 2: Nested styles
            HtmlCard(
                title = "2. Nested Styles",
                html = """
                    <b>Bold text with <i>nested italic</i> inside</b>.
                    <u>Underlined with <b>bold</b> and <i>italic</i> combined</u>.
                """.trimIndent()
            )

            // Example 3: Colors with CSS
            HtmlCard(
                title = "3. Colors & CSS Styles",
                html = """
                    <span style="color: red;">Red text</span>,
                    <span style="color: #0000FF;">Blue text</span>,
                    <span style="color: rgb(0, 128, 0);">Green text</span>,
                    <span style="background-color: yellow; color: black;">Highlighted</span>
                """.trimIndent()
            )

            // Example 4: Font sizes and weights
            HtmlCard(
                title = "4. Font Sizes & Weights",
                html = """
                    <span style="font-size: 12px;">Small text</span>,
                    <span style="font-size: 16px;">Normal text</span>,
                    <span style="font-size: 24px;">Large text</span><br/>
                    <span style="font-weight: 300;">Light</span>,
                    <span style="font-weight: 400;">Normal</span>,
                    <span style="font-weight: 700;">Bold</span>,
                    <span style="font-weight: 900;">Black</span>
                """.trimIndent()
            )

            // Example 5: Headings
            HtmlCard(
                title = "5. Headings",
                html = """
                    <h1>Heading 1</h1>
                    <h2>Heading 2</h2>
                    <h3>Heading 3</h3>
                    <h4>Heading 4</h4>
                """.trimIndent()
            )

            // Example 6: Superscript and subscript
            HtmlCard(
                title = "6. Superscript & Subscript",
                html = """
                    E = mc<sup>2</sup><br/>
                    H<sub>2</sub>O is water<br/>
                    x<sup>n</sup> + y<sup>n</sup> = z<sup>n</sup>
                """.trimIndent()
            )

            // Example 7: Links with click handler
            HtmlCard(
                title = "7. Clickable Links",
                html = """
                    Visit <a href="https://www.google.com">Google</a> or
                    <a href="https://github.com">GitHub</a> for more info.
                """.trimIndent(),
                onLinkClick = { url -> clickedUrl = url }
            )

            if (clickedUrl != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Last clicked URL:",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = clickedUrl ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = { clickedUrl = null },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            // Example 8: Complex HTML with multiple styles
            HtmlCard(
                title = "8. Complex HTML",
                html = """
                    <h3 style="color: #333;">Product Details</h3>
                    <p>
                        <b>Price:</b> <span style="color: red; font-size: 20px;">$99.99</span><br/>
                        <b>Discount:</b> <span style="color: green;">-20%</span><br/>
                        <b>Rating:</b> 4.5<sup>★</sup><br/>
                        <i>Limited time offer!</i>
                    </p>
                """.trimIndent()
            )

            // Example 9: Custom tag with DSL (multiple syntaxes)
            HtmlCard(
                title = "9. Custom Tags (DSL Sugar)",
                html = """
                    <highlight>Highlight 1</highlight>
                    <badge type="success">Success</badge>
                    <price>$99.99</price>
                """.trimIndent(),
                customConfig = htmlParserConfig {
                    // Syntax 1: invoke operator
                    "highlight" {
                        StyleProperties(
                            color = Color.White,
                            background = Color(0xFF6200EE)
                        )
                    }

                    // Syntax 2: customTag with builder
                    customTag("badge") {
                        style { element ->
                            val type = element.attributes["type"]
                            val badgeColor = when (type) {
                                "success" -> Color(0xFF4CAF50)
                                "error" -> Color(0xFFF44336)
                                else -> Color.Gray
                            }
                            StyleProperties(
                                color = Color.White,
                                background = badgeColor,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Syntax 3: using tag function
                    tag("price", style = {
                        StyleProperties(
                            color = Color(0xFFE91E63),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    })
                }
            )

            // Example 10: HTML entities
            HtmlCard(
                title = "10. HTML Entities",
                html = """
                    Special characters: &copy; &reg; &trade; &euro; &pound;<br/>
                    Math: &plusmn; &times; &divide;<br/>
                    Quotes: &laquo;Hello&raquo; &ldquo;World&rdquo;<br/>
                    Spaces: A&nbsp;B&nbsp;C (non-breaking spaces)
                """.trimIndent()
            )
        }
    }
}

@Composable
fun HtmlCard(
    title: String,
    html: String,
    onLinkClick: ((String) -> Unit)? = null,
    customConfig: com.corneflex.htmlparser.config.HtmlParserConfig? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

            Text(
                text = "HTML:",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = html,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Result:",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            val annotatedString = if (customConfig != null) {
                html.fromHtml(customConfig)
            } else if (onLinkClick != null) {
                html.fromHtml {
                    onLinkClick(onLinkClick)
                }
            } else {
                html.fromHtml()
            }

            Text(
                text = annotatedString,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Color.White,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(8.dp)
            )
        }
    }
}