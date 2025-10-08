plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.typeflows)
    alias(libs.plugins.version.catalog.update)
    `java-library`
    `maven-publish`
}

repositories {
    mavenCentral()
    mavenLocal()
}

group = System.getenv("GITHUB_REPOSITORY")?.split("/")?.firstOrNull() ?: "com.example"

version = System.getenv("GITHUB_REF")?.removePrefix("refs/tags/") ?: "LOCAL"

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/${System.getenv("GITHUB_REPOSITORY")}")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }

    publications {
        register<MavenPublication>("gpr") {
            from(components["java"])
        }
    }
}

dependencies {
    typeflowsApi(libs.typeflows.github)
    typeflowsApi(libs.typeflows.github.marketplace)

    api(libs.typeflows.github)
}

