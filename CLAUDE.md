# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a **Kotlin Multiplatform** project targeting Android and iOS, using **Compose Multiplatform** for shared UI. The project demonstrates HTML parsing functionality that converts HTML-like tags to Compose's `AnnotatedString` with styled text.

**Package**: `com.corneflex.parsinghtml`

## Build Commands

### Android
Build debug APK:
```bash
./gradlew :composeApp:assembleDebug
```

Run tests:
```bash
./gradlew :composeApp:testDebug
```

### iOS
- Open `iosApp/iosApp.xcodeproj` in Xcode to build and run
- The iOS framework is built automatically via Gradle when building from Xcode

### General Gradle Commands
```bash
./gradlew build              # Build all targets
./gradlew clean              # Clean build artifacts
./gradlew tasks              # List available tasks
```

## Architecture

### Multiplatform Source Structure

The codebase follows Kotlin Multiplatform conventions:

- **`composeApp/src/commonMain/`** - Shared code for all platforms
  - Core UI components and business logic
  - Platform-agnostic Compose UI
  - HTML parsing implementation (`AnnotatedString+Extensions.kt`)

- **`composeApp/src/androidMain/`** - Android-specific code
  - `MainActivity.kt` - Entry point for Android app
  - `Platform.android.kt` - Android platform implementation

- **`composeApp/src/iosMain/`** - iOS-specific code
  - `MainViewController.kt` - SwiftUI bridge
  - `Platform.ios.kt` - iOS platform implementation

- **`composeApp/src/commonTest/`** - Shared tests

- **`iosApp/`** - iOS app wrapper (Swift/SwiftUI)
  - Contains Xcode project
  - Acts as host application for the shared Compose framework

### Key Components

**HTML Parsing System** (`AnnotatedString+Extensions.kt`):
- Extension function `String.fromHtml()` converts HTML-like markup to `AnnotatedString`
- Supports custom tags: `<b>`, `<i>`, `<u>`, `<sb>` (semi-bold), `<eb>` (extra bold), `<r>` (regular), `<strike>`, `<sup>`, `<span>`
- Uses regex-based parser with tag stack for nested styles
- Handles HTML entities (e.g., `&nbsp;` → `\u00A0`)

**Platform Abstraction**:
- `Platform.kt` defines interface with `expect` declarations
- Platform-specific implementations in `androidMain` and `iosMain`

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

To add new HTML tags:
1. Define new `HtmlTag` in `AnnotatedString+Extensions.kt` companion object
2. Add to `HtmlTag.ALL` list
3. Parser automatically handles new tags based on start/end tag patterns