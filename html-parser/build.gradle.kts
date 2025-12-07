import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("maven-publish")
    id("signing")
}

group = "com.corneflex.htmlparser"
version = "1.0.0-SNAPSHOT"

kotlin {
    androidTarget {
        publishLibraryVariants("release", "debug")
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "HtmlParser"
            isStatic = true
        }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.ui)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        androidMain.dependencies {
            // Android-specific dependencies if needed
        }
    }
}

android {
    namespace = "com.corneflex.htmlparser"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

publishing {
    publications {
        publications.withType<MavenPublication> {
            pom {
                name.set("HTML Parser for Compose Multiplatform")
                description.set("A Kotlin Multiplatform library for parsing HTML and converting it to Compose AnnotatedString with styling support")
                url.set("https://github.com/corneflex/parsinghtml")

                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }

                developers {
                    developer {
                        id.set("corneflex")
                        name.set("Corneflex")
                        email.set("corneflex@gmail.com")
                    }
                }

                scm {
                    connection.set("scm:git:git://github.com/corneflex/parsinghtml.git")
                    developerConnection.set("scm:git:ssh://github.com/corneflex/parsinghtml.git")
                    url.set("https://github.com/corneflex/parsinghtml")
                }
            }
        }
    }

    repositories {
        maven {
            name = "CentralPortal"
            url = uri("https://central.sonatype.com/api/v1/publisher/upload?publishingType=AUTOMATIC")

            credentials {
                username = findProperty("centralPortalUsername") as String? ?: System.getenv("CENTRAL_PORTAL_USERNAME")
                password = findProperty("centralPortalPassword") as String? ?: System.getenv("CENTRAL_PORTAL_PASSWORD")
            }
        }
    }
}

// Only sign if credentials are available
val signingEnabled = project.hasProperty("signing.keyId") ||
                     System.getenv("SIGNING_KEY_ID") != null

if (signingEnabled) {
    signing {
        sign(publishing.publications)
    }
}
