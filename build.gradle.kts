plugins {
    kotlin("jvm") version "2.3.0"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
    id("com.gradleup.shadow") version "9.6.1"
}

repositories {
    mavenCentral()
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

dependencies {
    paperweight.paperDevBundle("26.2.build.+")
    testImplementation(kotlin("test"))

    implementation("org.jetbrains.kotlin:kotlin-reflect:2.2.20")
    implementation("org.xerial:sqlite-jdbc:3.42.0.0")
    implementation("org.mariadb.jdbc:mariadb-java-client:3.1.4")
    implementation("com.zaxxer:HikariCP:6.3.0")
    implementation("io.github.classgraph:classgraph:4.8.157")

    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.1")
    implementation("com.googlecode.json-simple:json-simple:1.1.1")
    implementation("org.yaml:snakeyaml:2.5")

    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("ch.qos.logback:logback-classic:1.4.11")

    compileOnly("me.clip:placeholderapi:2.11.6")
}

kotlin {
    jvmToolchain(25)
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    shadowJar {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE

        archiveFileName.set("Supernova.jar")
        destinationDirectory.set(
            file("Nexus\\Hub1\\plugins")
        )

        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }

    processResources {
        val props = mapOf("version" to version, "description" to project.description)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}
