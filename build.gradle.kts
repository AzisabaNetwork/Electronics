import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    alias(libs.plugins.shadow)
    alias(libs.plugins.paperweight.userdev)
    java
    `maven-publish`
}


val minecraftVersion = providers.gradleProperty("minecraftVersion").get()
val paperDevBundle = providers.gradleProperty("paperDevBundle").get()
val javaVersion = providers.gradleProperty("javaVersion").get()
val pluginVersion = providers.gradleProperty("pluginVersion").get()

group = "net.azisaba"
version = "$pluginVersion+$minecraftVersion"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion.toInt()))

    withJavadocJar()
    withSourcesJar()
}

repositories {
    mavenCentral()
    maven("https://repo.azisaba.net/repository/maven-public/")
}

dependencies {
    paperweight.paperDevBundle(paperDevBundle)
    implementation(libs.acrylicstyle.serialization)

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

paperweight.reobfArtifactConfiguration.set(ReobfArtifactConfiguration.MOJANG_PRODUCTION)

publishing {
    repositories {
        maven {
            name = "repo"
            credentials(PasswordCredentials::class)
            url = uri(
                if (project.version.toString().endsWith("SNAPSHOT"))
                    project.findProperty("deploySnapshotURL") ?: System.getProperty("deploySnapshotURL", "https://repo.azisaba.net/repository/maven-snapshots/")
                else
                    project.findProperty("deployReleasesURL") ?: System.getProperty("deployReleasesURL", "https://repo.azisaba.net/repository/maven-releases/")
            )
        }
    }

    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}

tasks {
    javadoc {
        options.encoding = "UTF-8"
        (options as? StandardJavadocDocletOptions)?.apply {
            addStringOption("Xdoclint:none", "-quiet")
        }
        isFailOnError = false
    }

    compileJava {
        options.encoding = "UTF-8"
    }

    processResources {
        doNotTrackState("plugin.yml should be updated every time")
        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        from(sourceSets.main.get().resources.srcDirs) {
            filter(
                ReplaceTokens::class,
                mapOf("tokens" to mapOf("version" to project.version.toString(), "apiVersion" to minecraftVersion)),
            )
            filteringCharset = "UTF-8"
        }
    }

    shadowJar {
        archiveClassifier.set("")
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        exclude("org/slf4j/**")
        relocate("xyz.acrylicstyle.util", "net.azisaba.electronics.libs.xyz.acrylicstyle.util")
    }

    jar {
        archiveClassifier.set("slim")
    }

    test {
        useJUnitPlatform()
    }
}
