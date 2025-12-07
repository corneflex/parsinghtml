# Publishing Guide

This guide explains how to publish the `html-parser` library to Maven Central via Sonatype Central Portal.

## Prerequisites

### 1. Create Sonatype Central Account

1. Go to https://central.sonatype.com
2. Sign up for an account
3. Verify your email

### 2. Verify Namespace

Request verification for `com.corneflex` namespace:

1. Go to https://central.sonatype.com/publishing/namespaces
2. Add namespace: `com.corneflex`
3. Verify via:
   - **GitHub**: Add `OSSRH-xxxxx` to your GitHub repository description
   - **DNS**: Add TXT record to your domain
   - Or use `io.github.yourusername` (automatically verified)

### 3. Generate User Token

1. Go to https://central.sonatype.com/account
2. Click "Generate User Token"
3. Save both the **username** and **password** (this is your token)

### 4. Configure GPG Signing

Generate a GPG key for signing artifacts:

```bash
# Generate key (use your email)
gpg --gen-key

# List keys to get the ID (last 8 characters)
gpg --list-keys --keyid-format SHORT

# Example output:
# pub   rsa3072/12345678 2025-01-15 [SC]
#       ABCDEF1234567890ABCDEF1234567890ABCDEF12
# uid           [ultimate] Your Name <your@email.com>

# Export secret key (if needed)
gpg --export-secret-keys -o ~/.gnupg/secring.gpg
```

## Configuration

### Option 1: Using gradle.properties (Recommended)

Add to `~/.gradle/gradle.properties`:

```properties
# Central Portal credentials (from user token)
centralPortalUsername=your-token-username
centralPortalPassword=your-token-password

# GPG signing
signing.keyId=12345678
signing.password=your-gpg-passphrase
signing.secretKeyRingFile=/Users/yourusername/.gnupg/secring.gpg
```

**Note**: Never commit this file to version control!

### Option 2: Using Environment Variables

```bash
# Central Portal
export CENTRAL_PORTAL_USERNAME=your-token-username
export CENTRAL_PORTAL_PASSWORD=your-token-password

# GPG Signing
export SIGNING_KEY_ID=12345678
export SIGNING_PASSWORD=your-gpg-passphrase
export SIGNING_SECRET_KEY_RING_FILE=/Users/yourusername/.gnupg/secring.gpg
```

## Publishing Process

### 1. Update Version

Edit `html-parser/build.gradle.kts`:

```kotlin
// For releases
version = "1.0.0"

// For snapshots (optional)
version = "1.0.1-SNAPSHOT"
```

### 2. Build and Test

```bash
# Clean build
./gradlew clean

# Run all tests
./gradlew :html-parser:jvmTest :html-parser:testDebugUnitTest

# Build library
./gradlew :html-parser:build
```

### 3. Test Locally (Optional)

Publish to Maven Local to test:

```bash
./gradlew :html-parser:publishToMavenLocal

# Artifacts will be in: ~/.m2/repository/com/corneflex/htmlparser/
```

Test in another project:

```kotlin
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation("com.corneflex.htmlparser:html-parser:1.0.0")
}
```

### 4. Publish to Central Portal

```bash
# Publish all publications
./gradlew :html-parser:publishAllPublicationsToCentralPortalRepository

# Or publish specific publication
./gradlew :html-parser:publishJvmPublicationToCentralPortalRepository
```

**Important**: The library uses `publishingType=AUTOMATIC`, which means:
- Artifacts are automatically validated
- If validation passes, they're automatically released to Maven Central
- No manual intervention needed!

### 5. Verify Publication

1. Check Central Portal:
   - Go to https://central.sonatype.com/publishing/deployments
   - View your deployment status

2. Check Maven Central (after ~10-30 minutes):
   - Search: https://central.sonatype.com/artifact/com.corneflex.htmlparser/html-parser
   - Direct: https://repo1.maven.org/maven2/com/corneflex/htmlparser/

## Troubleshooting

### Signing Errors

**Problem**: `signing.keyId not found`

**Solution**:
- Ensure GPG key is configured in `gradle.properties`
- Or temporarily disable signing (not recommended for releases):
  ```bash
  ./gradlew publish -Psigning.skip=true
  ```

### Configuration Cache Errors

**Problem**: Configuration cache errors with signing

**Solution**: Already fixed in `build.gradle.kts` by evaluating signing configuration at configuration time.

### Authentication Errors

**Problem**: `401 Unauthorized`

**Solution**:
- Verify your user token is correct
- Regenerate token if needed from https://central.sonatype.com/account
- Check credentials in `gradle.properties` or environment variables

### POM Validation Errors

**Problem**: POM missing required fields

**Solution**: Ensure `build.gradle.kts` has:
- Valid `groupId`, `artifactId`, `version`
- `name`, `description`, `url`
- `licenses`, `developers`, `scm`

All required fields are already configured in the library.

## Version Strategy

### Semantic Versioning

Follow [SemVer](https://semver.org/):
- **MAJOR**: Breaking changes (e.g., `2.0.0`)
- **MINOR**: New features, backward compatible (e.g., `1.1.0`)
- **PATCH**: Bug fixes (e.g., `1.0.1`)

### Snapshot Versions

For development/testing only:
```kotlin
version = "1.1.0-SNAPSHOT"
```

Snapshots can be published multiple times with the same version number.

### Release Checklist

Before publishing a release:

- [ ] All tests pass
- [ ] Version updated in `build.gradle.kts`
- [ ] CHANGELOG updated (if you have one)
- [ ] Documentation updated
- [ ] Git tag created: `git tag v1.0.0`
- [ ] Push tag: `git push origin v1.0.0`

## Post-Publication

After successful publication:

1. **Update version** to next development version:
   ```kotlin
   version = "1.0.1-SNAPSHOT"
   ```

2. **Commit changes**:
   ```bash
   git add html-parser/build.gradle.kts
   git commit -m "Bump version to 1.0.1-SNAPSHOT"
   git push
   ```

3. **Announce** the release (GitHub, social media, etc.)

4. **Monitor** Maven Central availability (usually 10-30 minutes)

## Resources

- [Sonatype Central Portal](https://central.sonatype.com)
- [Central Portal Documentation](https://central.sonatype.org/publish/publish-portal-upload/)
- [Maven Publishing Plugin](https://docs.gradle.org/current/userguide/publishing_maven.html)
- [Signing Plugin](https://docs.gradle.org/current/userguide/signing_plugin.html)
