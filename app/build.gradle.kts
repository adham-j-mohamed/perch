plugins {
    id("com.android.application") version "8.7.0"
    id("org.jetbrains.kotlin.android") version "2.0.21"
}

import java.util.Properties

android {
    namespace = "io.github.adhamjmohamed.perch"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    // versionName and versionCode may be provided via -PversionName and -PversionCode
    defaultConfig {
        applicationId = "io.github.adhamjmohamed.perch"
        minSdk = 26
        targetSdk = 35
        versionCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("versionName") as String?) ?: "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing: read keystore properties from PERCH_KEYSTORE_DIR or ~/.config/perch if present.
    val perchKeystoreDirPath = System.getenv("PERCH_KEYSTORE_DIR") ?: System.getProperty("user.home") + "/.config/perch"
    val perchKeystoreDirFile = file(perchKeystoreDirPath)
    val keystoreFile = file("$perchKeystoreDirPath/release.jks")
    val keystorePropsFile = file("$perchKeystoreDirPath/keystore.properties")
    val keystoreProps = Properties()
    if (keystorePropsFile.exists()) {
        keystoreProps.load(keystorePropsFile.inputStream())
        signingConfigs {
            create("perchRelease") {
                storeFile = keystoreFile
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Attach signing config only if it was created (keystore properties existed)
            if (signingConfigs.findByName("perchRelease") != null) {
                signingConfig = signingConfigs.getByName("perchRelease")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        // No Compose; use Views
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

repositories {
    // Google's mirror of Maven Central first: GitHub runners get HTTP 429 from repo.maven.apache.org.
    maven("https://maven-central.storage-download.googleapis.com/maven2/")
    google()
    mavenCentral()
    // Required for libadb-android artifact
    maven("https://jitpack.io")
}

dependencies {
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.preference:preference-ktx:1.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ADB-over-TLS libraries (added for Power mode). See NOTICE for licenses.
    implementation("com.github.MuntashirAkon:libadb-android:3.1.1")
    implementation("com.github.MuntashirAkon:sun-security-android:1.1")

    // Coroutines used for suspend helpers in the power package and tests
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlin:kotlin-test:2.0.21")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
}

// Robolectric downloads android-all at test time, which fails on CI runners
// (AssertionError in MavenArtifactFetcher). Let Gradle resolve the jar instead and
// run Robolectric offline against it. The version matches targetSdk 35.
val robolectricRuntime: Configuration by configurations.creating
dependencies {
    robolectricRuntime("org.robolectric:android-all-instrumented:15-robolectric-12650502-i7")
}
val robolectricDepsDir = layout.buildDirectory.dir("robolectric-deps")
val copyRobolectricDeps by tasks.registering(Copy::class) {
    from(robolectricRuntime)
    into(robolectricDepsDir)
}
tasks.withType<Test>().configureEach {
    dependsOn(copyRobolectricDeps)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricDepsDir.get().asFile.absolutePath)
}
