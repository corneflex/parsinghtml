# HTML Parser for Compose Multiplatform

A Kotlin Multiplatform library for parsing HTML strings and converting them to Compose `AnnotatedString` with proper styling support.

## Project Structure

This repository contains:

- **[`html-parser/`](./html-parser/)** - The HTML parser library (publishable to Maven Central)
  - Package: `com.corneflex.htmlparser`
  - Targets: Android, iOS (arm64 + Simulator), JVM
  - Comprehensive test coverage (57+ tests)
  - See [html-parser/README.md](./html-parser/README.md) for library documentation

- **[`composeApp/`](./composeApp/)** - Demo application showcasing the library
  - Demonstrates all library features with 10 interactive examples
  - Platform targets: Android, iOS

## Quick Start

### Using the Library

Add the dependency to your Kotlin Multiplatform project:

```kotlin
commonMain {
    dependencies {
        implementation("com.corneflex.htmlparser:html-parser:1.0.0")
    }
}
```

Basic usage:

```kotlin
import com.corneflex.htmlparser.fromHtml

val html = "<b>Bold</b> and <i>italic</i> text"
val annotatedString = html.fromHtml()

Text(text = annotatedString)
```

See the [library README](./html-parser/README.md) for complete documentation.

### Running the Demo App

#### Android

```bash
./gradlew :composeApp:assembleDebug
```

Or use the Android run configuration in your IDE.

#### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run from there.

## Library Features

- 🎨 **Rich Text Styling**: Bold, italic, underline, strikethrough, colors, font sizes, and more
- 🔗 **Interactive Links**: Built-in link support with customizable click handlers
- 📐 **Nested Styles**: Proper merging of nested HTML tags
- 🌐 **HTML Entities**: Support for common HTML entities (&nbsp;, &copy;, etc.)
- ⚡ **DSL Configuration**: Flexible DSL for custom tag handlers
- 📱 **Multiplatform**: Works on Android, iOS, and JVM
- 🧪 **Well Tested**: 57+ unit tests with comprehensive coverage

## Development

### Build Library

```bash
./gradlew :html-parser:build
```

### Run Tests

```bash
# Run all tests
./gradlew test

# Run library tests only
./gradlew :html-parser:jvmTest
./gradlew :html-parser:testDebugUnitTest

# Run demo app tests
./gradlew :composeApp:testDebugUnitTest
```

### Publishing to Maven Central

The library is configured to publish to **Sonatype Central Portal** (central.sonatype.com).

See [html-parser/README.md](./html-parser/README.md#publishing-to-maven-central) for detailed publishing instructions.

## Documentation

- [Library Documentation](./html-parser/README.md) - Complete API reference and usage examples
- [CLAUDE.md](./CLAUDE.md) - Development guide for Claude Code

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

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
