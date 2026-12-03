// Material Files (zhanghai/MaterialFiles, GPL-3.0) turned into a library module.
// Source is upstream v1.7.5 with Firebase removed and the launcher entry dropped; see CLAUDE.md.
plugins {
    alias(libs.plugins.android.library)
}

// Parcelize: the Gradle plugin does not activate under AGP 9 built-in Kotlin with Kotlin 2.2.10
// (symptom: "Unresolved reference 'parcelize'" and "does not implement describeContents").
// So we hand the compiler plugin to the Kotlin compiler ourselves.
val kotlinVersion = libs.versions.kotlin.get()
val parcelizeCompiler by configurations.creating { isTransitive = false }
kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(provider { parcelizeCompiler.files.map { "-Xplugin=${it.absolutePath}" } })
    }
}

android {
    namespace = "me.zhanghai.android.files"
    // 37.2 needed by libarchive 1.1.7 (Material Files dependency)
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 31
        consumerProguardFiles("proguard-rules.pro")
        resValue("string", "app_version", "1.7.5 (40)")
        // shortcut: fixed package, so root/Shizuku service breaks on the .debug build; fine for release
        buildConfigField("String", "APPLICATION_ID", "\"app.pixfern\"")
        buildConfigField("int", "VERSION_CODE", "40")
        externalNativeBuild { cmake { arguments += "-DANDROID_STL=none" } }
    }

    buildFeatures {
        aidl = true
        buildConfig = true
        resValues = true
        viewBinding = true
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    externalNativeBuild { cmake { path = file("CMakeLists.txt") } }

    lint { warning += listOf("InvalidPackage", "MissingTranslation") }
}

dependencies {
    parcelizeCompiler("org.jetbrains.kotlin:kotlin-parcelize-compiler:$kotlinVersion")
    implementation("org.jetbrains.kotlin:kotlin-parcelize-runtime:$kotlinVersion")
    implementation("com.github.bitfireAT:dav4jvm:02fe1a95e6b86e323bec3784d7d2fe2d4081dde6") {
        exclude(group = "org.ogce", module = "xpp3")
    }
    implementation("com.github.chrisbanes:PhotoView:2.3.0")
    implementation("com.github.topjohnwu.libsu:service:5.2.2")

    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    val coroutines = "1.11.0"
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutines")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutines")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("androidx.exifinterface:exifinterface:1.4.2")
    implementation("androidx.fragment:fragment-ktx:1.9.1")
    val lifecycle = "2.11.0"
    implementation("androidx.lifecycle:lifecycle-common-java8:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-process:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("com.caverock:androidsvg-aar:1.4")
    implementation("com.davemorrissey.labs:subsampling-scale-image-view-androidx:3.10.0")
    implementation("com.drakeet.drawer:drawer:1.0.3")
    implementation("com.h6ah4i.android.materialshadowninepatch:materialshadowninepatch:1.0.0")
    implementation("com.h6ah4i.android.widget.advrecyclerview:advrecyclerview:1.0.0")
    implementation("com.hierynomus:smbj:0.11.5") {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk15on")
    }
    val bouncyCastle = "1.86"
    implementation("org.bouncycastle:bcprov-jdk15to18:$bouncyCastle")
    implementation("com.hierynomus:sshj:0.40.0") {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
        exclude(group = "org.bouncycastle", module = "bcpkix-jdk18on")
    }
    implementation("org.bouncycastle:bcpkix-jdk15to18:$bouncyCastle")
    implementation("com.leinardi.android:speed-dial:3.3.0")
    implementation("com.rapid7.client:dcerpc:0.12.13") {
        exclude(group = "com.google.guava", module = "guava")
        exclude(group = "com.hierynomus", module = "smbj")
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
    }
    implementation("com.google.guava:guava:33.7.1-android")
    implementation("com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava")
    implementation("com.takisoft.preferencex:preferencex:1.1.0")
    implementation("commons-net:commons-net:3.13.0")
    implementation("de.psdev.licensesdialog:licensesdialog:2.1.0")
    implementation("dev.chrisbanes:insetter-ktx:0.3.1")
    implementation("dev.rikka.rikkax.preference:simplemenu-preference:1.0.3")
    val shizuku = "13.1.5"
    implementation("dev.rikka.shizuku:api:$shizuku")
    implementation("dev.rikka.shizuku:provider:$shizuku")
    implementation("eu.agno3.jcifs:jcifs-ng:2.1.10") {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
    }
    // Coil 2 (package `coil`) coexists with Photon's Coil 3 (package `coil3`)
    implementation(platform("io.coil-kt:coil-bom:2.7.0"))
    implementation("io.coil-kt:coil")
    implementation("io.coil-kt:coil-gif")
    implementation("io.coil-kt:coil-svg")
    implementation("io.coil-kt:coil-video")
    implementation("me.zhanghai.android.appiconloader:appiconloader:1.5.0")
    implementation("me.zhanghai.android.fastscroll:library:1.3.0")
    implementation("me.zhanghai.android.foregroundcompat:library:1.0.2")
    implementation("me.zhanghai.android.libarchive:library:1.1.7")
    implementation("me.zhanghai.android.libselinux:library:2.1.1")
    implementation("me.zhanghai.android.retrofile:library:1.2.0")
    implementation("me.zhanghai.android.systemuihelper:library:1.0.0")
    implementation("org.apache.ftpserver:ftpserver-core:1.2.1")
    implementation("org.apache.mina:mina-core") { version { strictly("2.1.3") } }
    implementation("org.slf4j:slf4j-android:1.7.36")
}
