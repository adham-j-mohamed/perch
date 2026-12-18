pluginManagement {
    repositories {
        // Google's mirror of Maven Central first: GitHub runners get HTTP 429 from repo.maven.apache.org.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

rootProject.name = "perch"
include(":app")
