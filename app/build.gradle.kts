plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "com.inferno.gallery"
    // 37.2 needed by libarchive 1.1.7 (Material Files dependency)
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "app.pixfern"
        minSdk = 31
        targetSdk = 37
        // CI passes these from the release tag: -PversionName=1.0.0 -PversionCode=1000000
        versionCode = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("versionName") as String?) ?: "0.1.0-dev"
        // CI passes -PgithubRepo=owner/repo so update checks, About and issue links point at this repo
        buildConfigField(
            "String", "GITHUB_REPO",
            "\"${project.findProperty("githubRepo") ?: "YOUR_GITHUB_USERNAME/Pixfern"}\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    // One fixed key for every build, so a newer APK always installs over an older one.
    // The key is public in this repo (sideload-only app); never reuse it for anything private.
    signingConfigs {
        create("pixfern") {
            storeFile = rootProject.file("pixfern.jks")
            storePassword = "pixfern-sideload"
            keyAlias = "pixfern"
            keyPassword = "pixfern-sideload"
        }
    }

    buildTypes {
        debug {
            // Local debug builds install next to the real app
            applicationIdSuffix = ".debug"
            signingConfig = signingConfigs.getByName("pixfern")
        }
        create("optimizedDebug") {
            initWith(buildTypes.getByName("release"))
            matchingFallbacks += listOf("release")
            signingConfig = signingConfigs.getByName("pixfern")
            applicationIdSuffix = ".debug"
            isDebuggable = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("pixfern")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        jniLibs { useLegacyPackaging = true } // Material Files' libsu/native libs
        resources.excludes += listOf("/DebugProbesKt.bin", "/META-INF/DEPENDENCIES")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        warning += "MissingTranslation"
    }
}

androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            val abi = output.filters.find { it.filterType == com.android.build.api.variant.FilterConfiguration.FilterType.ABI }?.identifier ?: "universal"
            output.outputFileName.set("Pixfern-$abi.apk")
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

ksp {
    // Force Kotlin codegen — avoids 'unexpected jvm signature V' KSP bug with suspend Unit DAOs
    arg("room.generateKotlin", "true")
}

dependencies {
    // ── File explorer (Material Files, hosted in the Files tab) ──
    implementation(project(":materialfiles"))
    implementation("androidx.fragment:fragment-compose:1.9.1")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")

    // ── Compose BOM (aligns UI / Foundation / Runtime versions) ──
    implementation(platform(libs.androidx.compose.bom))

    // ── AndroidX Core ──
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.core:core-splashscreen:1.0.1")

    // ── Lifecycle ──
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Installs src/main/baseline-prof.txt on first run (AOT-compiles the grid hot path).
    // Without this the profile is packaged but never installed, i.e. a no-op.
    implementation(libs.androidx.profileinstaller)

    // ── DataStore ──
    implementation(libs.androidx.datastore.preferences)

    // ── Compose UI ──
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // ── Material 3 Expressive (explicit version ≥ 1.4.0, overrides BOM) ──
    implementation(libs.androidx.compose.material3)
    implementation(libs.materialKolor)

    // ── Compose Animation (SharedTransitionScope, spring physics) ──
    implementation(libs.androidx.compose.animation)

    // ── Navigation ──
    implementation(libs.androidx.navigation.compose)

    // ── Graphics Shapes (RoundedPolygon, Morph — for shape morphing) ──
    implementation(libs.androidx.graphics.shapes)

    // ── Coil 3 — Image Loading ──
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.video)
    implementation(libs.coil.gif)
    implementation(libs.coil.svg)

    // ── EXIF ──
    implementation(libs.androidx.exifinterface)
    implementation("com.drewnoakes:metadata-extractor:2.19.0")

    // ── Room — Database (stable 2.6.1, FTS5 support) ──
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.room.paging)
    ksp(libs.room.compiler)

    // ── Paging 3 ──
    implementation(libs.paging.runtime)
    implementation(libs.paging.compose)

    // ── ML Kit (OCR & Face Detection) ──
    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.face.detection)

    // ── ONNX Runtime ──
    implementation(libs.onnxruntime.android)


    // ── WorkManager ──
    implementation(libs.androidx.work.runtime.ktx)

    // ── Testing ──
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // ── Media3 (ExoPlayer & Transformer) ──
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.transformer)
    implementation(libs.androidx.media3.effect)

    // ── Biometric (Private Space auth) ──
    implementation(libs.androidx.biometric)

    // ── osmdroid (OpenStreetMap — Photo Map) ──
    implementation(libs.osmdroid)


    // ── Lottie Animations ──
    implementation(libs.lottie.compose)

    implementation(libs.material)
}
