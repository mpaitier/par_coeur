import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Kotlin est intégré à AGP 9 : pas besoin du plugin org.jetbrains.kotlin.android
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.services)
}

// Signature release : key.properties à la racine du projet, hors du dépôt.
// En local on peut s'en passer, la CI le crée depuis les secrets au moment
// d'une release. Sans ce fichier, l'APK release est signé avec la clé de
// debug : il compile, mais il n'est pas publiable.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("key.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.mpaitier.parcoeur"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.mpaitier.parcoeur"
        minSdk = 26
        targetSdk = 37
        // versionCode : +1 à chaque release publiée.
        // versionName : doit correspondre au tag (v0.4.0-beta.2), vérifié par release.yml.
        versionCode = 8
        versionName = "0.5.0-beta.1"
    }

    signingConfigs {
        create("release") {
            if (!keystoreProperties.isEmpty()) {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // R8 shrinks and obfuscates the release build. The rules of the
        // libraries come with them; proguard-rules.pro holds those of the app.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (keystoreProperties.isEmpty()) {
                signingConfigs.getByName("debug")
            } else {
                signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        // BuildConfig.VERSION_NAME goes with the feedback sent from the settings
        buildConfig = true
    }

    // Zéro avertissement : un warning de lint fait échouer le build.
    lint {
        warningsAsErrors = true
        abortOnError = true
        // Dependabot gère les mises à jour. Sans ça, chaque nouvelle version
        // d'une dépendance ferait échouer la CI du jour au lendemain.
        disable += setOf(
            "GradleDependency",
            "AndroidGradlePluginVersion",
            "NewerVersionAvailable",
            "OldTargetApi"
        )
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // Même règle que lint : un warning du compilateur Kotlin est une erreur
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.kotlinx.coroutines.play.services)

    // Sign in with Google through Credential Manager
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)

    // Images: displayed from a link or from Firebase Storage, and read to be compressed;
    // animated GIFs play
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.gif)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

// The CHANGELOG.md of the repository goes into the assets of the app, read by
// the "Nouveautés" tab of the settings. One file to keep up to date.
abstract class CopyChangelogTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val changelog: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        changelog.get().asFile.copyTo(outputDir.file("CHANGELOG.md").get().asFile, overwrite = true)
    }
}

val copyChangelog = tasks.register<CopyChangelogTask>("copyChangelog") {
    changelog.set(rootProject.layout.projectDirectory.file("CHANGELOG.md"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyChangelog, CopyChangelogTask::outputDir)
    }
}
