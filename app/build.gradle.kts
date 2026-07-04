import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.rust.android)
}

// Release signing credentials from a gitignored keystore.properties (see .example).
val keystorePropsFile = rootProject.file("keystore.properties")
val hasKeystore = keystorePropsFile.exists()
val keystoreProps = Properties().apply {
    if (hasKeystore) FileInputStream(keystorePropsFile).use { load(it) }
}

android {
    namespace = "mx.pepe.filedeck"
    compileSdk = 34

    defaultConfig {
        applicationId = "mx.pepe.filedeck"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "4.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            // ABIs the Rust .so is compiled for.
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Signed only when built with -Psigned AND a keystore.properties exists;
            // otherwise `assembleRelease` produces the usual -unsigned APK.
            if (hasKeystore && project.hasProperty("signed")) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }

    // UniFFI-generated Kotlin lives here.
    sourceSets["main"].java.srcDir(layout.buildDirectory.dir("generated/uniffi"))

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

// --- Rust (rust-android-gradle) --------------------------------------------
// Compiles rust/filedeck-core into per-ABI .so files bundled in the APK.
cargo {
    module = "../rust/filedeck-core"
    libname = "filedeck_core"
    // rust-android-gradle target keys: arm64 → arm64-v8a, arm → armeabi-v7a, x86_64.
    targets = listOf("arm64", "arm", "x86_64")
    prebuiltToolchains = true
    profile = "release"
}

// --- UniFFI binding generation ---------------------------------------------
// Uses the crate's `uniffi-bindgen` bin against a host build of the library to
// emit Kotlin under build/generated/uniffi/mx/pepe/filedeck/rust/.
val uniffiOutDir = layout.buildDirectory.dir("generated/uniffi")
val rustDir = layout.projectDirectory.dir("../rust/filedeck-core")

val generateUniffiBindings by tasks.registering(Exec::class) {
    group = "rust"
    description = "Generate Kotlin bindings from filedeck-core via UniFFI"
    workingDir = rustDir.asFile
    outputs.dir(uniffiOutDir)

    doFirst {
        // Host-build the cdylib so uniffi-bindgen can read metadata from it.
        exec {
            workingDir = rustDir.asFile
            commandLine("cargo", "build", "--release")
        }
        val libName = when {
            org.gradle.internal.os.OperatingSystem.current().isWindows -> "filedeck_core.dll"
            org.gradle.internal.os.OperatingSystem.current().isMacOsX -> "libfiledeck_core.dylib"
            else -> "libfiledeck_core.so"
        }
        val lib = rustDir.file("target/release/$libName").asFile.absolutePath
        commandLine(
            "cargo", "run", "--release", "--bin", "uniffi-bindgen", "--",
            "generate", "--library", lib,
            "--language", "kotlin",
            "--out-dir", uniffiOutDir.get().asFile.absolutePath
        )
    }
}

tasks.matching { it.name.startsWith("compile") && it.name.contains("Kotlin") }.configureEach {
    dependsOn(generateUniffiBindings)
}
// Ensure the .so is built and packaged.
tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("cargoBuild")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.compose)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.security.crypto)
    implementation(libs.commons.net)
    implementation(libs.jna) { artifact { type = "aar" } }
}
