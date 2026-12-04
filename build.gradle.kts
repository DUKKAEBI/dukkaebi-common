plugins {
    id("com.diffplug.spotless") version "8.12.0" apply false
}

val commonVersion = providers.gradleProperty("commonVersion").get()
val springBootVersion = providers.gradleProperty("springBootVersion").get()

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    group = "com.ducami"
    version = commonVersion

    repositories {
        mavenCentral()
    }

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(21))
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-parameters")
    }

    extensions.configure<PublishingExtension> {
        publications.create<MavenPublication>("library") {
            from(components["java"])
        }
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/dukkaebi/dukkaebi-common")
                credentials(PasswordCredentials::class)
            }
        }
    }
}

configure(subprojects.filter { it.name.startsWith("common-") }) {
    apply(plugin = "com.diffplug.spotless")

    dependencies {
        val bootBom = "org.springframework.boot:spring-boot-dependencies:$springBootVersion"
        "api"(platform(bootBom))
        "annotationProcessor"(platform(bootBom))
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension> {
        java {
            googleJavaFormat().aosp()
            removeUnusedImports()
            endWithNewline()
        }
    }
}
