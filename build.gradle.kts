plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "abnf"
version = "1.0.3"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Oldest supported IDE, so the build fails if newer API is used.
        phpstorm("2023.3.8")
    }
}

tasks.withType<JavaCompile> {
    options.release = 17
    options.encoding = "UTF-8"
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "233"
            untilBuild = provider { null }
        }
    }
    publishing {
        // Permanent token from https://plugins.jetbrains.com/author/me/tokens
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
    pluginVerification {
        ides {
            recommended()
        }
    }
}
