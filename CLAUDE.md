# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **Kotlin Multiplatform** repository containing:

1. **HTML Parser Library** (`html-parser/`) - A publishable library for parsing HTML to Compose `AnnotatedString`
   - Package: `com.corneflex.htmlparser`
   - Targets: Android, iOS (arm64 + Simulator), JVM
   - Ready for Maven Central publication

2. **Demo Application** (`composeApp/`) - Showcase app demonstrating library features
   - Package: `com.corneflex.parsinghtml`
   - Targets: Android, iOS
   - Depends on the `html-parser` library module

## Build Commands

### Library Module (`html-parser`)
```bash
# Build library for all platforms
./gradlew :html-parser:build

# Run library tests
./gradlew :html-parser:jvmTest
./gradlew :html-parser:testDebugUnitTest

# Publish to Maven Local (for testing)
./gradlew :html-parser:publishToMavenLocal
```

### Demo App (`composeApp`)
```bash
# Build Android APK
./gradlew :composeApp:assembleDebug

# Run demo app tests
./gradlew :composeApp:testDebugUnitTest

# Run iOS app - open iosApp/iosApp.xcodeproj in Xcode
```

### General Commands
```bash
./gradlew build              # Build all modules
./gradlew test               # Run all tests
./gradlew clean              # Clean build artifacts
```

## Architecture

### Repository Structure

```
parsinghtml/
├── html-parser/              # Library module (publishable)
│   ├── build.gradle.kts     # Library build & publishing config
│   ├── README.md            # Library documentation
│   └── src/
│       ├── commonMain/       # Shared library code
│       │   └── kotlin/com/corneflex/htmlparser/
│       │       ├── HtmlToAnnotatedString.kt
│       │       ├── config/
│       │       ├── handlers/
│       │       ├── models/
│       │       └── parser/
│       ├── commonTest/       # Library unit tests (57+ tests)
│       ├── androidMain/
│       ├── iosMain/
│       └── jvmMain/
│
└── composeApp/              # Demo application
    ├── build.gradle.kts     # Depends on :html-parser
    └── src/
        ├── commonMain/
        │   └── kotlin/com/corneflex/parsinghtml/
        │       └── App.kt   # Demo UI with examples
        ├── commonTest/      # Integration tests
        ├── androidMain/
        ├── iosMain/
        └── iosApp/          # iOS app wrapper
```

### HTML Parser Architecture

The HTML parser is the core feature of this project. It converts HTML strings to Compose `AnnotatedString` objects with proper styling.

**Key Components**:

1. **`HtmlToAnnotatedString.kt`** - Main entry point
   - Extension function `String.fromHtml()` converts HTML to `AnnotatedString`
   - Two forms: `fromHtml(config)` or `fromHtml { ... }` (DSL)
   - Processes HTML nodes recursively with style merging

2. **`HtmlParser.kt` & `HtmlTokenizer.kt`** - Parsing layer
   - `HtmlTokenizer` converts HTML strings into tokens (OpenTag, CloseTag, Text, etc.)
   - `HtmlParser` builds tree structure (`HtmlNode`) from tokens
   - Uses stack-based approach for nested tags
   - Auto-closes unclosed tags

3. **`HtmlParserConfig.kt`** - Configuration with DSL
   - Manages tag handlers using operator overloading (`config["b"] = boldHandler`)
   - Supports multiple DSL syntaxes for custom tags:
     - `"tag" { StyleProperties(...) }` (invoke operator)
     - `tag("name", style = { ... })` (function call)
     - `customTag("name") { style { ... } }` (builder pattern)
   - Configurable link click handlers and unknown tag handlers

4. **`TagHandler.kt` & `BuiltInTagHandlers.kt`** - Tag handling
   - `TagHandler` interface computes styles for HTML elements
   - `ProcessingTagHandler` extends with element processing (e.g., link URLs)
   - Built-in handlers for: `b`, `i`, `u`, `strike`, `sup`, `sub`, `span`, `a`, `h1-h6`, etc.
   - Supports inline CSS parsing (color, font-size, font-weight, background-color, etc.)

5. **`StyleProperties.kt` & `HtmlNode.kt`** - Data models
   - `StyleProperties` represents Compose text styles (fontWeight, color, fontSize, etc.)
   - `HtmlNode` is sealed class: `Element` or `Text`
   - Style merging logic for nested tags

**Parser Features**:
- HTML tag parsing with attributes and inline styles
- CSS value parsing (colors: named, hex, rgb; font sizes: px, sp, em)
- HTML entities (e.g., `&nbsp;`, `&copy;`, `&laquo;`, `&raquo;`)
- Self-closing tags (`<br/>`)
- Nested tag style merging
- Custom tag registration via DSL
- Link annotations with click handlers

### Gradle Configuration

- **Version Catalog**: Dependencies managed via `gradle/libs.versions.toml`
- **Target Platforms**:
  - Android: minSdk 24, targetSdk 36, compileSdk 36
  - iOS: arm64 and Simulator arm64
- **JVM Target**: Java 11
- **iOS Framework**: Static framework named "ComposeApp"

## Development Notes

### When Adding New Features

- Add shared code to `commonMain` whenever possible
- Use `expect`/`actual` pattern for platform-specific implementations
- Place platform-specific code in respective `androidMain` or `iosMain` directories

### Testing

- Common tests go in `commonTest/kotlin/`
- Use `kotlin-test` for cross-platform testing
- Run Android tests via `./gradlew :composeApp:testDebug`

### HTML Parser Customization

To add new HTML tags or customize parsing behavior:

1. **Add built-in handler** - Modify `BuiltInTagHandlers.kt` and add to `allDefaults()` map
2. **Use DSL for custom tags** - Configure at runtime:
   ```kotlin
   val result = html.fromHtml {
       "highlight" {
           StyleProperties(color = Color.White, background = Color.Blue)
       }
   }
   ```
3. **Handle unknown tags** - Configure global handler:
   ```kotlin
   val config = htmlParserConfig {
       onUnknownTag { tagName, element ->
           StyleProperties(/* fallback style */)
       }
   }
   ```