plugins {
    alias(libs.plugins.android.application)
}

// Nazwa pliku APK: Zwrotnice-debug.apk / Zwrotnice-release-unsigned.apk
base {
    archivesName = "Zwrotnice"
}

val repoRoot = rootProject.projectDir.parentFile

// Przed każdą kompilacją kopiuje aktualną stronę (index.html itd.) do assets APK.
val syncAssets = tasks.register<Copy>("syncAssets") {
    from(repoRoot) {
        include("index.html", "auth.html", "poprawki.json", "firebase-config.js")
    }
    into(layout.projectDirectory.dir("src/main/assets"))
}

dependencies {
    implementation("androidx.browser:browser:1.8.0")
}

android {
    namespace = "pl.tramwaje.zwrotnice"
    compileSdk = 37

    defaultConfig {
        applicationId = "pl.tramwaje.zwrotnice"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

tasks.named("preBuild") {
    dependsOn(syncAssets)
}
